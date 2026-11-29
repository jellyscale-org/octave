package dev.octave.session

import android.content.Context
import java.io.File
import java.util.UUID

/** A credential and the one server it is for. Only this library can read the credential. */
class SignIn internal constructor(val server: ServerAddress, internal val credential: String) {
    override fun toString(): String = "SignIn([redacted])"
}

// One lock for every store, because they share the files and the keys.
private val lock = Any()

// The file is the name of its key, always this long, then the sealed sign-in.
private const val NAME_BYTES = 36

/**
 * Keeps the sign-in, sealed by an Android Keystore key, where neither backup nor device transfer reads it.
 * The server's address is sealed with the credential, so neither can be swapped for another.
 * Every call reads or writes the disk and may wait on the Keystore: call none on the main thread.
 */
class SignInStore internal constructor(
    context: Context,
    private val keys: SealingKeys,
    private val sync: (File) -> Unit,
) {
    constructor(context: Context) : this(context, KeystoreSealingKeys, ::syncDirectory)

    private val directory = context.noBackupFilesDir
    private val file = File(directory, "sign-in")

    // A save is written here first. Nothing reads it back as a sign-in.
    private val unfinished = File(directory, "sign-in.new")

    /**
     * Null means signed out, which includes anything that cannot be read back: changed bytes, a lost key,
     * a Keystore that fails. Nothing is deleted then, so a passing Keystore failure costs no sign-in.
     */
    fun load(): SignIn? = synchronized(lock) {
        try {
            read()
        } catch (_: Exception) {
            // The Keystore fails with checked and unchecked exceptions alike, differing by device.
            null
        }
    }

    /**
     * Replaces whatever was kept. Returns only once the new sign-in is on disk and no other key is left.
     * When it throws, [load] says what is kept: the sign-in from before, or the new one if that had
     * already taken its place. Nothing is lost either way, and saving again finishes the work.
     */
    internal fun save(signIn: SignIn): Unit = synchronized(lock) {
        val name = UUID.randomUUID().toString()
        val plain = "${signIn.server.url}\n${signIn.credential}".toByteArray()
        replaceFile(file, unfinished, name.toByteArray() + seal(keys.create(name), plain))
        sync(directory)
        // Only now is no other key needed.
        deleteKeys(keep = name)
    }

    /**
     * Signing out. Returns only once the sign-in is gone from disk and every key is deleted.
     * When it throws, the viewer is not signed out: never show that they are, and call this again.
     * [load] may still return the sign-in, and then nothing was removed.
     */
    fun clear(): Unit = synchronized(lock) {
        // The file goes first, so that being cut short never leaves a sign-in that can be read.
        removeFile(file)
        removeFile(unfinished)
        sync(directory)
        deleteKeys(keep = null)
    }

    private fun deleteKeys(keep: String?) = keys.names().filter { it != keep }.forEach(keys::delete)

    private fun read(): SignIn? {
        val kept = file.readBytes()
        val key = keys.find(kept.copyOf(NAME_BYTES).decodeToString()) ?: return null
        val plain = unseal(key, kept.copyOfRange(NAME_BYTES, kept.size))?.decodeToString() ?: return null
        val server = savedServer(plain.substringBefore('\n')) ?: return null
        return SignIn(server, plain.substringAfter('\n'))
    }

    // The address rules are applied again, so a stored address the app would now refuse is not used.
    private fun savedServer(url: String): ServerAddress? = when (val parsed = ServerAddress.parse(url)) {
        is ParsedAddress.Ready -> parsed.address
        // The viewer accepted the warning before signing in.
        is ParsedAddress.NeedsWarning -> parsed.address
        ParsedAddress.PublicPlainHttp, ParsedAddress.Invalid -> null
    }
}

package dev.octave.session

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/** A credential and the one server it is for. Only this library can read the credential. */
class SignIn internal constructor(val server: ServerAddress, internal val credential: String) {
    override fun toString(): String = "SignIn([redacted])"
}

// One lock for every store, because they share the files and the keys.
private val lock = Any()

// The file is the number of the key's slot, then the sealed sign-in.
private val SLOTS = 0..1

/**
 * Keeps the sign-in, sealed by an Android Keystore key, where neither backup nor device transfer reads it.
 * The server's address is sealed with the credential, so neither can be swapped for another.
 * Every call reads or writes the disk and may wait on the Keystore: call none on the main thread.
 */
class SignInStore internal constructor(context: Context, private val keys: SealingKeys) {
    constructor(context: Context) : this(context, KeystoreSealingKeys)

    private val file = File(context.noBackupFilesDir, "sign-in")

    // A save is written here first. Nothing reads it back as a sign-in.
    private val unfinished = File(context.noBackupFilesDir, "sign-in.new")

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

    /** Replaces whatever was kept. Throws when the sign-in could not be kept, and then what was kept stays. */
    internal fun save(signIn: SignIn): Unit = synchronized(lock) {
        val before = slotInUse()
        val slot = if (before == 0) 1 else 0
        val plain = "${signIn.server.url}\n${signIn.credential}".toByteArray()
        replaceFile(byteArrayOf(slot.toByte()) + seal(keys.create(slot), plain))
        // The old key goes only now. The sign-in is kept even if it stays.
        before?.let { runCatching { keys.delete(it) } }
    }

    /** Signing out: removes the sign-in and its keys. Throws only if the sign-in could still be read back. */
    fun clear() = synchronized(lock) {
        val keysDeleted = SLOTS.map { runCatching { keys.delete(it) } }.all { it.isSuccess }
        unfinished.delete()
        file.delete()
        check(keysDeleted || !file.exists()) { "The sign-in could not be removed" }
    }

    private fun read(): SignIn? {
        val kept = file.readBytes()
        val key = keys.find(kept.first().toInt()) ?: return null
        val plain = unseal(key, kept.copyOfRange(1, kept.size))?.decodeToString() ?: return null
        val server = savedServer(plain.substringBefore('\n')) ?: return null
        return SignIn(server, plain.substringAfter('\n'))
    }

    // Throws when there is a file that cannot be read, so that its key is never overwritten unseen.
    private fun slotInUse(): Int? {
        if (!file.exists()) return null
        return file.inputStream().use { it.read() }
    }

    // The address rules are applied again, so a stored address the app would now refuse is not used.
    private fun savedServer(url: String): ServerAddress? = when (val parsed = ServerAddress.parse(url)) {
        is ParsedAddress.Ready -> parsed.address
        // The viewer accepted the warning before signing in.
        is ParsedAddress.NeedsWarning -> parsed.address
        ParsedAddress.PublicPlainHttp, ParsedAddress.Invalid -> null
    }

    // The old file is replaced in one step, and only by bytes known to be on disk. Every failure throws.
    private fun replaceFile(bytes: ByteArray) {
        FileOutputStream(unfinished).use { stream ->
            stream.write(bytes)
            stream.fd.sync()
        }
        if (!unfinished.readBytes().contentEquals(bytes)) throw IOException("The sign-in was not written whole")
        if (!unfinished.renameTo(file)) throw IOException("The sign-in could not be put in place")
    }
}

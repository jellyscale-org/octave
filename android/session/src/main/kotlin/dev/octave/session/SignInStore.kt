package dev.octave.session

import android.content.Context
import android.util.AtomicFile
import java.io.File
import java.io.IOException

/** A credential and the one server it is for. Only this library can read the credential. */
class SignIn internal constructor(val server: ServerAddress, internal val credential: String) {
    override fun toString(): String = "SignIn([redacted])"
}

// One lock for every store, because they share the file and the key.
private val lock = Any()

/**
 * Keeps the sign-in, sealed by an Android Keystore key, where neither backup nor device transfer reads it.
 * The server's address is sealed with the credential, so neither can be swapped for another.
 * Every call reads or writes the disk and may wait on the Keystore: call none on the main thread.
 */
class SignInStore internal constructor(context: Context, private val key: SealingKey) {
    constructor(context: Context) : this(context, KeystoreSealingKey)

    private val file = AtomicFile(File(context.noBackupFilesDir, "sign-in"))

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

    /** Replaces whatever was kept. Throws when the sign-in could not be kept. */
    internal fun save(signIn: SignIn) = synchronized(lock) {
        val plain = "${signIn.server.url}\n${signIn.credential}".toByteArray()
        write(sealWithWorkingKey(plain))
    }

    /** Signing out: removes the sign-in and its key. Throws only if the sign-in could still be read back. */
    fun clear() = synchronized(lock) {
        val keyDeleted = runCatching { key.delete() }.isSuccess
        file.delete()
        check(keyDeleted || !file.baseFile.exists()) { "The sign-in could not be removed" }
    }

    private fun read(): SignIn? {
        if (!file.baseFile.exists()) return null
        val found = key.find() ?: return null
        val plain = unseal(found, file.readFully())?.decodeToString() ?: return null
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

    // A key can stay listed yet no longer work; only a new one gets the viewer signed in again.
    private fun sealWithWorkingKey(plain: ByteArray): ByteArray {
        try {
            return seal(key.find() ?: key.create(), plain)
        } catch (_: Exception) {
            key.delete()
            return seal(key.create(), plain)
        }
    }

    private fun write(sealed: ByteArray) {
        val stream = file.startWrite()
        try {
            stream.write(sealed)
        } catch (failure: IOException) {
            file.failWrite(stream)
            throw failure
        }
        file.finishWrite(stream)
    }
}

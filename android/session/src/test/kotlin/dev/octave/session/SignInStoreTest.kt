package dev.octave.session

import android.content.Context
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.security.KeyStoreException
import java.util.concurrent.Executors
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

private const val SECRET = "made-up-credential-for-tests"

/** Stands in for the Android Keystore, which does not exist off a device. */
private class MemoryKey : SealingKey {
    var key: SecretKey? = null
    var failing = false

    override fun find(): SecretKey? {
        if (failing) throw KeyStoreException("unavailable")
        return key
    }

    override fun create(): SecretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey().also { key = it }

    override fun delete() {
        key = null
        failing = false
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SignInStoreTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val key = MemoryKey()
    private val store = SignInStore(context, key)

    // Where neither cloud backup nor device transfer looks.
    private val file = File(context.noBackupFilesDir, "sign-in")

    @Test
    fun nothingKeptIsSignedOut() {
        assertNull(store.load())
        assertNull(SignInStore(context).load())
    }

    @Test
    fun aSignInSurvivesARestartWithItsServer() {
        store.save(signIn("https://films.example.com:8443/media/"))

        val restored = restart()

        assertEquals("https://films.example.com:8443/media/", restored?.server?.url.toString())
        assertEquals(SECRET, restored?.credential)
    }

    @Test
    fun aHomeServerOnPlainHttpStaysSignedIn() {
        store.save(signIn("http://192.168.1.20:8096"))

        assertEquals("http://192.168.1.20:8096/", restart()?.server?.url.toString())
    }

    @Test
    fun theStoredBytesShowNeitherTheCredentialNorTheServer() {
        store.save(signIn("https://films.example.com"))

        val stored = file.readBytes().toString(Charsets.ISO_8859_1)

        assertFalse(SECRET in stored)
        assertFalse("example" in stored)
    }

    @Test
    fun aSignInNeverPrintsItsSecretOrItsServer() {
        val printed = signIn("https://films.example.com").toString()

        assertFalse(SECRET in printed)
        assertFalse("example" in printed)
    }

    @Test
    fun aNewSignInReplacesTheOneBefore() {
        store.save(signIn("https://first.example.com"))
        store.save(signIn("https://second.example.com", "another-made-up-credential"))

        val restored = restart()

        assertEquals("second.example.com", restored?.server?.url?.host)
        assertEquals("another-made-up-credential", restored?.credential)
    }

    @Test
    fun signingOutRemovesTheSignInAndItsKey() {
        store.save(signIn("https://films.example.com"))

        store.clear()

        assertNull(restart())
        assertFalse(file.exists())
        assertNull(key.key)
    }

    @Test
    fun damagedBytesAreSignedOut() {
        store.save(signIn("https://films.example.com"))
        val good = file.readBytes()
        val damaged = listOf(
            byteArrayOf(),
            good.copyOf(5),
            good.copyOf(good.size - 1),
            good.changedAt(0),
            good.changedAt(1),
            good.changedAt(good.size - 1),
            "not a sign-in".toByteArray(),
        )

        damaged.forEach { bytes ->
            file.writeBytes(bytes)
            assertNull(restart())
        }
    }

    @Test
    fun aRestoredFileWithoutItsKeyIsSignedOutAndSigningInWorksAgain() {
        store.save(signIn("https://films.example.com"))

        key.create()
        assertNull(restart())
        key.key = null
        assertNull(restart())

        store.save(signIn("https://films.example.com"))
        assertNotNull(restart())
    }

    @Test
    fun aKeystoreThatFailsForAWhileCostsNoSignIn() {
        store.save(signIn("https://films.example.com"))
        val kept = file.readBytes()

        key.failing = true
        assertNull(store.load())
        assertArrayEquals(kept, file.readBytes())

        key.failing = false
        assertEquals(SECRET, store.load()?.credential)
    }

    @Test
    fun aKeyThatStoppedWorkingIsReplacedAtTheNextSignIn() {
        key.failing = true

        store.save(signIn("https://films.example.com"))

        assertEquals(SECRET, restart()?.credential)
    }

    @Test
    fun aDeviceWithNoWorkingKeystoreIsSignedOutWithoutCrashing() {
        store.save(signIn("https://films.example.com"))

        // There is no Android Keystore here, so the app's own store meets one that fails.
        assertNull(SignInStore(context).load())
    }

    @Test
    fun signingOutRemovesTheSignInEvenWhenTheKeystoreFails() {
        store.save(signIn("https://films.example.com"))

        SignInStore(context).clear()

        assertFalse(file.exists())
    }

    @Test
    fun aSignOutThatRemovedNothingSaysSo() {
        val stuck = object : SealingKey by key {
            override fun delete() = throw KeyStoreException("unavailable")
        }
        // A directory with something in it cannot be deleted like the file can.
        File(file, "held").apply { parentFile?.mkdirs() }.writeText("held")

        assertThrows(IllegalStateException::class.java) { SignInStore(context, stuck).clear() }
    }

    @Test
    fun storesUsedFromManyThreadsAlwaysReadAWholeSignIn() {
        val threads = Executors.newFixedThreadPool(8)
        val results = (0 until 200).map { turn ->
            threads.submit {
                val own = SignInStore(context, key)
                own.save(signIn("https://server$turn.example.com", "credential-$turn"))
                val read = checkNotNull(own.load())
                assertEquals("credential-" + read.server.url.host.removePrefix("server").substringBefore('.'), read.credential)
            }
        }

        results.forEach { it.get() }
        threads.shutdown()
    }

    private fun restart(): SignIn? = SignInStore(context, key).load()

    private fun signIn(url: String, credential: String = SECRET): SignIn {
        val server = when (val parsed = ServerAddress.parse(url)) {
            is ParsedAddress.Ready -> parsed.address
            is ParsedAddress.NeedsWarning -> parsed.address
            else -> error("not a usable address")
        }
        return SignIn(server, credential)
    }

    private fun ByteArray.changedAt(index: Int) = copyOf().also { it[index] = (it[index].toInt() xor 1).toByte() }
}

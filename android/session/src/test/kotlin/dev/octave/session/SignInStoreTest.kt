package dev.octave.session

import android.content.Context
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.io.IOException
import java.security.InvalidKeyException
import java.security.KeyStoreException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

private const val SECRET = "made-up-credential-for-tests"

/** Stands in for the Android Keystore, which does not exist off a device. */
private class MemoryKeys : SealingKeys {
    val held = ConcurrentHashMap<Int, SecretKey>()
    var findFails = false
    var createFails = false
    var deleteFails = false
    var createsUnusable = false

    override fun find(slot: Int): SecretKey? {
        if (findFails) throw KeyStoreException("unavailable")
        return held[slot]
    }

    override fun create(slot: Int): SecretKey {
        if (createFails) throw KeyStoreException("unavailable")
        // Too short for AES, so sealing with it fails.
        val made = if (createsUnusable) SecretKeySpec(ByteArray(5), "AES") else newKey()
        held[slot] = made
        return made
    }

    override fun delete(slot: Int) {
        if (deleteFails) throw KeyStoreException("unavailable")
        held.remove(slot)
    }

    private fun newKey(): SecretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SignInStoreTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val keys = MemoryKeys()
    private val store = SignInStore(context, keys)

    // Where neither cloud backup nor device transfer looks.
    private val file = File(context.noBackupFilesDir, "sign-in")
    private val unfinished = File(context.noBackupFilesDir, "sign-in.new")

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
        assertTrue(keys.held.isEmpty())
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
            good.changedAt(2),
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

        val slot = keys.held.keys.single()
        keys.create(slot)
        assertNull(restart())
        keys.held.clear()
        assertNull(restart())

        store.save(signIn("https://films.example.com"))
        assertNotNull(restart())
    }

    @Test
    fun aKeystoreThatFailsForAWhileCostsNoSignIn() {
        store.save(signIn("https://films.example.com"))
        val kept = file.readBytes()

        keys.findFails = true
        assertNull(store.load())
        assertArrayEquals(kept, file.readBytes())

        keys.findFails = false
        assertEquals(SECRET, store.load()?.credential)
    }

    @Test
    fun signingInWorksWhenTheOldKeyStoppedWorking() {
        store.save(signIn("https://films.example.com"))
        keys.findFails = true

        store.save(signIn("https://films.example.com", "another-made-up-credential"))

        keys.findFails = false
        assertEquals("another-made-up-credential", restart()?.credential)
    }

    @Test
    fun aKeystoreThatCannotMakeAKeyLeavesTheSignInThatWasThere() {
        store.save(signIn("https://films.example.com"))
        keys.createFails = true

        assertThrows(KeyStoreException::class.java) { store.save(signIn("https://other.example.com", "new")) }

        assertEquals(SECRET, restart()?.credential)
    }

    @Test
    fun aSealThatFailsLeavesTheSignInThatWasThere() {
        store.save(signIn("https://films.example.com"))
        keys.createsUnusable = true

        assertThrows(InvalidKeyException::class.java) { store.save(signIn("https://other.example.com", "new")) }

        assertEquals(SECRET, restart()?.credential)
    }

    @Test
    fun aWriteThatFailsLeavesTheSignInThatWasThere() {
        store.save(signIn("https://films.example.com"))
        unfinished.mkdirs()

        assertThrows(IOException::class.java) { store.save(signIn("https://other.example.com", "new")) }

        assertEquals(SECRET, restart()?.credential)
    }

    @Test
    fun aSaveThatCannotBePutInPlaceSaysSoAndKeepsTheSignInThatWasThere() {
        store.save(signIn("https://films.example.com"))
        // The half-written file can still be written to, but nothing can be renamed.
        unfinished.writeText("left behind")
        assertTrue(context.noBackupFilesDir.setWritable(false))

        try {
            assertThrows(IOException::class.java) { store.save(signIn("https://other.example.com", "new")) }
        } finally {
            context.noBackupFilesDir.setWritable(true)
        }

        assertEquals(SECRET, restart()?.credential)
    }

    @Test
    fun aSaveCutShortLeavesTheSignInThatWasThere() {
        store.save(signIn("https://films.example.com"))
        unfinished.writeBytes(file.readBytes().copyOf(7))

        assertEquals(SECRET, restart()?.credential)
        store.save(signIn("https://films.example.com", "another-made-up-credential"))
        assertEquals("another-made-up-credential", restart()?.credential)
    }

    @Test
    fun aReplacedSignInCannotBeBroughtBack() {
        store.save(signIn("https://films.example.com"))
        val old = file.readBytes()
        store.save(signIn("https://films.example.com", "another-made-up-credential"))

        file.writeBytes(old)

        assertNull(restart())
    }

    @Test
    fun anOldKeyThatCannotBeDeletedDoesNotFailTheSignIn() {
        store.save(signIn("https://films.example.com"))
        keys.deleteFails = true
        store.save(signIn("https://films.example.com", "another-made-up-credential"))
        assertEquals("another-made-up-credential", restart()?.credential)

        keys.deleteFails = false
        store.clear()

        assertTrue(keys.held.isEmpty())
    }

    @Test
    fun signingOutRemovesWhatACutShortSaveLeft() {
        unfinished.apply { parentFile?.mkdirs() }.writeText("left behind")

        store.clear()

        assertFalse(unfinished.exists())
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
        keys.deleteFails = true
        // A directory with something in it cannot be deleted like the file can.
        File(file, "held").apply { parentFile?.mkdirs() }.writeText("held")

        assertThrows(IllegalStateException::class.java) { store.clear() }
    }

    @Test
    fun storesUsedFromManyThreadsAlwaysReadAWholeSignIn() {
        val threads = Executors.newFixedThreadPool(8)
        val results = (0 until 200).map { turn ->
            threads.submit {
                val own = SignInStore(context, keys)
                own.save(signIn("https://server$turn.example.com", "credential-$turn"))
                val read = checkNotNull(own.load())
                assertEquals("credential-" + read.server.url.host.removePrefix("server").substringBefore('.'), read.credential)
            }
        }

        results.forEach { it.get() }
        threads.shutdown()
    }

    private fun restart(): SignIn? = SignInStore(context, keys).load()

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

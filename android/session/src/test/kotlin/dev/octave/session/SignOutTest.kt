package dev.octave.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException
import java.security.KeyStoreException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SignOutTest : SignInFixture() {
    @Test
    fun signingOutRemovesTheSignInAndItsKey() {
        store.save(signIn("https://films.example.com"))

        store.clear()

        assertNull(restart())
        assertFalse(file.exists())
        assertTrue(keys.held.isEmpty())
    }

    @Test
    fun aSignOutWhoseKeyStaysSaysSoAndCanBeTriedAgain() {
        store.save(signIn("https://films.example.com"))
        val old = file.readBytes()
        keys.deleteFails = true

        assertThrows(KeyStoreException::class.java) { store.clear() }
        assertNull(restart())

        keys.deleteFails = false
        store.clear()
        assertTrue(keys.held.isEmpty())
        file.writeBytes(old)
        assertNull(restart())
    }

    @Test
    fun aSignOutCutShortWhileDeletingKeysLeavesNoSignInToRead() {
        store.save(signIn("https://films.example.com"))
        val dies = object : SealingKeys by keys {
            override fun delete(name: String) = throw Error("the process ends here")
        }

        assertThrows(Error::class.java) { SignInStore(context, dies) {}.clear() }

        assertNull(restart())
    }

    @Test
    fun aSignOutThatCannotRemoveTheFileLeavesTheViewerSignedIn() {
        store.save(signIn("https://films.example.com"))
        assertTrue(context.noBackupFilesDir.setWritable(false))

        try {
            assertThrows(IOException::class.java) { store.clear() }
        } finally {
            context.noBackupFilesDir.setWritable(true)
        }

        assertEquals(SECRET, restart()?.credential)
    }

    @Test
    fun aSignOutThatMayNotBeOnDiskSaysSoAndKeepsTheKey() {
        store.save(signIn("https://films.example.com"))
        val old = file.readBytes()
        syncFails = true

        assertThrows(IOException::class.java) { store.clear() }

        // A power cut now may bring the file back, and the viewer was not told they signed out.
        file.writeBytes(old)
        assertEquals(SECRET, restart()?.credential)
        syncFails = false
        store.clear()
        assertNull(restart())
    }

    @Test
    fun signingOutRemovesWhatACutShortSaveLeft() {
        unfinished.apply { parentFile?.mkdirs() }.writeText("left behind")

        store.clear()

        assertFalse(unfinished.exists())
    }

    @Test
    fun aSignOutWithNoWorkingKeystoreRemovesTheFileAndSaysItIsNotDone() {
        store.save(signIn("https://films.example.com"))

        assertThrows(Exception::class.java) { SignInStore(context).clear() }

        assertFalse(file.exists())
    }
}

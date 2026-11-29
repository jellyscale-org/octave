package dev.octave.session

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * The AES-GCM keys that seal what the app keeps, one to a slot. A new record gets a new key in the slot
 * the kept one does not use, so the kept one stays readable until its replacement is on disk.
 */
internal interface SealingKeys {
    fun find(slot: Int): SecretKey?

    /** Replaces any key in the slot. */
    fun create(slot: Int): SecretKey

    fun delete(slot: Int)
}

private const val PROVIDER = "AndroidKeyStore"

private fun alias(slot: Int) = "dev.octave.session.sign-in.$slot"

/**
 * Keys the Android Keystore holds: their bytes never enter the app and are in no backup.
 * They ask for no screen lock, because a TV has none.
 */
internal object KeystoreSealingKeys : SealingKeys {
    override fun find(slot: Int): SecretKey? = keystore().getKey(alias(slot), null) as SecretKey?

    override fun create(slot: Int): SecretKey {
        val spec = KeyGenParameterSpec.Builder(alias(slot), KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER)
        generator.init(spec)
        return generator.generateKey()
    }

    override fun delete(slot: Int) = keystore().deleteEntry(alias(slot))

    private fun keystore(): KeyStore = KeyStore.getInstance(PROVIDER).apply { load(null) }
}

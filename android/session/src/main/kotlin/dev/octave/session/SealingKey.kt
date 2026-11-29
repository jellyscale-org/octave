package dev.octave.session

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/** The one AES-GCM key that seals what the app keeps. */
internal interface SealingKey {
    fun find(): SecretKey?

    /** Replaces any key there is. */
    fun create(): SecretKey

    fun delete()
}

private const val PROVIDER = "AndroidKeyStore"
private const val ALIAS = "dev.octave.session.sign-in"

/**
 * A key the Android Keystore holds: its bytes never enter the app and are in no backup.
 * It asks for no screen lock, because a TV has none.
 */
internal object KeystoreSealingKey : SealingKey {
    override fun find(): SecretKey? = keystore().getKey(ALIAS, null) as SecretKey?

    override fun create(): SecretKey {
        val spec = KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER)
        generator.init(spec)
        return generator.generateKey()
    }

    override fun delete() = keystore().deleteEntry(ALIAS)

    private fun keystore(): KeyStore = KeyStore.getInstance(PROVIDER).apply { load(null) }
}

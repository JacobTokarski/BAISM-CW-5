package com.example.baism_cw_5.crypto

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.spec.MGF1ParameterSpec
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.OAEPParameterSpec
import javax.crypto.spec.PSource
import javax.crypto.spec.SecretKeySpec


data class DecryptedMessageResult(
    val plaintext: String,
    val ivBytesCount: Int,
    val cipherAndTagBytesCount: Int,
)

object HybridCryptoManager {

    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "baism_cw5_rsa_key"
    private const val RSA_TRANSFORMATION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding"
    private const val AES_TRANSFORMATION = "AES/GCM/NoPadding"

    private const val GCM_IV_LENGTH_BYTES = 12
    private const val GCM_TAG_LENGTH_BITS = 128

    private var cachedAesKey: SecretKey? = null

    fun hasAesKey(): Boolean = cachedAesKey != null

    fun getOrCreatePublicKeyBase64(): String {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

        if (!keyStore.containsAlias(KEY_ALIAS)) {
            val keyPairGenerator = KeyPairGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_RSA,
                ANDROID_KEYSTORE
            )
            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setKeySize(2048)
                .setDigests(KeyProperties.DIGEST_SHA256, KeyProperties.DIGEST_SHA1)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_RSA_OAEP)
                .build()

            keyPairGenerator.initialize(spec)
            keyPairGenerator.generateKeyPair()
        }

        cachedAesKey = null

        val publicKey = keyStore.getCertificate(KEY_ALIAS).publicKey
        return Base64.encodeToString(publicKey.encoded, Base64.NO_WRAP)
    }

    fun decryptAndStoreAesKey(encryptedSecretBase64: String): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val privateKey = keyStore.getKey(KEY_ALIAS, null) as? PrivateKey
            ?: throw IllegalStateException("Brak klucza prywatnego RSA w Keystore. Wykonaj najpierw krok 1.")

        val encryptedBytes = Base64.decode(encryptedSecretBase64, Base64.DEFAULT)

        val cipher = Cipher.getInstance(RSA_TRANSFORMATION)
        val oaepParams = OAEPParameterSpec(
            "SHA-256",
            "MGF1",
            MGF1ParameterSpec.SHA256,
            PSource.PSpecified.DEFAULT
        )
        cipher.init(Cipher.DECRYPT_MODE, privateKey, oaepParams)

        val aesKeyBytes = cipher.doFinal(encryptedBytes)
        val secretKey = SecretKeySpec(aesKeyBytes, "AES")
        cachedAesKey = secretKey
        return secretKey
    }


    fun decryptMessage(ciphertextBase64: String): DecryptedMessageResult {
        val secretKey = cachedAesKey
            ?: throw IllegalStateException("najpierw krok 2")

        val combinedBytes = Base64.decode(ciphertextBase64, Base64.DEFAULT)
        if (combinedBytes.size <= GCM_IV_LENGTH_BYTES + 16) {
            throw IllegalArgumentException("Odebrany pakiet jest zbyt krótki, aby zawierać IV i tag GCM.")
        }

        val iv = combinedBytes.copyOfRange(0, GCM_IV_LENGTH_BYTES)
        val cipherWithTag = combinedBytes.copyOfRange(GCM_IV_LENGTH_BYTES, combinedBytes.size)

        val cipher = Cipher.getInstance(AES_TRANSFORMATION)
        val gcmSpec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec)

        val decryptedBytes = cipher.doFinal(cipherWithTag)
        val plaintext = String(decryptedBytes, Charsets.UTF_8)

        return DecryptedMessageResult(
            plaintext = plaintext,
            ivBytesCount = iv.size,
            cipherAndTagBytesCount = cipherWithTag.size
        )
    }
}
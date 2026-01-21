package com.example.myapplication.keys

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class KeyStoreInit { // a class helper that generate key if he don't exist and encrypt refresh token
    private val ANDROID_KEYSTORE = "AndroidKeyStore" // keystore name
    val KEY_ALIAS = "refresh_token_key"//keyname


    // Starts only with MainActivity
    fun generateSecretKeyIfNeeded() {// generate key if he don't exist
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

        if (keyStore.containsAlias(KEY_ALIAS)) return // if exist so we stop
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )

        val parameterSpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        ).run {
            setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            setKeySize(256)
            build()
        }

        keyGenerator.init(parameterSpec)
        keyGenerator.generateKey()

    }
    private fun getSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return (keyStore.getKey(KEY_ALIAS, null) as SecretKey)
    }
    data class EncryptedData(
        val cipherTextBase64: String,
        val ivBase64: String
    )

    fun encryptRefreshToken(plainToken: String): EncryptedData {
        val secretKey = getSecretKey()

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)

        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainToken.toByteArray(Charsets.UTF_8))

        val cipherTextBase64 = Base64.encodeToString(cipherBytes, Base64.NO_WRAP)
        val ivBase64 = Base64.encodeToString(iv, Base64.NO_WRAP)

        return EncryptedData(cipherTextBase64, ivBase64)
    }

    fun decryptRefreshToken(data: EncryptedData): String {
        val secretKey = getSecretKey()

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")

        val ivBytes = Base64.decode(data.ivBase64, Base64.NO_WRAP)
        val spec = GCMParameterSpec(128, ivBytes)

        cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)

        val cipherBytes = Base64.decode(data.cipherTextBase64, Base64.NO_WRAP)
        val plainBytes = cipher.doFinal(cipherBytes)

        return String(plainBytes, Charsets.UTF_8)
    }


}
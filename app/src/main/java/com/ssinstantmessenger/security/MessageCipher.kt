
package com.ssinstantmessenger.security

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object MessageCipher {

    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_LENGTH = 12
    private const val TAG_LENGTH = 128

    fun encrypt(
        message: String,
        sharedKey: SecretKey
    ): String {
        val iv = ByteArray(IV_LENGTH)
        SecureRandom().nextBytes(iv)

        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(
            Cipher.ENCRYPT_MODE,
            sharedKey,
            GCMParameterSpec(TAG_LENGTH, iv)
        )

        val encrypted = cipher.doFinal(
            message.toByteArray(Charsets.UTF_8)
        )

        val combined = iv + encrypted

        return Base64.encodeToString(
            combined,
            Base64.NO_WRAP
        )
    }

    fun decrypt(
        encryptedMessage: String,
        sharedKey: SecretKey
    ): String {
        val combined = Base64.decode(
            encryptedMessage,
            Base64.NO_WRAP
        )

        require(combined.size >= IV_LENGTH + 16) {
            "Invalid encrypted message"
        }

        val iv = combined.copyOfRange(0, IV_LENGTH)
        val ciphertext = combined.copyOfRange(
            IV_LENGTH,
            combined.size
        )

        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(
            Cipher.DECRYPT_MODE,
            sharedKey,
            GCMParameterSpec(TAG_LENGTH, iv)
        )

        return String(
            cipher.doFinal(ciphertext),
            Charsets.UTF_8
        )
    }
}

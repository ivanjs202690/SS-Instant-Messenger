
package com.ssinstantmessenger.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.Signature
import java.security.spec.ECGenParameterSpec

class IdentityKeyManager {

    private val alias = "ss_instant_messenger_identity"

    private fun getKeyStore(): KeyStore {
        return KeyStore.getInstance("AndroidKeyStore").apply {
            load(null)
        }
    }

    fun getOrCreateKeyPair(): KeyPair {
        val keyStore = getKeyStore()

        if (keyStore.containsAlias(alias)) {
            val privateKey = keyStore.getKey(alias, null)
            val publicKey = keyStore.getCertificate(alias).publicKey

            return KeyPair(publicKey, privateKey as java.security.PrivateKey)
        }

        val generator = KeyPairGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_EC,
            "AndroidKeyStore"
        )

        generator.initialize(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_SIGN or
                    KeyProperties.PURPOSE_VERIFY
            )
                .setAlgorithmParameterSpec(
                    ECGenParameterSpec("secp256r1")
                )
                .setDigests(KeyProperties.DIGEST_SHA256)
                .build()
        )

        return generator.generateKeyPair()
    }

    fun getPublicKeyCode(): String {
        val publicKey = getOrCreateKeyPair().public.encoded

        return Base64.encodeToString(
            publicKey,
            Base64.NO_WRAP
        )
    }

    fun sign(data: ByteArray): ByteArray {
        val privateKey = getOrCreateKeyPair().private

        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initSign(privateKey)
        signature.update(data)

        return signature.sign()
    }
}

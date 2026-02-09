package com.example.mydscumi.data.services

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.web3j.crypto.Keys
import org.web3j.utils.Numeric
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.cert.Certificate
import java.security.interfaces.ECPublicKey
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECPublicKeySpec

/**
 * Service to handle Android Keystore operations, specifically for generating
 * hardware-backed keys and performing key attestation.
 */
class KeyAttestationService(private val context: Context) {

    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    companion object {
        private const val KEY_ALIAS_PREFIX = "dscumi_hw_key_"
    }

    /**
     * Generates a new hardware-backed EC key pair with attestation.
     * The key requires biometric authentication for every use.
     *
     * @param walletAddress The user's wallet address, used to create a unique alias.
     * @return A Triple containing the hardware key address, the public key bytes, and the attestation chain.
     */
    fun generateAttestedKeyPair(walletAddress: String): Triple<String, ByteArray, String> {
        val keyAlias = "$KEY_ALIAS_PREFIX$walletAddress"

        // Check if key already exists, if so, delete it to generate a new one.
        // In a real app, you might want to reuse existing keys.
        if (keyStore.containsAlias(keyAlias)) {
            keyStore.deleteEntry(keyAlias)
        }

        val keyPairGenerator = KeyPairGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_EC,
            "AndroidKeyStore"
        )
        
        val attestationChallenge = walletAddress.toByteArray() // Use wallet address as the attestation challenge

        val parameterSpec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_SIGN
        ).run {
            setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1")) // Or "secp256k1" if supported
            setDigests(KeyProperties.DIGEST_SHA256)

            // Require the user to authenticate with a biometric credential every time the key is used.
            setUserAuthenticationRequired(true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                // On Android 11+, you can set how long authentication is valid. 0 means every time.
                setUserAuthenticationValidityDurationSeconds(0)
            }
            
            // Enable key attestation
            setAttestationChallenge(attestationChallenge)
            
            build()
        }

        keyPairGenerator.initialize(parameterSpec)
        val keyPair = keyPairGenerator.generateKeyPair()

        // Get the certificate chain, which includes the attestation data
        val certificateChain: Array<Certificate> = keyStore.getCertificateChain(keyAlias)

        // The first certificate in the chain is the leaf certificate for the key pair.
        val publicKey = keyPair.public
        val hardwareKeyAddress = getEthereumAddressFromPublicKey(publicKey)

        // Concatenate and Base64 encode the certificate chain
        val attestationChainString = certificateChain.joinToString(",") { cert ->
            Base64.encodeToString(cert.encoded, Base64.NO_WRAP)
        }
        
        return Triple(hardwareKeyAddress, publicKey.encoded, attestationChainString)
    }

    private fun getEthereumAddressFromPublicKey(publicKey: java.security.PublicKey): String {
        val ecPublicKey = publicKey as ECPublicKey
        val ecPoint = ecPublicKey.w
        val x = ecPoint.affineX
        val y = ecPoint.affineY

        val xBytes = Numeric.toBytesPadded(x, 32)
        val yBytes = Numeric.toBytesPadded(y, 32)

        val uncompressedPublicKeyBytes = ByteArray(64)
        System.arraycopy(xBytes, 0, uncompressedPublicKeyBytes, 0, 32)
        System.arraycopy(yBytes, 0, uncompressedPublicKeyBytes, 32, 32)

        return "0x" + Keys.getAddress(uncompressedPublicKeyBytes)
    }

    /**
     * Signs a given challenge using the hardware-backed private key.
     * This will trigger a biometric prompt for the user.
     *
     * @param walletAddress The user's wallet address to identify the key.
     * @param challenge The data to be signed.
     * @return The ECDSA signature as a byte array.
     */
    fun signChallenge(walletAddress: String, challenge: ByteArray): ByteArray {
        val keyAlias = "$KEY_ALIAS_PREFIX$walletAddress"
        val privateKey = keyStore.getKey(keyAlias, null) as java.security.PrivateKey

        val signature = java.security.Signature.getInstance("SHA256withECDSA")
        signature.initSign(privateKey)
        signature.update(challenge)

        return signature.sign()
    }
}

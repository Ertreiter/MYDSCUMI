package com.example.mydscumi.data.wallet

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.web3j.crypto.Credentials
import org.web3j.crypto.ECKeyPair
import org.web3j.crypto.Keys
import org.web3j.utils.Numeric
import java.math.BigInteger

// Create DataStore instance
private val Context.datastore: DataStore<Preferences> by preferencesDataStore(name = "wallet_preferences")

class WalletService {

    private var datastore: DataStore<Preferences>? = null

    companion object {
        private const val TAG = "WalletService"
        private const val CURRENT_WALLET_KEY = "current_wallet_address"
        private const val CURRENT_PRIVATE_KEY = "current_private_key"
        private const val WALLET_TYPE_KEY = "wallet_type"  // Added to track wallet type
    }

    fun initialize(context: Context) {
        datastore = context.datastore
    }

    /**
     * Gets the current wallet address from preferences
     */
    fun getCurrentWalletAddress(): String {
        return try {
            val preferences = runBlocking { datastore?.data?.first() }
            preferences?.get(stringPreferencesKey(CURRENT_WALLET_KEY)) ?: ""
        } catch (e: Exception) {
            Log.e(TAG, "Error getting current wallet address", e)
            ""
        }
    }

    /**
     * Gets current credentials from the stored private key
     */
    fun getCurrentCredentials(): Credentials {
        try {
            val preferences = runBlocking { datastore?.data?.first() }
            val privateKey = preferences?.get(stringPreferencesKey(CURRENT_PRIVATE_KEY)) ?: ""
            if (privateKey.isNotEmpty()) {
                try {
                    return Credentials.create(privateKey.removePrefix("0x"))
                } catch (e: Exception) {
                    Log.e(TAG, "Invalid private key found in storage. Generating a new wallet.", e)
                }
            }
            // Generate a new wallet if none exists or if the stored key is invalid
            val newWallet = generateWallet()
            runBlocking {
                datastore?.edit { prefs ->
                    prefs[stringPreferencesKey(CURRENT_WALLET_KEY)] = newWallet.address
                    prefs[stringPreferencesKey(CURRENT_PRIVATE_KEY)] = newWallet.privateKey
                    prefs[stringPreferencesKey(WALLET_TYPE_KEY)] = "INTERNAL"
                }
            }
            return Credentials.create(newWallet.privateKey.removePrefix("0x"))
        } catch (e: Exception) {
            Log.e(TAG, "Error getting current credentials. Generating a new wallet as a fallback.", e)
            // Fallback to generating a new wallet in case of any other error
            val newWallet = generateWallet()
            runBlocking {
                datastore?.edit { prefs ->
                    prefs[stringPreferencesKey(CURRENT_WALLET_KEY)] = newWallet.address
                    prefs[stringPreferencesKey(CURRENT_PRIVATE_KEY)] = newWallet.privateKey
                    prefs[stringPreferencesKey(WALLET_TYPE_KEY)] = "INTERNAL"
                }
            }
            return Credentials.create(newWallet.privateKey.removePrefix("0x"))
        }
    }

    /**
     * Sets external wallet credentials (like from MetaMask)
     */
    fun setExternalWallet(address: String, type: String = "EXTERNAL") {
        runBlocking {
            datastore?.edit { preferences ->
                preferences[stringPreferencesKey(CURRENT_WALLET_KEY)] = address
                preferences[stringPreferencesKey(WALLET_TYPE_KEY)] = type
                // Don't set private key for external wallets
            }
        }
    }

    /**
     * Checks if the current wallet is an external one (like MetaMask)
     */
    fun isExternalWallet(): Boolean {
        return try {
            val preferences = runBlocking { datastore?.data?.first() }
            val walletType = preferences?.get(stringPreferencesKey(WALLET_TYPE_KEY)) ?: "INTERNAL"
            walletType == "EXTERNAL"
        } catch (e: Exception) {
            Log.e(TAG, "Error checking wallet type", e)
            false
        }
    }

    /**
     * Gets the wallet type (INTERNAL, EXTERNAL, MANUAL)
     */
    fun getWalletType(): String {
        return try {
            val preferences = runBlocking { datastore?.data?.first() }
            preferences?.get(stringPreferencesKey(WALLET_TYPE_KEY)) ?: "INTERNAL"
        } catch (e: Exception) {
            Log.e(TAG, "Error getting wallet type", e)
            "INTERNAL"
        }
    }

    /**
     * Generates a new Ethereum-compatible wallet
     */
    fun generateWallet(): WalletInfo {
        try {
            val ecKeyPair = Keys.createEcKeyPair()
            val credentials = Credentials.create(ecKeyPair)
            val address = credentials.address
            val privateKey = Numeric.toHexStringWithPrefix(ecKeyPair.privateKey)

            return WalletInfo(
                address = address,
                privateKey = privateKey,
                publicKey = Numeric.toHexStringWithPrefix(ecKeyPair.publicKey)
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error generating wallet", e)
            throw e
        }
    }

    /**
     * Imports a wallet from a private key and saves it to preferences
     */
    fun importWalletFromPrivateKey(privateKey: String): WalletInfo {
        try {
            val cleanPrivateKey = privateKey.removePrefix("0x")
            val privateKeyBigInt = BigInteger(cleanPrivateKey, 16)
            val ecKeyPair = org.web3j.crypto.ECKeyPair.create(privateKeyBigInt)
            val credentials = Credentials.create(ecKeyPair)

            val walletInfo = WalletInfo(
                address = credentials.address,
                privateKey = privateKey,
                publicKey = Numeric.toHexStringWithPrefix(credentials.ecKeyPair.publicKey)
            )

            // Save the imported wallet to preferences
            runBlocking {
                datastore?.edit { preferences ->
                    preferences[stringPreferencesKey(CURRENT_WALLET_KEY)] = walletInfo.address
                    preferences[stringPreferencesKey(CURRENT_PRIVATE_KEY)] = walletInfo.privateKey
                    preferences[stringPreferencesKey(WALLET_TYPE_KEY)] = "INTERNAL"
                }
            }

            return walletInfo
        } catch (e: Exception) {
            Log.e(TAG, "Error importing wallet from private key", e)
            throw e
        }
    }

    /**
     * Gets credentials from private key
     */
    fun getCredentialsFromPrivateKey(privateKey: String): Credentials {
        return Credentials.create(privateKey.removePrefix("0x"))
    }

    /**
     * Validates an Ethereum address
     */
    fun isValidAddress(address: String): Boolean {
        return try {
            // Simple validation - check if it's a valid hex address
            val cleanAddress = address.removePrefix("0x")
            if (cleanAddress.length != 40) return false

            // Check if all characters are valid hex
            cleanAddress.all { it in "0123456789abcdefABCDEF" }
        } catch (e: Exception) {
            Log.e(TAG, "Error validating address", e)
            false
        }
    }

    /**
     * Signs a message with the wallet's private key
     */
    fun signMessage(message: String, privateKey: String): String {
        try {
            val credentials = getCredentialsFromPrivateKey(privateKey)
            val messageHash = org.web3j.crypto.Hash.sha3(message.toByteArray())
            val signature = org.web3j.crypto.Sign.signMessage(messageHash, credentials.ecKeyPair)

            return org.web3j.utils.Numeric.toHexString(signature.r) +
                   org.web3j.utils.Numeric.toHexStringNoPrefix(signature.s) +
                   String.format("%02x", signature.v)
        } catch (e: Exception) {
            Log.e(TAG, "Error signing message", e)
            throw e
        }
    }

    /**
     * Verifies a signature against a message and address
     */
    fun verifySignature(message: String, signature: String, address: String): Boolean {
        try {
            val messageHash = org.web3j.crypto.Hash.sha3(message.toByteArray())
            val signatureBytes = org.web3j.utils.Numeric.hexStringToByteArray(signature)

            // Extract r, s, v from the signature
            val r = BigInteger(1, signatureBytes.sliceArray(0..31))
            val s = BigInteger(1, signatureBytes.sliceArray(32..63))
            val v = signatureBytes[64].toInt()

            val signatureData = org.web3j.crypto.Sign.SignatureData(v.toByte(), r.toByteArray(), s.toByteArray())
            val key = org.web3j.crypto.Sign.signedMessageToKey(messageHash, signatureData)
            val recoveredAddress = "0x" + org.web3j.crypto.Keys.getAddress(key)

            return recoveredAddress.equals(address, ignoreCase = true)
        } catch (e: Exception) {
            Log.e(TAG, "Error verifying signature", e)
            return false
        }
    }

    /**
     * Clears the current wallet from storage
     */
    fun clearWallet() {
        runBlocking {
            datastore?.edit { preferences ->
                preferences.remove(stringPreferencesKey(CURRENT_WALLET_KEY))
                preferences.remove(stringPreferencesKey(CURRENT_PRIVATE_KEY))
                preferences.remove(stringPreferencesKey(WALLET_TYPE_KEY))
            }
        }
    }
}

data class WalletInfo(
    val address: String,
    val privateKey: String,
    val publicKey: String
)
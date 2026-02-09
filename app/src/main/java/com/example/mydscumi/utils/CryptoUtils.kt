package com.example.mydscumi.utils

import android.util.Log
import org.bouncycastle.jce.provider.BouncyCastleProvider
import java.security.Security

object CryptoUtils {
    private const val TAG = "CryptoUtils"

    fun initializeSecurityProvider() {
        try {
            // Remove the provider if it's already there to ensure a clean registration
            Security.removeProvider(BouncyCastleProvider.PROVIDER_NAME)
            
            // Add Bouncy Castle as a security provider
            val position = Security.addProvider(BouncyCastleProvider())
            if (position != -1) {
                Log.i(TAG, "Bouncy Castle provider successfully registered at position: $position")
            } else {
                Log.e(TAG, "Failed to register Bouncy Castle provider.")
                throw IllegalStateException("Could not add Bouncy Castle provider")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Security provider initialization failed", e)
            throw IllegalStateException("Security provider initialization failed", e)
        }
    }
}
package com.example.mydscumi.utils

import android.content.Intent
import android.net.Uri
import android.util.Log
import com.example.mydscumi.data.wallet.WalletConnectionService

import com.example.mydscumi.ui.viewmodel.IdentityViewModel

/**
 * Handles deep links for wallet connections
 * Processes URLs that may come from MetaMask or other wallet apps
 */
object WalletDeepLinkHandler {
    private const val TAG = "WalletDeepLinkHandler"

    fun handleDeepLink(intent: Intent, walletConnectionService: WalletConnectionService, identityViewModel: IdentityViewModel): Boolean {
        val data: Uri? = intent.data
        if (data != null) {
            Log.d(TAG, "Handling deep link: $data")

            when {
                // Handle mydscumi:// scheme links
                data.scheme.equals("mydscumi", ignoreCase = true) -> {
                    return handleCustomScheme(data, walletConnectionService, identityViewModel)
                }
                // Handle https://mydscumi.com links
                data.scheme.equals("https", ignoreCase = true) &&
                    data.host.equals("mydscumi.com", ignoreCase = true) -> {
                    return handleWebLink(data, walletConnectionService)
                }
                // Handle MetaMask deep links
                data.toString().contains("metamask") || 
                data.toString().contains("walletconnect") -> {
                    return handleWalletConnect(data, walletConnectionService)
                }
                else -> {
                    Log.d(TAG, "Unhandled deep link: ${data.toString()}")
                    return false
                }
            }
        }
        return false
    }

    private fun handleCustomScheme(uri: Uri, walletConnectionService: WalletConnectionService, identityViewModel: IdentityViewModel): Boolean {
        Log.d(TAG, "Handling custom scheme: ${uri.path}")

        when (uri.path) {
            "/connect" -> {
                val address = uri.getQueryParameter("address")
                if (!address.isNullOrEmpty()) {
                    walletConnectionService.connectExternalWallet(address)
                    // Update MetaMask service to handle the connection success
                    com.example.mydscumi.data.services.MetaMaskService.getInstance().handleConnectionSuccess(address)
                    return true
                }
            }
            "/verify" -> {
                val address = uri.getQueryParameter("address")
                if (!address.isNullOrEmpty()) {
                    walletConnectionService.verifyWallet(address)
                    return true
                }
            }
            "/transaction/register" -> {
                val txHash = uri.getQueryParameter("txHash")
                if (!txHash.isNullOrEmpty()) {
                    // Assuming we want to log success or update UI state, but the viewModel doesn't expose a method for this
                    // We can potentially trigger a refresh or similar action
                    Log.d(TAG, "Registration success via deep link: $txHash")
                    return true
                }
                val error = uri.getQueryParameter("error")
                if (!error.isNullOrEmpty()) {
                    Log.e(TAG, "Registration error via deep link: $error")
                    return true
                }
            }
        }
        return false
    }

    private fun handleWebLink(uri: Uri, walletConnectionService: WalletConnectionService): Boolean {
        Log.d(TAG, "Handling web link: ${uri.path}")

        // Handle web-based wallet connections
        when (uri.path) {
            "/connect" -> {
                val address = uri.getQueryParameter("address")
                if (!address.isNullOrEmpty()) {
                    walletConnectionService.connectExternalWallet(address)
                    // Update MetaMask service to handle the connection success
                    com.example.mydscumi.data.services.MetaMaskService.getInstance().handleConnectionSuccess(address)
                    return true
                }
            }
        }
        return false
    }

    private fun handleWalletConnect(uri: Uri, walletConnectionService: WalletConnectionService): Boolean {
        Log.d(TAG, "Handling wallet connect: $uri")

        // Extract connection parameters from WalletConnect URI
        // This is a simplified implementation - in a real app, you'd parse the WC URI properly
        walletConnectionService.handleWalletConnectUri(uri.toString())
        
        // If the URI contains a wallet address as a parameter, process it
        val address = uri.getQueryParameter("address") ?: uri.getQueryParameter("a")
        if (!address.isNullOrEmpty()) {
            walletConnectionService.connectExternalWallet(address)
            // Update MetaMask service to handle the connection success
            com.example.mydscumi.data.services.MetaMaskService.getInstance().handleConnectionSuccess(address)
            return true
        }
        return true
    }
}
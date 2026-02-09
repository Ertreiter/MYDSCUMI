package com.example.mydscumi.data.wallet

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.example.mydscumi.data.models.WalletConnectionState
import com.example.mydscumi.data.services.MetaMaskService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class WalletConnectionService {

    companion object {
        private const val TAG = "WalletConnectionService"
        private const val METAMASK_PACKAGE = "io.metamask"
        private const val METAMASK_URL = "https://metamask.io/download/"
        
        @JvmStatic
        fun getInstance(): WalletConnectionService {
            return WalletConnectionService()
        }
    }

    private val _connectionState = MutableStateFlow<WalletConnectionState>(WalletConnectionState.Disconnected)
    val connectionState: StateFlow<WalletConnectionState> = _connectionState

    /**
     * Initializes the wallet connection service
     */
    fun initialize() {
        // Currently, we just track connection state
    }

    /**
     * Connect to wallet using MetaMask
     */
    fun connectWallet() {
        // Simulate connection attempt while the service actually connects to MetaMask
        _connectionState.value = WalletConnectionState.Connecting
    }

    /**
     * Opens MetaMask app for wallet connection
     */
    fun openMetaMaskToConnect(context: Context) {
        try {
            MetaMaskService.getInstance().connectToMetaMask(context)
        } catch (e: Exception) {
            Log.e(TAG, "Error opening MetaMask", e)
            _connectionState.value = WalletConnectionState.Error(e.message ?: "MetaMask connection error")
        }
    }

    /**
     * Manually connects to a wallet address
     */
    fun connectToWalletAddress(address: String) {
        if (WalletService().isValidAddress(address)) {
            com.example.mydscumi.DSCUMIApplication.instance.walletService.setExternalWallet(address, "MANUAL")
            _connectionState.value = WalletConnectionState.Connected(address, "manual")
        } else {
            _connectionState.value = WalletConnectionState.Error("Invalid wallet address")
        }
    }

    /**
     * Disconnects the current wallet
     */
    fun disconnectWallet() {
        MetaMaskService.getInstance().disconnect()
        _connectionState.value = WalletConnectionState.Disconnected
    }

    /**
     * Gets the current connected wallet address
     */
    fun getCurrentWalletAddress(): String {
        return com.example.mydscumi.DSCUMIApplication.instance.walletService.getCurrentWalletAddress()
    }

    /**
     * Checks if a wallet is currently connected
     */
    fun isWalletConnected(): Boolean {
        return getCurrentWalletAddress().isNotEmpty()
    }

    /**
     * Gets chain ID of the currently connected wallet
     */
    fun getCurrentChainId(): String {
        // Default to Polygon Amoy testnet
        return "80002"
    }

    /**
     * Connects an external wallet with the specified address
     */
    fun connectExternalWallet(address: String) {
        if (WalletService().isValidAddress(address)) {
            com.example.mydscumi.DSCUMIApplication.instance.walletService.setExternalWallet(address, "EXTERNAL")
            _connectionState.value = WalletConnectionState.Connected(address, "external")
        } else {
            _connectionState.value = WalletConnectionState.Error("Invalid wallet address")
        }
    }

    /**
     * Verifies a wallet with the specified address
     */
    fun verifyWallet(address: String) {
        // Implementation might involve checking the wallet's validity or status
        if (WalletService().isValidAddress(address)) {
            _connectionState.value = WalletConnectionState.Connected(address, "verified")
        } else {
            _connectionState.value = WalletConnectionState.Error("Invalid wallet address for verification")
        }
    }

    /**
     * Handles a WalletConnect URI
     */
    fun handleWalletConnectUri(uri: String) {
        // This would implement proper WalletConnect protocol handling
        Log.d(TAG, "Handling WalletConnect URI: ${uri.take(50)}...")
        
        // For now, just simulate handling it
        _connectionState.value = WalletConnectionState.Connecting
    }
}

/**
 * Represents the various states of wallet connection
 */

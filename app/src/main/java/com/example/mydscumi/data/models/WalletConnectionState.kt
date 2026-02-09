package com.example.mydscumi.data.models

sealed class WalletConnectionState {
    object Disconnected : WalletConnectionState()
    object Connecting : WalletConnectionState()
    data class Connected(val address: String, val type: String) : WalletConnectionState()
    data class Error(val message: String) : WalletConnectionState()
    object NotInstalled : WalletConnectionState()
}

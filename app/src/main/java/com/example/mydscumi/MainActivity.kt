package com.example.mydscumi

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.fragment.app.FragmentActivity
import com.example.mydscumi.ui.screens.MainScreen
import com.example.mydscumi.ui.theme.MYDSCUMITheme
import com.example.mydscumi.ui.viewmodel.IdentityViewModel
import com.example.mydscumi.utils.WalletDeepLinkHandler

class MainActivity : FragmentActivity() {

    private val identityViewModel: IdentityViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Handle any deep links that brought the user to the app
        handleDeepLinkIfNeeded(intent)
        
        setContent {
            var darkMode by remember { mutableStateOf(false) }

            MYDSCUMITheme(darkTheme = darkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = "DSCUMI",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.headlineMedium
                                    )
                                },
                                actions = {
                                    IconButton(onClick = { darkMode = !darkMode }) {
                                        Icon(
                                            imageVector = if (darkMode) Icons.Default.Brightness7 else Icons.Default.Brightness4,
                                            contentDescription = "Toggle dark mode"
                                        )
                                    }
                                }
                            )
                        }
                    ) { innerPadding ->
                        MainScreen(
                            modifier = Modifier.padding(innerPadding).fillMaxSize()
                        )
                    }
                }
            }
        }
    }
    
    private fun handleDeepLinkIfNeeded(intent: Intent) {
        if (intent.data != null) {
            WalletDeepLinkHandler.handleDeepLink(
                intent,
                DSCUMIApplication.instance.walletConnectionService,
                identityViewModel
            )
        }
    }
}

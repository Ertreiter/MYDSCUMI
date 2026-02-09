package com.example.mydscumi.ui.screens.identity

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GroupWork
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mydscumi.DSCUMIApplication
import com.example.mydscumi.ui.viewmodel.IdentityViewModel
import com.example.mydscumi.ui.viewmodel.RegistrationState

@Composable
fun CommunityMembershipScreen() {
    val viewModel: IdentityViewModel = viewModel()
    var showJoinForm by remember { mutableStateOf(true) }
    val currentWalletAddress = DSCUMIApplication.instance.walletService.getCurrentWalletAddress()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 48.dp) // Increased top vertical padding
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Icon(
            imageVector = Icons.Default.GroupWork,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Community Membership",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Join the DSC-UMI community and earn recognition through NFT badges.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        SegmentedControl(showJoinForm) { showJoinForm = it }

        Spacer(modifier = Modifier.height(24.dp))

        if (showJoinForm) {
            JoinCommunityForm(viewModel)
        } else {
            CheckStatusForm(viewModel, currentWalletAddress)
        }

        Spacer(modifier = Modifier.weight(1f))

    }
}

@Composable
private fun SegmentedControl(showJoinForm: Boolean, onToggle: (Boolean) -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                Button(
                    onClick = { onToggle(true) },
                    colors = if (showJoinForm)
                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    else
                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Join Community",
                        color = if (showJoinForm) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                Button(
                    onClick = { onToggle(false) },
                    colors = if (!showJoinForm)
                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    else
                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Check Status",
                        color = if (!showJoinForm) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun JoinCommunityForm(viewModel: IdentityViewModel) {
    var name by remember { mutableStateOf("") }
    var periodJoined by remember { mutableStateOf("") }
    val registrationState by viewModel.registrationState.collectAsStateWithLifecycle()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = periodJoined,
                onValueChange = { periodJoined = it },
                label = { Text("Period/Semester Joined (YYYY/YY)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val periodTimestamp = periodJoined.toLongOrNull() ?: (System.currentTimeMillis() / 1000)
                    // Instead of directly calling with hardcoded biometric data,
                    // trigger biometric authentication first
                    viewModel.startCommunityMembershipRegistration(name, periodTimestamp)
                },
                enabled = name.isNotEmpty() && periodJoined.isNotEmpty() &&
                    registrationState !is RegistrationState.Loading &&
                    registrationState !is RegistrationState.WaitingForBiometric,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (name.isNotEmpty() && periodJoined.isNotEmpty() && registrationState !is RegistrationState.Loading && registrationState !is RegistrationState.WaitingForBiometric)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            ) {
                if (registrationState is RegistrationState.WaitingForBiometric) {
                    Text("Authenticating...")
                } else if (registrationState is RegistrationState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                } else {
                    Text("Register as Member", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
    if (registrationState is RegistrationState.Success || registrationState is RegistrationState.Error) {
        Spacer(modifier = Modifier.height(16.dp))
        RegistrationStatus(registrationState as RegistrationState)
    }
}

@Composable
private fun CheckStatusForm(viewModel: IdentityViewModel, defaultWalletAddress: String) {
    var walletAddress by remember { mutableStateOf(defaultWalletAddress) }
    val identityState by viewModel.identityState.collectAsStateWithLifecycle()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            OutlinedTextField(
                value = walletAddress,
                onValueChange = { walletAddress = it },
                label = { Text("Wallet Address") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.getIdentity(walletAddress) },
                enabled = walletAddress.isNotEmpty() && identityState !is com.example.mydscumi.ui.viewmodel.IdentityState.Loading,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (identityState is com.example.mydscumi.ui.viewmodel.IdentityState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Check Status")
                }
            }
        }
    }
    if (identityState is com.example.mydscumi.ui.viewmodel.IdentityState.Success || identityState is com.example.mydscumi.ui.viewmodel.IdentityState.Error) {
        Spacer(modifier = Modifier.height(16.dp))
        IdentityStatus(identityState as com.example.mydscumi.ui.viewmodel.IdentityState)
    }
}

@Composable
private fun RegistrationStatus(state: RegistrationState) {
    when (state) {
        is RegistrationState.Success -> {
            StatusCard(isSuccess = true, title = "Registration Successful!", message = "Transaction: ${state.result.transactionHash}")
        }
        is RegistrationState.Error -> {
            StatusCard(isSuccess = false, title = "Registration Failed", message = state.message)
        }
        else -> {}
    }
}

@Composable
private fun IdentityStatus(state: com.example.mydscumi.ui.viewmodel.IdentityState) {
    when (state) {
        is com.example.mydscumi.ui.viewmodel.IdentityState.Success -> {
            val status = if (state.identity.isCommunityMember) "Tier: ${state.identity.communityTier ?: "Member"}" else "Not a community member"
            StatusCard(isSuccess = true, title = "Community Status: Active", message = "Wallet: ${state.identity.walletAddress}\n$status")
        }
        is com.example.mydscumi.ui.viewmodel.IdentityState.Error -> {
            StatusCard(isSuccess = false, title = "Status Check Failed", message = state.message)
        }
        else -> {}
    }
}

@Composable
private fun StatusCard(isSuccess: Boolean, title: String, message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSuccess) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = if (isSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = message, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

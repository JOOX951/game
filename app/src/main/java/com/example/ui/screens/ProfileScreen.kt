package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.material3.CircularProgressIndicator
import com.example.util.GoogleAuthHelper
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.DeviceProfile
import com.example.data.model.HardwareCatalog
import com.example.data.model.HardwarePreset
import com.example.data.model.ScanHistoryItem
import com.example.data.model.User
import com.example.data.repository.UsernameUpdateResult
import com.example.ui.components.SearchableHardwareDropdown
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SlateCardBackground
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateCardHeader
import com.example.ui.theme.SlateDarkBackground
import com.example.ui.theme.TextMutedSecondary
import com.example.ui.theme.TextWhitePrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    user: User?,
    profile: DeviceProfile?,
    scanHistory: List<ScanHistoryItem>,
    usernameUpdateState: UsernameUpdateResult?,
    onSaveProfile: (DeviceProfile) -> Unit,
    onApplyPreset: (HardwarePreset) -> Unit,
    onSelectScanItem: (ScanHistoryItem) -> Unit,
    onDeleteScanItem: (Long) -> Unit,
    onClearAllData: () -> Unit,
    onGoogleSignIn: (googleId: String, email: String, displayName: String, avatarUrl: String) -> Unit,
    onUpdateUsername: (String) -> Unit,
    onClearUsernameState: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    var selectedGpu by remember(profile) { mutableStateOf(profile?.gpu ?: HardwareCatalog.gpuList[9]) }
    var selectedCpu by remember(profile) { mutableStateOf(profile?.cpu ?: HardwareCatalog.cpuList[5]) }
    var selectedRam by remember(profile) { mutableStateOf(profile?.ramGb ?: 16) }
    var selectedStorage by remember(profile) { mutableStateOf(profile?.storageType ?: "SSD") }
    var selectedOs by remember(profile) { mutableStateOf(profile?.os ?: "Windows 11") }

    var editingUsername by remember(user) { mutableStateOf(user?.username ?: "") }
    val coroutineScope = rememberCoroutineScope()
    var isAuthenticating by remember { mutableStateOf(false) }

    val isGoogleSignedIn = user != null && user.isLoggedIn && user.googleId.isNotBlank() && !user.googleId.startsWith("google_guest")

    LaunchedEffect(usernameUpdateState) {
        if (usernameUpdateState is UsernameUpdateResult.Success) {
            Toast.makeText(context, "Username updated successfully!", Toast.LENGTH_SHORT).show()
            onClearUsernameState()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Page Title Header
        item {
            Text(
                text = "USER PROFILE & HARDWARE RIG",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = TextWhitePrimary,
                letterSpacing = 1.sp
            )
            Text(
                text = "Manage Google authentication, friend ID, and server-linked hardware specs",
                fontSize = 12.sp,
                color = TextMutedSecondary
            )
        }

        // 1. Google Authentication & Gamer Identity Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, CyberCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SlateCardBackground)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Verified, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "GOOGLE AUTHENTICATION & IDENTITY",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                        }

                        if (isGoogleSignedIn) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(NeonEmerald.copy(alpha = 0.2f))
                                    .border(1.dp, NeonEmerald, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Authenticated",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonEmerald
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (isGoogleSignedIn && user != null) {
                        // User Profile Header Info
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (user.avatarUrl.isNotBlank()) {
                                AsyncImage(
                                    model = user.avatarUrl,
                                    contentDescription = "Avatar",
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, CyberCyan, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(CyberPurple)
                                        .border(2.dp, CyberCyan, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = user.displayName.take(1).uppercase().ifBlank { "G" },
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        color = TextWhitePrimary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.displayName.ifBlank { "Gamer" },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhitePrimary
                                )
                                Text(
                                    text = user.email.ifBlank { "google_account@gmail.com" },
                                    fontSize = 12.sp,
                                    color = TextMutedSecondary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Google Account Linked",
                                    fontSize = 10.sp,
                                    color = CyberCyan
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Friend ID Banner & Share Affordance
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SlateCardHeader)
                                .border(1.dp, SlateCardBorder, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "IMMUTABLE FRIEND ID",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextMutedSecondary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${user.username} · Friend ID: ${user.friendId}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = NeonEmerald
                                    )
                                    Text(
                                        text = "Unique code for future group compatibility matching",
                                        fontSize = 10.sp,
                                        color = TextMutedSecondary
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("Friend ID", user.friendId)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "Copied Friend ID: ${user.friendId}", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.testTag("copy_friend_id_btn"),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan)
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy ID", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Username Editor Section
                        Text(
                            text = "EDIT USERNAME (Database Unique)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMutedSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = editingUsername,
                                onValueChange = {
                                    editingUsername = it
                                    if (usernameUpdateState != null) onClearUsernameState()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("username_input"),
                                label = { Text("Username") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberCyan,
                                    unfocusedBorderColor = SlateCardBorder,
                                    focusedTextColor = TextWhitePrimary,
                                    unfocusedTextColor = TextWhitePrimary
                                )
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    onUpdateUsername(editingUsername)
                                },
                                modifier = Modifier.testTag("save_username_btn"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan)
                            ) {
                                Text("Save", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Username Taken Warning & Auto-Suggestions
                        if (usernameUpdateState is UsernameUpdateResult.Taken) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x33FF5252))
                                    .border(1.dp, Color(0xFFFF5252), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "⚠️ Username '$editingUsername' is already taken!",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFF8A80)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Tap a suggested username below to claim it:",
                                        fontSize = 10.sp,
                                        color = TextWhitePrimary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        usernameUpdateState.suggestions.forEach { suggestion ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(CyberCyan)
                                                    .clickable {
                                                        editingUsername = suggestion
                                                        onUpdateUsername(suggestion)
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "@$suggestion",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.Black
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (usernameUpdateState is UsernameUpdateResult.Error) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "⚠️ ${usernameUpdateState.message}",
                                fontSize = 11.sp,
                                color = Color(0xFFFF8A80)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Logout / Switch Account Button
                        OutlinedButton(
                            onClick = {
                                onLogout()
                                Toast.makeText(context, "Signed out of Google account", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("logout_btn"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF5252))
                        ) {
                            Icon(Icons.Filled.Logout, contentDescription = "Logout", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sign Out / Switch Account", fontWeight = FontWeight.Bold)
                        }

                    } else {
                        // Signed Out State Banner
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Icon(
                                Icons.Filled.AccountCircle,
                                contentDescription = null,
                                tint = TextMutedSecondary,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Sign in with Google",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhitePrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Sign in to generate your unique Friend ID and store your hardware profile server-side for future group compatibility matching.",
                                fontSize = 11.sp,
                                color = TextMutedSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    if (!isAuthenticating) {
                                        isAuthenticating = true
                                        coroutineScope.launch {
                                            val result = GoogleAuthHelper.signInWithGoogle(context)
                                            isAuthenticating = false
                                            result.onSuccess { userData ->
                                                onGoogleSignIn(
                                                    userData.googleId,
                                                    userData.email,
                                                    userData.displayName,
                                                    userData.avatarUrl
                                                )
                                                Toast.makeText(context, "Signed in as ${userData.displayName}", Toast.LENGTH_SHORT).show()
                                            }.onFailure { error ->
                                                val msg = error.localizedMessage ?: "Authentication failed"
                                                if (msg.contains("canceled", ignoreCase = true) || msg.contains("cancelled", ignoreCase = true) || msg.contains("closed", ignoreCase = true)) {
                                                    // User cancelled or closed browser
                                                } else {
                                                    Toast.makeText(context, "Google Sign-In: $msg", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("google_sign_in_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !isAuthenticating
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isAuthenticating) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color(0xFF4285F4),
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Connecting to Google...",
                                            color = Color(0xFF1F1F1F),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    } else {
                                        Text(
                                            text = "G ",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF4285F4)
                                        )
                                        Text(
                                            text = "Sign in with Google",
                                            color = Color(0xFF1F1F1F),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Hardware Configuration Card (Server & Account Linked)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, SlateCardBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SlateCardBackground)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Memory, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "HARDWARE CONFIGURATION",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonEmerald
                            )
                        }

                        if (isGoogleSignedIn && user != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Link, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Linked to ${user.username}",
                                    fontSize = 10.sp,
                                    color = CyberCyan
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // GPU Dropdown
                    SearchableHardwareDropdown(
                        value = selectedGpu,
                        onValueChange = { selectedGpu = it },
                        label = "Graphics Card (GPU)",
                        options = HardwareCatalog.gpuList,
                        testTag = "profile_gpu_input"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // CPU Dropdown
                    SearchableHardwareDropdown(
                        value = selectedCpu,
                        onValueChange = { selectedCpu = it },
                        label = "Processor (CPU)",
                        options = HardwareCatalog.cpuList,
                        testTag = "profile_cpu_input"
                    )

                    // Integrated Graphics Info Banner
                    if (HardwareCatalog.hasIntegratedGraphics(selectedCpu)) {
                        val isIGpuOnly = HardwareCatalog.isIntegratedGpu(selectedGpu)
                        val iGpuName = HardwareCatalog.getIntegratedGpuName(selectedCpu)
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isIGpuOnly) Color(0x33FF9800) else Color(0x2200E5FF))
                                .border(1.dp, if (isIGpuOnly) Color(0xFFFF9800) else CyberCyan, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = if (isIGpuOnly) "⚠️ INTEGRATED GRAPHICS ACTIVE" else "💡 INTEGRATED GRAPHICS DETECTED",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isIGpuOnly) Color(0xFFFFB74D) else CyberCyan
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isIGpuOnly)
                                        "System will rely solely on $iGpuName. FPS estimations will reflect integrated graphics constraints."
                                    else
                                        "Processor includes $iGpuName. Discrete $selectedGpu will be used for compatibility estimates.",
                                    fontSize = 11.sp,
                                    color = TextWhitePrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // RAM Chips
                    Text(
                        text = "RAM (Memory)",
                        fontSize = 11.sp,
                        color = TextMutedSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(8, 12, 16, 32, 64).forEach { ram ->
                            val isSel = selectedRam == ram
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) NeonEmerald else SlateCardHeader)
                                    .clickable { selectedRam = ram }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${ram}GB",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.Black else TextWhitePrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Save Specs Button
                    Button(
                        onClick = {
                            val activeUserId = user?.id ?: "user_guest_001"
                            val updated = DeviceProfile(
                                id = 1,
                                userId = activeUserId,
                                gpu = selectedGpu,
                                cpu = selectedCpu,
                                ramGb = selectedRam,
                                storageType = selectedStorage,
                                os = selectedOs,
                                presetName = "Custom Rig",
                                isSetupComplete = true
                            )
                            onSaveProfile(updated)
                            Toast.makeText(
                                context,
                                "Hardware profile updated & linked to account!",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_save_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Hardware Changes", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Saved Scan History List
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ERROR SCAN HISTORY (${scanHistory.size})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMutedSecondary,
                    letterSpacing = 1.sp
                )

                if (scanHistory.isNotEmpty()) {
                    Text(
                        text = "Clear All",
                        fontSize = 11.sp,
                        color = Color.Red,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onClearAllData() }
                    )
                }
            }
        }

        if (scanHistory.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SlateCardBackground)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No saved error scans yet. Your camera scan history will appear here.",
                        fontSize = 12.sp,
                        color = TextMutedSecondary
                    )
                }
            }
        } else {
            items(scanHistory) { scan ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SlateCardBackground)
                        .border(1.dp, SlateCardBorder, RoundedCornerShape(12.dp))
                        .clickable { onSelectScanItem(scan) }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = scan.errorSignature,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TextWhitePrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = formatDate(scan.timestamp),
                            fontSize = 10.sp,
                            color = TextMutedSecondary
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onDeleteScanItem(scan.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = TextMutedSecondary, modifier = Modifier.size(18.dp))
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextMutedSecondary)
                    }
                }
            }
        }

        // Privacy Statement Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = SlateCardHeader)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.PrivacyTip, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Privacy Commitment: Google account details and hardware profiles are used solely for identity and performance benchmarking. Camera access is used solely for optical error scanning.",
                        fontSize = 11.sp,
                        color = TextMutedSecondary,
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private fun formatDate(timestamp: Long): String {
    return try {
        val sdf = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault())
        sdf.format(Date(timestamp))
    } catch (e: Exception) {
        "Recently"
    }
}

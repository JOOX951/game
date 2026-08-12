package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.data.model.hasCompleteSpecs
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompatibilityCheck
import com.example.data.model.DeviceProfile
import com.example.data.model.Game
import com.example.data.model.ScanHistoryItem
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import com.example.data.model.User

@Composable
fun HomeScreen(
    user: User? = null,
    profile: DeviceProfile?,
    trendingGames: List<Game>,
    recentScans: List<ScanHistoryItem>,
    recentChecks: List<CompatibilityCheck>,
    onNavigateToScan: () -> Unit,
    onNavigateToCompatibility: () -> Unit,
    onSelectGameForCheck: (Game) -> Unit,
    onQuickErrorTagClick: (String) -> Unit,
    onScanHistoryItemClick: (ScanHistoryItem) -> Unit,
    onNavigateToProfile: () -> Unit = {}
) {
    val isGoogleSignedIn = user != null && user.isLoggedIn && user.googleId.isNotBlank() && !user.googleId.startsWith("google_guest")
    var showMissingSpecsDialog by remember { mutableStateOf(false) }

    if (showMissingSpecsDialog) {
        AlertDialog(
            onDismissRequest = { showMissingSpecsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Memory,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Device Specs Required",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhitePrimary
                    )
                }
            },
            text = {
                Text(
                    text = "To estimate FPS and check game compatibility, you must first select or enter your device specs (CPU, GPU, and RAM) in your Rig profile.",
                    fontSize = 14.sp,
                    color = TextMutedSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMissingSpecsDialog = false
                        onNavigateToProfile()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Select / Add Rig Specs", color = SlateDarkBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showMissingSpecsDialog = false }) {
                    Text("Cancel", color = TextMutedSecondary)
                }
            },
            containerColor = SlateCardBackground,
            shape = RoundedCornerShape(16.dp)
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ImmersiveBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
    ) {
        // Google Sign-In Banner if Not Authenticated
        if (!isGoogleSignedIn) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .clickable { onNavigateToProfile() }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("home_google_sign_in_banner")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("G ", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF4285F4))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Sign in with Google",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1F1F1F)
                                )
                                Text(
                                    text = "Get your Friend ID & back up hardware specs",
                                    fontSize = 10.sp,
                                    color = Color(0xFF5F6368)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF4285F4))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Sign In",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
        // Immersive Active Rig Glass-Card Quick View
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(RigCardGradient)
                    .border(1.dp, ImmersiveCardBorder, RoundedCornerShape(28.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ImmersiveIndigoPrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Memory,
                                contentDescription = null,
                                tint = ImmersiveIndigoPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Active Rig: ${profile?.presetName ?: "PixelNest-Dev"}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhitePrimary
                            )
                            Text(
                                text = "Desktop • ${profile?.os ?: "Windows 11"}",
                                fontSize = 11.sp,
                                color = TextMutedSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // GPU / CPU / RAM 3-Column Spec Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val gpuShort = profile?.gpu?.replace("NVIDIA GeForce ", "")?.replace("AMD Radeon ", "") ?: "RTX 3070"
                        val cpuShort = profile?.cpu?.replace("Intel Core ", "")?.replace("AMD Ryzen ", "") ?: "Ryzen 5"
                        val ramShort = "${profile?.ramGb ?: 16}GB"

                        SpecChip(label = "GPU", value = gpuShort, modifier = Modifier.weight(1f))
                        SpecChip(label = "CPU", value = cpuShort, modifier = Modifier.weight(1f))
                        SpecChip(label = "RAM", value = ramShort, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Primary Hero Action Buttons (Scan Error & Can You Run It)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Button 1: Scan Error Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1.1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(HeroScanGradient)
                        .border(1.5.dp, HeroScanCardBorder, RoundedCornerShape(20.dp))
                        .clickable { onNavigateToScan() }
                        .padding(16.dp)
                        .testTag("home_card_scan_error"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (AppTheme.colors.isDark) ImmersiveIndigoPrimary.copy(alpha = 0.15f) else Color.White)
                                .border(1.dp, ImmersiveIndigoPrimary.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CameraAlt,
                                contentDescription = "Scan Error",
                                tint = ImmersiveIndigoPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Scan Error",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhitePrimary
                        )

                        Text(
                            text = "OCR Fix",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextMutedSecondary
                        )
                    }
                }

                // Button 2: Can You Run It? Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1.1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(HeroCompatGradient)
                        .border(1.5.dp, HeroCompatCardBorder, RoundedCornerShape(20.dp))
                        .clickable { onNavigateToCompatibility() }
                        .padding(16.dp)
                        .testTag("home_card_compatibility"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (AppTheme.colors.isDark) ImmersiveCyanGlow.copy(alpha = 0.15f) else Color.White)
                                .border(1.dp, ImmersiveCyanGlow.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SportsEsports,
                                contentDescription = "Can You Run It?",
                                tint = ImmersiveCyanGlow,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Can You Run It?",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhitePrimary
                        )

                        Text(
                            text = "Check Specs",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextMutedSecondary
                        )
                    }
                }
            }
        }

// Popular Games Spec Checker
        item {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "POPULAR GAMES TO CHECK",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMutedSecondary,
                        letterSpacing = 1.2.sp
                    )

                    Text(
                        text = "View All",
                        fontSize = 12.sp,
                        color = ImmersiveIndigoLight,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigateToCompatibility() }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(trendingGames.take(10)) { game ->
                        SquareGameCard(
                            game = game,
                            onClick = {
                                if (!profile.hasCompleteSpecs()) {
                                    showMissingSpecsDialog = true
                                } else {
                                    onSelectGameForCheck(game)
                                }
                            }
                        )
                    }
                }
            }
        }

        // Recent Intel / Activity Feed
        item {
            Column {
                Text(
                    text = "RECENT INTEL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMutedSecondary,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (recentChecks.isNotEmpty()) {
                        recentChecks.take(2).forEach { check ->
                            RecentIntelItem(
                                title = check.gameTitle,
                                subtitle = "Estimated: ${check.estimatedFpsText} • Tier ${check.resultTier}",
                                timeAgo = "Recently",
                                isSuccess = check.resultTier != "RED",
                                onClick = { onNavigateToCompatibility() }
                            )
                        }
                    }

                    if (recentScans.isNotEmpty()) {
                        recentScans.take(3).forEach { scan ->
                            RecentIntelItem(
                                title = scan.errorSignature,
                                subtitle = "Fix Available: Scan Resolution",
                                timeAgo = formatDate(scan.timestamp),
                                isSuccess = false,
                                onClick = { onScanHistoryItemClick(scan) }
                            )
                        }
                    } else if (recentChecks.isEmpty()) {
                        RecentIntelItem(
                            title = "Cyberpunk 2077",
                            subtitle = "Estimated: 65-80 FPS • Ultra",
                            timeAgo = "2h ago",
                            isSuccess = true,
                            onClick = { onNavigateToCompatibility() }
                        )
                        RecentIntelItem(
                            title = "DX11_CreateDevice Error",
                            subtitle = "Fix Found: Update Drivers",
                            timeAgo = "Yesterday",
                            isSuccess = false,
                            onClick = { onNavigateToScan() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SpecChipBgColor)
            .border(1.dp, SpecChipBorderColor, RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                color = TextMutedSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ImmersiveIndigoPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentIntelItem(
    title: String,
    subtitle: String,
    timeAgo: String,
    isSuccess: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ImmersiveCardBg)
            .border(1.dp, ImmersiveCardBorder, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ImmersiveSurfaceVariant)
                    .border(1.dp, ImmersiveCardBorder, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSuccess) ImmersiveGreenSuccess.copy(alpha = 0.2f)
                            else ImmersiveRedError.copy(alpha = 0.2f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSuccess) Icons.Filled.Check else Icons.Filled.PriorityHigh,
                        contentDescription = null,
                        tint = if (isSuccess) ImmersiveGreenText else ImmersiveRedError,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextWhitePrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = if (isSuccess) ImmersiveGreenText else Color(0xFFFBBF24),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = timeAgo,
            fontSize = 11.sp,
            color = TextMutedSecondary
        )
    }
}

private fun formatDate(timestamp: Long): String {
    return try {
        val sdf = SimpleDateFormat("MMM dd • HH:mm", Locale.getDefault())
        sdf.format(Date(timestamp))
    } catch (e: Exception) {
        "Recently"
    }
}


package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.SteamSyncState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ImmersiveBackground
import com.example.ui.theme.ImmersiveCardBg
import com.example.ui.theme.ImmersiveCardBorder
import com.example.ui.theme.ImmersiveIndigoLight
import com.example.ui.theme.ImmersiveIndigoPrimary
import com.example.ui.theme.ImmersiveSurface
import com.example.ui.theme.ImmersiveSurfaceVariant
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMutedSecondary
import com.example.ui.theme.TextWhitePrimary

@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    autoDetectHardware: Boolean,
    onToggleAutoDetectHardware: (Boolean) -> Unit,
    autoOcrEnhancement: Boolean,
    onToggleAutoOcrEnhancement: (Boolean) -> Unit,
    highFpsEstimationMode: Boolean,
    onToggleHighFpsEstimationMode: (Boolean) -> Unit,
    pushNotifications: Boolean,
    onTogglePushNotifications: (Boolean) -> Unit,
    steamSyncState: SteamSyncState,
    onSyncSteamStorefront: () -> Unit,
    onClearAllData: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ImmersiveBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title Header
        item {
            Column {
                Text(
                    text = "SETTINGS & PREFERENCES",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = TextWhitePrimary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Manage theme mode, app performance, catalog sync, and options",
                    fontSize = 12.sp,
                    color = TextMutedSecondary
                )
            }
        }

        // Appearance / Light Mode Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ImmersiveCardBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ImmersiveCardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            contentDescription = null,
                            tint = ImmersiveIndigoPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "APPEARANCE & THEME",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveIndigoPrimary,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingToggleRow(
                        title = "Light Mode",
                        subtitle = if (!isDarkTheme) "Active — Clean bright UI layout" else "Switch to clean light gaming aesthetic",
                        checked = !isDarkTheme,
                        onCheckedChange = { isLight ->
                            onToggleDarkTheme(!isLight)
                            Toast.makeText(
                                context,
                                if (isLight) "Light Mode enabled" else "Dark Mode enabled",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            }
        }

        // Performance & Estimation Settings
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ImmersiveCardBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ImmersiveCardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = ImmersiveIndigoLight, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "APP PREFERENCES",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ImmersiveIndigoLight,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingToggleRow(
                        title = "Auto-Detect Hardware Capabilities",
                        subtitle = "Include CPU integrated graphics in compatibility analysis",
                        checked = autoDetectHardware,
                        onCheckedChange = onToggleAutoDetectHardware
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SettingToggleRow(
                        title = "OCR Camera Auto-Enhancement",
                        subtitle = "Pre-process screen captures for faster error code extraction",
                        checked = autoOcrEnhancement,
                        onCheckedChange = onToggleAutoOcrEnhancement
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SettingToggleRow(
                        title = "High-Accuracy Estimation Engine",
                        subtitle = "Use multi-factor architectural bottleneck matrix",
                        checked = highFpsEstimationMode,
                        onCheckedChange = onToggleHighFpsEstimationMode
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SettingToggleRow(
                        title = "Game Update Notifications",
                        subtitle = "Get notified when Steam catalog requirements update",
                        checked = pushNotifications,
                        onCheckedChange = onTogglePushNotifications
                    )
                }
            }
        }

        // Steam Catalog Sync
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ImmersiveCardBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ImmersiveCardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "STEAM STOREFRONT CATALOG",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Sync game system requirements, live prices, and benchmark profiles directly from Steam Storefront.",
                        fontSize = 12.sp,
                        color = TextMutedSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ImmersiveSurface)
                            .clickable {
                                onSyncSteamStorefront()
                                Toast.makeText(context, "Steam catalog sync initiated", Toast.LENGTH_SHORT).show()
                            }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Force Refresh Steam Data",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhitePrimary
                            )
                            Text(
                                text = if (steamSyncState is SteamSyncState.Syncing) "Syncing..." else "Last sync: Live catalog active",
                                fontSize = 11.sp,
                                color = TextMutedSecondary
                            )
                        }

                        Icon(Icons.Filled.Refresh, contentDescription = "Sync", tint = CyberCyan)
                    }
                }
            }
        }

        // Data & Privacy Management
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ImmersiveCardBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ImmersiveCardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PRIVACY & STORAGE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonEmerald,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ImmersiveSurface)
                            .clickable {
                                onClearAllData()
                                Toast.makeText(context, "All local scan history cleared", Toast.LENGTH_SHORT).show()
                            }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Clear Saved Scan History",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF87171)
                            )
                            Text(
                                text = "Deletes all stored error scan logs and solutions",
                                fontSize = 11.sp,
                                color = TextMutedSecondary
                            )
                        }

                        Icon(Icons.Filled.DeleteForever, contentDescription = "Clear", tint = Color(0xFFF87171))
                    }
                }
            }
        }

        // About & Version Info
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ImmersiveCardBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = ImmersiveCardBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "GameSense Pro",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhitePrimary
                        )
                        Text(
                            text = "Version 2.4.0 • Build 2026.08",
                            fontSize = 11.sp,
                            color = TextMutedSecondary
                        )
                    }

                    Icon(Icons.Filled.Info, contentDescription = null, tint = TextMutedSecondary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ImmersiveSurface)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhitePrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextMutedSecondary
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ImmersiveIndigoPrimary,
                uncheckedThumbColor = TextMutedSecondary,
                uncheckedTrackColor = ImmersiveSurfaceVariant
            )
        )
    }
}

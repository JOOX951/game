package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.components.GamingBottomBar
import com.example.ui.components.GamingHeader
import com.example.ui.screens.CompatibilityScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ScanDetailModal
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.GameSenseTheme
import com.example.ui.theme.SlateDarkBackground
import com.example.ui.viewmodel.GameSenseViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: GameSenseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()
            GameSenseTheme(darkTheme = isDarkTheme) {
                GameSenseApp(viewModel = viewModel, isDarkTheme = isDarkTheme)
            }
        }
    }
}

@Composable
fun GameSenseApp(viewModel: GameSenseViewModel, isDarkTheme: Boolean) {
    val activeUser by viewModel.activeUser.collectAsState()
    val usernameUpdateState by viewModel.usernameUpdateState.collectAsState()
    val deviceProfile by viewModel.deviceProfile.collectAsState()
    val allGames by viewModel.allGames.collectAsState()
    val scanHistory by viewModel.scanHistory.collectAsState()
    val compatibilityHistory by viewModel.compatibilityHistory.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val scanState by viewModel.scanState.collectAsState()
    val selectedGameForCheck by viewModel.selectedGameForCheck.collectAsState()
    val lastCompatibilityCheck by viewModel.lastCompatibilityCheck.collectAsState()
    val selectedScanDetail by viewModel.selectedScanDetail.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val steamSyncState by viewModel.steamSyncState.collectAsState()
    val autoDetectHardware by viewModel.autoDetectHardware.collectAsState()
    val autoOcrEnhancement by viewModel.autoOcrEnhancement.collectAsState()
    val highFpsEstimationMode by viewModel.highFpsEstimationMode.collectAsState()
    val pushNotifications by viewModel.pushNotifications.collectAsState()

    // First time setup check
    val isSetupComplete = deviceProfile?.isSetupComplete == true

    if (!isSetupComplete) {
        OnboardingScreen(
            currentProfile = deviceProfile,
            onComplete = { profile ->
                viewModel.saveProfile(profile)
            }
        )
    } else {
        Scaffold(
            topBar = {
                GamingHeader(
                    profile = deviceProfile,
                    onEditProfileClick = { viewModel.navigateToTab(3) }
                )
            },
            bottomBar = {
                GamingBottomBar(
                    selectedTab = selectedTab,
                    onTabSelected = { tabIndex ->
                        viewModel.navigateToTab(tabIndex)
                    }
                )
            },
            containerColor = SlateDarkBackground
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(SlateDarkBackground)
            ) {
                Crossfade(targetState = selectedTab, label = "TabSwitch") { tab ->
                    when (tab) {
                        0 -> HomeScreen(
                            user = activeUser,
                            profile = deviceProfile,
                            trendingGames = allGames,
                            recentScans = scanHistory,
                            recentChecks = compatibilityHistory,
                            onNavigateToScan = { viewModel.navigateToTab(1) },
                            onNavigateToCompatibility = { viewModel.navigateToTab(2) },
                            onSelectGameForCheck = { game ->
                                viewModel.selectGameForCheck(game)
                                viewModel.navigateToTab(2)
                            },
                            onQuickErrorTagClick = { tag ->
                                viewModel.processOcrText(tag)
                                viewModel.navigateToTab(1)
                            },
                            onScanHistoryItemClick = { item ->
                                viewModel.showScanDetail(item)
                            },
                            onNavigateToProfile = { viewModel.navigateToTab(3) }
                        )

                        1 -> ScannerScreen(
                            scanState = scanState,
                            autoOcrEnhancement = autoOcrEnhancement,
                            onOcrCaptured = { rawText ->
                                viewModel.processOcrText(rawText)
                            },
                            onRateHelpful = { scanId, helpful ->
                                viewModel.rateScan(scanId, helpful)
                            },
                            onResetScan = {
                                viewModel.resetScanState()
                            }
                        )

                        2 -> CompatibilityScreen(
                            profile = deviceProfile,
                            allGames = allGames,
                            selectedGame = selectedGameForCheck,
                            checkResult = lastCompatibilityCheck,
                            searchQuery = searchQuery,
                            steamSyncState = steamSyncState,
                            onSyncSteamStorefront = { viewModel.syncSteamStorefront() },
                            onSearchQueryChange = { query ->
                                viewModel.updateSearchQuery(query)
                            },
                            onGameSelected = { game ->
                                viewModel.selectGameForCheck(game)
                            },
                            onClearSelectedGame = {
                                viewModel.clearSelectedGame()
                            },
                            onNavigateToProfile = {
                                viewModel.navigateToTab(3)
                            }
                        )

                        3 -> ProfileScreen(
                            user = activeUser,
                            profile = deviceProfile,
                            scanHistory = scanHistory,
                            usernameUpdateState = usernameUpdateState,
                            onSaveProfile = { updated ->
                                viewModel.saveProfile(updated)
                            },
                            onApplyPreset = { preset ->
                                viewModel.applyPreset(preset)
                            },
                            onSelectScanItem = { item ->
                                viewModel.showScanDetail(item)
                            },
                            onDeleteScanItem = { id ->
                                viewModel.deleteScan(id)
                            },
                            onClearAllData = {
                                viewModel.clearAllData()
                            },
                            onGoogleSignIn = { googleId, email, name, avatar ->
                                viewModel.processGoogleSignIn(googleId, email, name, avatar)
                            },
                            onUpdateUsername = { newUsername ->
                                viewModel.updateUsername(newUsername)
                            },
                            onClearUsernameState = {
                                viewModel.clearUsernameState()
                            },
                            onLogout = {
                                viewModel.logout()
                            }
                        )

                        4 -> SettingsScreen(
                            isDarkTheme = isDarkTheme,
                            onToggleDarkTheme = { viewModel.toggleDarkTheme(it) },
                            autoDetectHardware = autoDetectHardware,
                            onToggleAutoDetectHardware = { viewModel.toggleAutoDetectHardware(it) },
                            autoOcrEnhancement = autoOcrEnhancement,
                            onToggleAutoOcrEnhancement = { viewModel.toggleAutoOcrEnhancement(it) },
                            highFpsEstimationMode = highFpsEstimationMode,
                            onToggleHighFpsEstimationMode = { viewModel.toggleHighFpsEstimationMode(it) },
                            pushNotifications = pushNotifications,
                            onTogglePushNotifications = { viewModel.togglePushNotifications(it) },
                            steamSyncState = steamSyncState,
                            onSyncSteamStorefront = { viewModel.syncSteamStorefront() },
                            onClearAllData = { viewModel.clearAllData() }
                        )
                    }
                }
            }
        }

        // Saved Scan Detail Modal Dialog
        selectedScanDetail?.let { scanItem ->
            ScanDetailModal(
                scanItem = scanItem,
                onDismiss = { viewModel.dismissScanDetail() },
                onDelete = { id -> viewModel.deleteScan(id) },
                onRateHelpful = { helpful -> viewModel.rateScan(scanItem.id, helpful) }
            )
        }
    }
}

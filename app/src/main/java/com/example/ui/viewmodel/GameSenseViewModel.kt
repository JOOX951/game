package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.GameSenseDatabase
import com.example.data.model.CompatibilityCheck
import com.example.data.model.DeviceProfile
import com.example.data.model.Game
import com.example.data.model.HardwarePreset
import com.example.data.model.ScanHistoryItem
import com.example.data.model.User
import com.example.data.repository.GameSenseRepository
import com.example.data.repository.SteamSyncState
import com.example.data.repository.UsernameUpdateResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class ScanState {
    object Idle : ScanState()
    data class Processing(val message: String) : ScanState()
    data class Success(val result: ScanHistoryItem) : ScanState()
    data class Error(val message: String) : ScanState()
}

class GameSenseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GameSenseRepository

    val activeUser: StateFlow<User?>
    val deviceProfile: StateFlow<DeviceProfile?>
    val allGames: StateFlow<List<Game>>
    val scanHistory: StateFlow<List<ScanHistoryItem>>
    val compatibilityHistory: StateFlow<List<CompatibilityCheck>>
    val steamSyncState: StateFlow<SteamSyncState>

    private val _usernameUpdateState = MutableStateFlow<UsernameUpdateResult?>(null)
    val usernameUpdateState: StateFlow<UsernameUpdateResult?> = _usernameUpdateState.asStateFlow()

    private val _selectedTab = MutableStateFlow(0) // 0: Home, 1: Scan, 2: Compatibility, 3: Profile, 4: Settings
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val prefs = application.getSharedPreferences("gamesense_prefs", Context.MODE_PRIVATE)
    private val _isDarkTheme = MutableStateFlow(prefs.getBoolean("is_dark_theme", true))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun toggleDarkTheme(isDark: Boolean) {
        _isDarkTheme.value = isDark
        prefs.edit().putBoolean("is_dark_theme", isDark).apply()
    }

    private val _autoDetectHardware = MutableStateFlow(prefs.getBoolean("auto_detect_hardware", true))
    val autoDetectHardware: StateFlow<Boolean> = _autoDetectHardware.asStateFlow()

    fun toggleAutoDetectHardware(enabled: Boolean) {
        _autoDetectHardware.value = enabled
        prefs.edit().putBoolean("auto_detect_hardware", enabled).apply()
    }

    private val _autoOcrEnhancement = MutableStateFlow(prefs.getBoolean("auto_ocr_enhancement", true))
    val autoOcrEnhancement: StateFlow<Boolean> = _autoOcrEnhancement.asStateFlow()

    fun toggleAutoOcrEnhancement(enabled: Boolean) {
        _autoOcrEnhancement.value = enabled
        prefs.edit().putBoolean("auto_ocr_enhancement", enabled).apply()
    }

    private val _highFpsEstimationMode = MutableStateFlow(prefs.getBoolean("high_fps_estimation", true))
    val highFpsEstimationMode: StateFlow<Boolean> = _highFpsEstimationMode.asStateFlow()

    fun toggleHighFpsEstimationMode(enabled: Boolean) {
        _highFpsEstimationMode.value = enabled
        prefs.edit().putBoolean("high_fps_estimation", enabled).apply()
    }

    private val _pushNotifications = MutableStateFlow(prefs.getBoolean("push_notifications", false))
    val pushNotifications: StateFlow<Boolean> = _pushNotifications.asStateFlow()

    fun togglePushNotifications(enabled: Boolean) {
        _pushNotifications.value = enabled
        prefs.edit().putBoolean("push_notifications", enabled).apply()
    }

    private val _scanState = MutableStateFlow<ScanState>(ScanState.Idle)
    val scanState: StateFlow<ScanState> = _scanState.asStateFlow()

    private val _selectedGameForCheck = MutableStateFlow<Game?>(null)
    val selectedGameForCheck: StateFlow<Game?> = _selectedGameForCheck.asStateFlow()

    private val _lastCompatibilityCheck = MutableStateFlow<CompatibilityCheck?>(null)
    val lastCompatibilityCheck: StateFlow<CompatibilityCheck?> = _lastCompatibilityCheck.asStateFlow()

    private val _selectedScanDetail = MutableStateFlow<ScanHistoryItem?>(null)
    val selectedScanDetail: StateFlow<ScanHistoryItem?> = _selectedScanDetail.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        val database = GameSenseDatabase.getDatabase(application)
        repository = GameSenseRepository(database)

        activeUser = repository.activeUserFlow.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

        deviceProfile = repository.deviceProfileFlow.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

        allGames = repository.allGamesFlow.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        scanHistory = repository.scanHistoryFlow.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        compatibilityHistory = repository.compatibilityHistoryFlow.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        steamSyncState = repository.steamStorefrontRepo.syncState

        viewModelScope.launch {
            repository.ensureDatabaseInitialized()
            // Perform initial background sync of Steam Storefront catalog
            repository.syncSteamData()
        }
    }

    fun syncSteamStorefront() {
        viewModelScope.launch {
            repository.syncSteamData()
        }
    }

    fun navigateToTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun saveProfile(profile: DeviceProfile) {
        viewModelScope.launch {
            repository.saveDeviceProfile(profile)
        }
    }

    fun applyPreset(preset: HardwarePreset) {
        viewModelScope.launch {
            val updated = DeviceProfile(
                gpu = preset.gpu,
                cpu = preset.cpu,
                ramGb = preset.ramGb,
                storageType = preset.storageType,
                os = preset.os,
                presetName = preset.name,
                isSetupComplete = true
            )
            repository.saveDeviceProfile(updated)
        }
    }

    fun selectGameForCheck(game: Game) {
        _selectedGameForCheck.value = game
        viewModelScope.launch {
            val check = repository.checkCompatibility(
                game = game,
                autoDetectHardware = _autoDetectHardware.value,
                highFpsEstimationMode = _highFpsEstimationMode.value
            )
            _lastCompatibilityCheck.value = check
        }
    }

    fun clearSelectedGame() {
        _selectedGameForCheck.value = null
        _lastCompatibilityCheck.value = null
    }

    fun processOcrText(rawText: String) {
        if (rawText.isBlank()) {
            _scanState.value = ScanState.Error("No readable text found. Please align the error message in camera frame.")
            return
        }

        viewModelScope.launch {
            _scanState.value = ScanState.Processing("Extracting error code & matching solutions...")
            try {
                val result = repository.processOcrScan(rawText)
                _scanState.value = ScanState.Success(result)
            } catch (e: Exception) {
                _scanState.value = ScanState.Error("Error processing scan: ${e.localizedMessage}")
            }
        }
    }

    fun resetScanState() {
        _scanState.value = ScanState.Idle
    }

    fun showScanDetail(item: ScanHistoryItem) {
        _selectedScanDetail.value = item
    }

    fun dismissScanDetail() {
        _selectedScanDetail.value = null
    }

    fun rateScan(scanId: Long, helpful: Boolean) {
        viewModelScope.launch {
            repository.rateScanHelpful(scanId, helpful)
            val activeDetail = _selectedScanDetail.value
            if (activeDetail?.id == scanId) {
                _selectedScanDetail.value = activeDetail.copy(helpfulRating = helpful)
            }
            val currentScan = _scanState.value
            if (currentScan is ScanState.Success && currentScan.result.id == scanId) {
                _scanState.value = ScanState.Success(currentScan.result.copy(helpfulRating = helpful))
            }
        }
    }

    fun deleteScan(scanId: Long) {
        viewModelScope.launch {
            repository.deleteScan(scanId)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun processGoogleSignIn(
        googleId: String,
        email: String,
        displayName: String,
        avatarUrl: String
    ) {
        viewModelScope.launch {
            repository.processGoogleSignIn(googleId, email, displayName, avatarUrl)
        }
    }

    fun updateUsername(newUsername: String) {
        viewModelScope.launch {
            val user = activeUser.value ?: return@launch
            val result = repository.updateUsername(user.id, newUsername)
            _usernameUpdateState.value = result
        }
    }

    fun clearUsernameState() {
        _usernameUpdateState.value = null
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }
}

package com.example.ui

import android.app.Application
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bluetooth.BluetoothHidController
import com.example.data.RemotePreferencesRepository
import com.example.model.ActiveSheet
import com.example.model.BluetoothConnectionState
import com.example.model.BluetoothDeviceUi
import com.example.model.BluetoothDiscoverabilityUi
import com.example.model.RemoteAction
import com.example.model.RemotePreferences
import com.example.voice.VoiceSearchManager
import com.example.voice.VoiceSearchUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RemoteScreenUiState(
    val connectionState: BluetoothConnectionState = BluetoothConnectionState.InitializingHid,
    val pairedDevices: List<BluetoothDeviceUi> = emptyList(),
    val discoveredDevices: List<BluetoothDeviceUi> = emptyList(),
    val isScanning: Boolean = false,
    val discoverability: BluetoothDiscoverabilityUi = BluetoothDiscoverabilityUi(),
    val preferences: RemotePreferences = RemotePreferences(),
    val voiceState: VoiceSearchUiState = VoiceSearchUiState(),
    val activeSheet: ActiveSheet = ActiveSheet.NONE,
    val lastPressedAction: RemoteAction? = null,
    val feedbackBanner: String? = null,
)

class RemoteViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = RemotePreferencesRepository(application)
    private val btController = BluetoothHidController(application)
    private val voiceManager = VoiceSearchManager(application)

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = application.getSystemService(VibratorManager::class.java)
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        application.getSystemService(Vibrator::class.java)
    }

    private val _activeSheet = MutableStateFlow(ActiveSheet.NONE)
    private val _lastPressedAction = MutableStateFlow<RemoteAction?>(null)
    private val _feedbackBanner = MutableStateFlow<String?>(null)

    private var feedbackJob: Job? = null
    private var pulseJob: Job? = null

    val uiState: StateFlow<RemoteScreenUiState> = combine(
        btController.connectionState,
        btController.pairedDevices,
        btController.discoveredDevices,
        btController.isScanning,
        prefsRepo.preferences,
    ) { conn, paired, discovered, scanning, prefs ->
        RemoteScreenUiState(
            connectionState = conn,
            pairedDevices = paired,
            discoveredDevices = discovered,
            isScanning = scanning,
            preferences = prefs,
        )
    }.combine(
        combine(
            btController.discoverability,
            voiceManager.state,
            _activeSheet,
            _lastPressedAction,
            _feedbackBanner,
        ) { disc, voice, sheet, pressed, banner ->
            ExtraState(disc, voice, sheet, pressed, banner)
        }
    ) { base, extra ->
        base.copy(
            discoverability = extra.disc,
            voiceState = extra.voice,
            activeSheet = extra.sheet,
            lastPressedAction = extra.pressed,
            feedbackBanner = extra.banner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RemoteScreenUiState(),
    )

    private data class ExtraState(
        val disc: BluetoothDiscoverabilityUi,
        val voice: VoiceSearchUiState,
        val sheet: ActiveSheet,
        val pressed: RemoteAction?,
        val banner: String?,
    )

    init {
        viewModelScope.launch {
            val prefs = prefsRepo.preferences.first()
            val autoAddr = if (prefs.autoReconnect) prefs.lastDeviceAddress else null
            btController.initialize(autoConnectAddress = autoAddr)
        }
        viewModelScope.launch {
            btController.connectionState.collect { state ->
                if (state is BluetoothConnectionState.Connected) {
                    prefsRepo.saveLastConnectedDevice(state.address, state.deviceName)
                }
            }
        }
    }

    fun requiredBluetoothPermissions(): Array<String> = btController.requiredBluetoothPermissions()

    fun onBluetoothPermissionsResult() {
        btController.refreshAndRegisterHid()
    }

    fun onBluetoothEnabledResult() {
        btController.refreshAndRegisterHid()
    }

    fun onDiscoverableResult(resultCode: Int) {
        if (resultCode > 0) {
            btController.onDiscoverableGranted(resultCode)
            showBanner("Visible to Firestick for ${resultCode}s")
        } else {
            btController.refreshDiscoverabilityStatus()
        }
    }

    fun onMicPermissionResult() {
        voiceManager.refreshPermissionAndAvailability()
        if (voiceManager.checkMicPermission()) {
            voiceManager.startListening()
        }
    }

    fun openSheet(sheet: ActiveSheet) {
        _activeSheet.value = sheet
        if (sheet == ActiveSheet.BLUETOOTH) {
            btController.refreshPairedDevices()
            btController.refreshDiscoverabilityStatus()
        } else if (sheet == ActiveSheet.VOICE_SEARCH) {
            voiceManager.refreshPermissionAndAvailability()
            if (voiceManager.checkMicPermission() && voiceManager.state.value.isAvailable) {
                voiceManager.startListening()
            }
        }
    }

    fun closeSheet() {
        if (_activeSheet.value == ActiveSheet.VOICE_SEARCH) {
            voiceManager.stopListening()
        }
        if (_activeSheet.value == ActiveSheet.BLUETOOTH) {
            btController.stopDiscovery()
        }
        _activeSheet.value = ActiveSheet.NONE
    }

    fun triggerAction(action: RemoteAction) {
        triggerHaptic(isPrimary = action == RemoteAction.SELECT || action == RemoteAction.VOICE_SEARCH)
        pulseActionVisual(action)

        if (action == RemoteAction.VOICE_SEARCH) {
            openSheet(ActiveSheet.VOICE_SEARCH)
            return
        }

        val sent = btController.sendRemoteAction(action)
        if (sent) {
            showBanner("Sent ${action.label}")
        } else {
            showBanner("${action.label} (connect Firestick to transmit)")
        }
    }

    fun triggerQuickAppShortcut(appName: String) {
        triggerHaptic(isPrimary = false)
        val sent = btController.sendSearchAndText(appName)
        if (sent) {
            showBanner("Opening $appName search on Firestick")
        } else {
            showBanner("$appName shortcut (connect Firestick to transmit)")
        }
    }

    fun triggerTvVoiceKey() {
        triggerHaptic(isPrimary = true)
        val sent = btController.sendRemoteAction(RemoteAction.VOICE_SEARCH)
        if (sent) {
            showBanner("Triggered TV Voice Assistant")
        } else {
            showBanner("Connect Firestick to trigger TV Voice key")
        }
    }

    fun sendVoiceQueryToTv(query: String) {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) return
        triggerHaptic(isPrimary = true)
        val sent = btController.sendSearchAndText(cleaned)
        if (sent) {
            showBanner("Searching \"$cleaned\" on Firestick")
            closeSheet()
            voiceManager.resetSession()
        } else {
            showBanner("Connect Firestick to send \"$cleaned\"")
        }
    }

    fun updateVoiceTranscript(text: String) {
        voiceManager.updateTranscript(text)
    }

    fun toggleVoiceListening() {
        if (voiceManager.state.value.isListening) {
            voiceManager.stopListening()
        } else {
            voiceManager.startListening()
        }
    }

    fun sendKeyboardText(text: String, pressEnter: Boolean) {
        if (text.isEmpty()) return
        triggerHaptic(isPrimary = false)
        val sent = btController.sendText(text, pressEnter)
        if (sent) {
            showBanner(if (pressEnter) "Sent text & Enter" else "Sent text")
        } else {
            showBanner("Connect Firestick to send text")
        }
    }

    fun sendKeyboardBackspace() {
        triggerHaptic(isPrimary = false)
        val sent = btController.sendBackspace()
        if (!sent) {
            showBanner("Connect Firestick to send Backspace")
        }
    }

    fun handleHardwareVolumeKey(isUp: Boolean): Boolean {
        val state = uiState.value
        if (!state.preferences.volumeButtonsControlTv) return false
        if (state.connectionState !is BluetoothConnectionState.Connected) return false
        triggerAction(if (isUp) RemoteAction.VOLUME_UP else RemoteAction.VOLUME_DOWN)
        return true
    }

    fun toggleScan() {
        if (btController.isScanning.value) {
            btController.stopDiscovery()
        } else {
            btController.startDiscovery()
        }
    }

    fun connectDevice(address: String) {
        btController.connectToAddress(address)
    }

    fun disconnectDevice() {
        btController.disconnect()
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHapticsEnabled(enabled) }
    }

    fun setVolumeButtonsControlTv(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setVolumeButtonsControlTv(enabled) }
    }

    fun setAutoReconnect(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoReconnect(enabled) }
    }

    fun setDpadSwipeEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDpadSwipeEnabled(enabled) }
    }

    fun setDarkThemeEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkThemeEnabled(enabled) }
    }

    private fun pulseActionVisual(action: RemoteAction) {
        pulseJob?.cancel()
        _lastPressedAction.value = action
        pulseJob = viewModelScope.launch {
            delay(180L)
            _lastPressedAction.value = null
        }
    }

    private fun showBanner(message: String) {
        feedbackJob?.cancel()
        _feedbackBanner.value = message
        feedbackJob = viewModelScope.launch {
            delay(1_800L)
            _feedbackBanner.value = null
        }
    }

    private fun triggerHaptic(isPrimary: Boolean) {
        if (!uiState.value.preferences.hapticsEnabled) return
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effectId = if (isPrimary) {
                    VibrationEffect.EFFECT_HEAVY_CLICK
                } else {
                    VibrationEffect.EFFECT_CLICK
                }
                vib.vibrate(VibrationEffect.createPredefined(effectId))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(
                    VibrationEffect.createOneShot(
                        if (isPrimary) 24L else 14L,
                        VibrationEffect.DEFAULT_AMPLITUDE,
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(if (isPrimary) 24L else 14L)
            }
        } catch (_: SecurityException) {
            // Ignored
        }
    }

    override fun onCleared() {
        super.onCleared()
        btController.release()
        voiceManager.release()
    }
}

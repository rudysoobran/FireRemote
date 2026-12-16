package com.example.model

enum class RemoteAction(val label: String) {
    POWER("Power"),
    VOICE_SEARCH("Voice Search"),
    TV_GUIDE("Live TV"),
    DPAD_UP("Up"),
    DPAD_DOWN("Down"),
    DPAD_LEFT("Left"),
    DPAD_RIGHT("Right"),
    SELECT("Select"),
    BACK("Back"),
    HOME("Home"),
    MENU("Menu"),
    REWIND("Rewind"),
    PLAY_PAUSE("Play / Pause"),
    FAST_FORWARD("Fast Forward"),
    VOLUME_UP("Volume +"),
    VOLUME_DOWN("Volume -"),
    MUTE("Mute"),
    CHANNEL_UP("Channel +"),
    CHANNEL_DOWN("Channel -"),
    SETTINGS("Settings"),
    RECENTS("Recent Apps"),
    SEARCH("Search"),
}

sealed interface BluetoothConnectionState {
    data object Unsupported : BluetoothConnectionState
    data object PermissionsRequired : BluetoothConnectionState
    data object BluetoothDisabled : BluetoothConnectionState
    data object InitializingHid : BluetoothConnectionState
    data object ReadyDisconnected : BluetoothConnectionState
    data class Connecting(val deviceName: String, val address: String) : BluetoothConnectionState
    data class Connected(val deviceName: String, val address: String) : BluetoothConnectionState
    data class Error(val message: String) : BluetoothConnectionState
}

data class BluetoothDeviceUi(
    val name: String,
    val address: String,
    val isBonded: Boolean,
    val isLikelyFireTv: Boolean,
    val isConnected: Boolean,
)

data class BluetoothDiscoverabilityUi(
    val isDiscoverable: Boolean = false,
    val secondsRemaining: Int = 0,
    val localDeviceName: String = "",
    val isHidRegistered: Boolean = false,
)

data class RemotePreferences(
    val lastDeviceAddress: String? = null,
    val lastDeviceName: String? = null,
    val hapticsEnabled: Boolean = true,
    val volumeButtonsControlTv: Boolean = true,
    val autoReconnect: Boolean = true,
    val dpadSwipeEnabled: Boolean = true,
    val darkThemeEnabled: Boolean = true,
)

enum class ActiveSheet {
    NONE,
    BLUETOOTH,
    VOICE_SEARCH,
    KEYBOARD,
    SETTINGS,
}

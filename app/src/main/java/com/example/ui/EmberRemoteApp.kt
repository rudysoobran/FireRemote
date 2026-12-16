package com.example.ui

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.ActiveSheet
import com.example.model.BluetoothConnectionState
import com.example.model.RemoteAction
import com.example.ui.components.BluetoothSheet
import com.example.ui.components.KeyboardSheet
import com.example.ui.components.RemoteControlSurface
import com.example.ui.components.SettingsSheet
import com.example.ui.components.VoiceSearchSheet
import com.example.ui.theme.EmberRemoteTheme
import com.example.ui.theme.LocalRemotePalette

@Composable
fun EmberRemoteApp(
    viewModel: RemoteViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val btPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        viewModel.onBluetoothPermissionsResult()
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        viewModel.onMicPermissionResult()
    }

    val btEnableLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.onBluetoothEnabledResult()
    }

    val btDiscoverableLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        viewModel.onDiscoverableResult(result.resultCode)
    }

    BackHandler(enabled = uiState.activeSheet != ActiveSheet.NONE) {
        viewModel.closeSheet()
    }

    EmberRemoteTheme(darkTheme = uiState.preferences.darkThemeEnabled) {
        val palette = LocalRemotePalette.current
        val bgColor = MaterialTheme.colorScheme.background

        Scaffold(
            containerColor = bgColor,
            contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgColor)
                    .drawBehind {
                        // Ambient radial glow behind the remote chassis
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    palette.voiceAccent.copy(alpha = 0.08f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.5f, size.height * 0.28f),
                                radius = size.minDimension * 0.72f,
                            ),
                            radius = size.minDimension * 0.72f,
                            center = Offset(size.width * 0.5f, size.height * 0.28f),
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    palette.emberAccent.copy(alpha = 0.05f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.5f, size.height * 0.85f),
                                radius = size.minDimension * 0.6f,
                            ),
                            radius = size.minDimension * 0.6f,
                            center = Offset(size.width * 0.5f, size.height * 0.85f),
                        )
                    }
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets(0.dp)),
            ) {
                val isWideLayout = maxWidth >= 680.dp

                if (isWideLayout) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center,
                        ) {
                            RemoteControlSurface(
                                uiState = uiState,
                                onAction = viewModel::triggerAction,
                                onOpenSheet = viewModel::openSheet,
                                onQuickShortcut = viewModel::triggerQuickAppShortcut,
                            )
                        }

                        AdaptiveCompanionPane(
                            connectionState = uiState.connectionState,
                            localDeviceName = uiState.discoverability.localDeviceName,
                            onOpenBluetooth = { viewModel.openSheet(ActiveSheet.BLUETOOTH) },
                            onOpenVoice = { viewModel.openSheet(ActiveSheet.VOICE_SEARCH) },
                            onOpenKeyboard = { viewModel.openSheet(ActiveSheet.KEYBOARD) },
                            onRecents = { viewModel.triggerAction(RemoteAction.RECENTS) },
                            modifier = Modifier.weight(0.9f),
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        RemoteControlSurface(
                            uiState = uiState,
                            onAction = viewModel::triggerAction,
                            onOpenSheet = viewModel::openSheet,
                            onQuickShortcut = viewModel::triggerQuickAppShortcut,
                        )
                    }
                }
            }

            when (uiState.activeSheet) {
                ActiveSheet.BLUETOOTH -> {
                    BluetoothSheet(
                        connectionState = uiState.connectionState,
                        discoverability = uiState.discoverability,
                        pairedDevices = uiState.pairedDevices,
                        discoveredDevices = uiState.discoveredDevices,
                        isScanning = uiState.isScanning,
                        onRequestPermissions = {
                            btPermissionLauncher.launch(viewModel.requiredBluetoothPermissions())
                        },
                        onRequestEnableBluetooth = {
                            btEnableLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                        },
                        onRequestDiscoverable = {
                            val discoverableIntent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
                                putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 120)
                            }
                            btDiscoverableLauncher.launch(discoverableIntent)
                        },
                        onToggleScan = viewModel::toggleScan,
                        onConnect = viewModel::connectDevice,
                        onDisconnect = viewModel::disconnectDevice,
                        onDismiss = viewModel::closeSheet,
                    )
                }

                ActiveSheet.VOICE_SEARCH -> {
                    VoiceSearchSheet(
                        voiceState = uiState.voiceState,
                        onRequestMicPermission = {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        },
                        onToggleListening = viewModel::toggleVoiceListening,
                        onTranscriptChange = viewModel::updateVoiceTranscript,
                        onSendToTv = viewModel::sendVoiceQueryToTv,
                        onTriggerTvVoiceKey = viewModel::triggerTvVoiceKey,
                        onDismiss = viewModel::closeSheet,
                    )
                }

                ActiveSheet.KEYBOARD -> {
                    KeyboardSheet(
                        onSendText = viewModel::sendKeyboardText,
                        onBackspace = viewModel::sendKeyboardBackspace,
                        onDismiss = viewModel::closeSheet,
                    )
                }

                ActiveSheet.SETTINGS -> {
                    SettingsSheet(
                        preferences = uiState.preferences,
                        onHapticsChange = viewModel::setHapticsEnabled,
                        onVolumeKeysChange = viewModel::setVolumeButtonsControlTv,
                        onAutoReconnectChange = viewModel::setAutoReconnect,
                        onDpadSwipeChange = viewModel::setDpadSwipeEnabled,
                        onDarkThemeChange = viewModel::setDarkThemeEnabled,
                        onDismiss = viewModel::closeSheet,
                    )
                }

                ActiveSheet.NONE -> Unit
            }
        }
    }
}

@Composable
private fun AdaptiveCompanionPane(
    connectionState: BluetoothConnectionState,
    localDeviceName: String,
    onOpenBluetooth: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenKeyboard: () -> Unit,
    onRecents: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalRemotePalette.current
    val phoneName = localDeviceName.ifBlank { "this phone" }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.bt_pairing_guide_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.voiceAccent,
                )
                Text(
                    text = stringResource(R.string.bt_pairing_guide_steps, phoneName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onOpenBluetooth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.Bluetooth, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (connectionState is BluetoothConnectionState.Connected) {
                            connectionState.deviceName
                        } else {
                            stringResource(R.string.tap_to_pair)
                        }
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = onOpenVoice,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.voice_title))
                }
                OutlinedButton(
                    onClick = onOpenKeyboard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.Keyboard, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.kb_title))
                }
                OutlinedButton(
                    onClick = onRecents,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.Apps, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.cd_recents))
                }
            }
        }
    }
}

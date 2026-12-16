package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BluetoothConnectionState
import com.example.model.BluetoothDeviceUi
import com.example.model.BluetoothDiscoverabilityUi
import com.example.ui.theme.LocalRemotePalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BluetoothSheet(
    connectionState: BluetoothConnectionState,
    discoverability: BluetoothDiscoverabilityUi,
    pairedDevices: List<BluetoothDeviceUi>,
    discoveredDevices: List<BluetoothDeviceUi>,
    isScanning: Boolean,
    onRequestPermissions: () -> Unit,
    onRequestEnableBluetooth: () -> Unit,
    onRequestDiscoverable: () -> Unit,
    onToggleScan: () -> Unit,
    onConnect: (String) -> Unit,
    onDisconnect: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val palette = LocalRemotePalette.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.bt_sheet_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.bt_sheet_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("bt_sheet_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                    )
                }
            }

            // State-driven action banner
            when (connectionState) {
                BluetoothConnectionState.PermissionsRequired -> {
                    Button(
                        onClick = onRequestPermissions,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("bt_grant_permissions_button"),
                    ) {
                        Icon(Icons.Rounded.Bluetooth, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.bt_grant_permissions))
                    }
                }

                BluetoothConnectionState.BluetoothDisabled -> {
                    Button(
                        onClick = onRequestEnableBluetooth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("bt_enable_button"),
                    ) {
                        Icon(Icons.Rounded.Bluetooth, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.bt_enable_button))
                    }
                }

                is BluetoothConnectionState.Connected -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.statusConnected.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, palette.statusConnected.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BluetoothConnected,
                                    contentDescription = null,
                                    tint = palette.statusConnected,
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = connectionState.deviceName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = connectionState.address,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onDisconnect,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("bt_disconnect_button"),
                            ) {
                                Icon(Icons.Rounded.LinkOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.bt_disconnect))
                            }
                        }
                    }
                }

                BluetoothConnectionState.Unsupported -> {
                    Text(
                        text = stringResource(R.string.status_unsupported),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.powerAccent,
                    )
                }

                is BluetoothConnectionState.Error -> {
                    Text(
                        text = connectionState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.powerAccent,
                    )
                }

                else -> Unit
            }

            // Discoverable & Scan Controls when Bluetooth is enabled and permitted
            if (connectionState !is BluetoothConnectionState.PermissionsRequired &&
                connectionState !is BluetoothConnectionState.BluetoothDisabled &&
                connectionState !is BluetoothConnectionState.Unsupported
            ) {
                val phoneName = discoverability.localDeviceName.ifBlank { "this phone" }

                if (discoverability.isDiscoverable) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.voiceAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, palette.voiceAccent.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.bt_discoverable_active_title,
                                    discoverability.secondsRemaining,
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.voiceAccent,
                            )
                            Text(
                                text = stringResource(R.string.bt_discoverable_active_desc, phoneName),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.bt_discoverable_hint, phoneName),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onRequestDiscoverable,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.voiceAccent,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("bt_discoverable_button"),
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.bt_make_discoverable),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleScan,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("bt_scan_button"),
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.bt_stop_scan))
                        } else {
                            Icon(Icons.AutoMirrored.Rounded.BluetoothSearching, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.bt_scan_devices))
                        }
                    }
                }
            }

            // Paired Devices
            Text(
                text = stringResource(R.string.bt_paired_devices),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (pairedDevices.isEmpty()) {
                Text(
                    text = stringResource(R.string.bt_no_paired),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pairedDevices.forEach { device ->
                        DeviceRowCard(
                            device = device,
                            onConnect = { onConnect(device.address) },
                            onDisconnect = onDisconnect,
                        )
                    }
                }
            }

            // Nearby Discovered Devices
            if (discoveredDevices.isNotEmpty() || isScanning) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.bt_discovered_devices),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (isScanning) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = palette.voiceAccent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    discoveredDevices.forEach { device ->
                        DeviceRowCard(
                            device = device,
                            onConnect = { onConnect(device.address) },
                            onDisconnect = onDisconnect,
                        )
                    }
                }
            }

            // 3-Step Pairing Guide for 4K Firestick 2nd Gen
            val guidePhoneName = discoverability.localDeviceName.ifBlank { "this phone" }
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.bt_pairing_guide_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.voiceAccent,
                    )
                    Text(
                        text = stringResource(R.string.bt_pairing_guide_steps, guidePhoneName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceRowCard(
    device: BluetoothDeviceUi,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
) {
    val palette = LocalRemotePalette.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (device.isConnected) {
                palette.statusConnected.copy(alpha = 0.7f)
            } else if (device.isLikelyFireTv) {
                palette.voiceAccent.copy(alpha = 0.4f)
            } else {
                palette.buttonBorder.copy(alpha = 0.4f)
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = if (device.isLikelyFireTv) Icons.Rounded.Tv else Icons.Rounded.Bluetooth,
                    contentDescription = null,
                    tint = if (device.isLikelyFireTv) palette.voiceAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = device.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = device.address,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            if (device.isConnected) {
                OutlinedButton(
                    onClick = onDisconnect,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.bt_disconnect))
                }
            } else {
                Button(
                    onClick = onConnect,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (device.isLikelyFireTv) palette.voiceAccent else MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.bt_connect))
                }
            }
        }
    }
}

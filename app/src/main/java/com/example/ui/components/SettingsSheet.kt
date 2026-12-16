package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.RemotePreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    preferences: RemotePreferences,
    onHapticsChange: (Boolean) -> Unit,
    onVolumeKeysChange: (Boolean) -> Unit,
    onAutoReconnectChange: (Boolean) -> Unit,
    onDpadSwipeChange: (Boolean) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("settings_sheet_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                    )
                }
            }

            PreferenceToggleRow(
                title = stringResource(R.string.settings_haptics_title),
                subtitle = stringResource(R.string.settings_haptics_desc),
                checked = preferences.hapticsEnabled,
                onCheckedChange = onHapticsChange,
                testTag = "pref_haptics_switch",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            PreferenceToggleRow(
                title = stringResource(R.string.settings_vol_keys_title),
                subtitle = stringResource(R.string.settings_vol_keys_desc),
                checked = preferences.volumeButtonsControlTv,
                onCheckedChange = onVolumeKeysChange,
                testTag = "pref_volume_keys_switch",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            PreferenceToggleRow(
                title = stringResource(R.string.settings_auto_connect_title),
                subtitle = stringResource(R.string.settings_auto_connect_desc),
                checked = preferences.autoReconnect,
                onCheckedChange = onAutoReconnectChange,
                testTag = "pref_auto_connect_switch",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            PreferenceToggleRow(
                title = stringResource(R.string.settings_dpad_mode_title),
                subtitle = stringResource(R.string.settings_dpad_mode_desc),
                checked = preferences.dpadSwipeEnabled,
                onCheckedChange = onDpadSwipeChange,
                testTag = "pref_dpad_swipe_switch",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            PreferenceToggleRow(
                title = stringResource(R.string.settings_dark_theme_title),
                subtitle = stringResource(R.string.settings_dark_theme_desc),
                checked = preferences.darkThemeEnabled,
                onCheckedChange = onDarkThemeChange,
                testTag = "pref_dark_theme_switch",
            )
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

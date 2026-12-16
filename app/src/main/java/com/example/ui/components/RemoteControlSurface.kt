package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ActiveSheet
import com.example.model.BluetoothConnectionState
import com.example.model.RemoteAction
import com.example.ui.RemoteScreenUiState
import com.example.ui.theme.LocalRemotePalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RemoteControlSurface(
    uiState: RemoteScreenUiState,
    onAction: (RemoteAction) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onQuickShortcut: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalRemotePalette.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top Status & Quick Tools Bar
        RemoteTopBar(
            connectionState = uiState.connectionState,
            onBluetoothClick = { onOpenSheet(ActiveSheet.BLUETOOTH) },
            onKeyboardClick = { onOpenSheet(ActiveSheet.KEYBOARD) },
            onSettingsClick = { onOpenSheet(ActiveSheet.SETTINGS) },
            modifier = Modifier.widthIn(max = 420.dp),
        )

        // Fixed-height transient command feedback banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = uiState.feedbackBanner != null,
                enter = fadeIn(animationSpec = tween(150)),
                exit = fadeOut(animationSpec = tween(250)),
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                    tonalElevation = 2.dp,
                ) {
                    Text(
                        text = uiState.feedbackBanner.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.voiceAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }
        }

        // Physical 4K Firestick 2nd Gen Remote Chassis
        Column(
            modifier = Modifier
                .widthIn(max = 356.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 22.dp,
                    shape = RoundedCornerShape(40.dp),
                    ambientColor = Color.Black.copy(alpha = 0.6f),
                    spotColor = Color.Black.copy(alpha = 0.7f),
                )
                .clip(RoundedCornerShape(40.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.chassisStart, palette.chassisEnd)
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            palette.buttonBorder.copy(alpha = 0.7f),
                            palette.buttonBorder.copy(alpha = 0.2f),
                        )
                    ),
                    shape = RoundedCornerShape(40.dp),
                )
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Subtle hardware model indicator
            Text(
                text = stringResource(R.string.remote_subtitle).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMuted,
            )

            // Row 1: Power | Voice Search | Live TV Guide
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TactileCircleButton(
                    icon = Icons.Rounded.PowerSettingsNew,
                    contentDesc = stringResource(R.string.cd_power),
                    testTag = "power_button",
                    iconTint = palette.powerAccent,
                    isHighlighted = uiState.lastPressedAction == RemoteAction.POWER,
                    onClick = { onAction(RemoteAction.POWER) },
                )

                VoiceMicButton(
                    isHighlighted = uiState.lastPressedAction == RemoteAction.VOICE_SEARCH,
                    onClick = { onAction(RemoteAction.VOICE_SEARCH) },
                )

                TactileCircleButton(
                    icon = Icons.Rounded.LiveTv,
                    contentDesc = stringResource(R.string.cd_tv_guide),
                    testTag = "tv_guide_button",
                    isHighlighted = uiState.lastPressedAction == RemoteAction.TV_GUIDE,
                    onClick = { onAction(RemoteAction.TV_GUIDE) },
                )
            }

            // Centerpiece: Clean Circular Directional Pad
            DirectionalPad(
                lastPressedAction = uiState.lastPressedAction,
                swipeEnabled = uiState.preferences.dpadSwipeEnabled,
                onAction = onAction,
                diameter = 212.dp,
            )

            // Row 2: Back | Home | Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TactileCircleButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDesc = stringResource(R.string.cd_back),
                    testTag = "back_button",
                    isHighlighted = uiState.lastPressedAction == RemoteAction.BACK,
                    onClick = { onAction(RemoteAction.BACK) },
                )

                TactileCircleButton(
                    icon = Icons.Rounded.Home,
                    contentDesc = stringResource(R.string.cd_home),
                    testTag = "home_button",
                    isHighlighted = uiState.lastPressedAction == RemoteAction.HOME,
                    onClick = { onAction(RemoteAction.HOME) },
                    size = 56.dp,
                )

                TactileCircleButton(
                    icon = Icons.Rounded.Menu,
                    contentDesc = stringResource(R.string.cd_menu),
                    testTag = "menu_button",
                    isHighlighted = uiState.lastPressedAction == RemoteAction.MENU,
                    onClick = { onAction(RemoteAction.MENU) },
                )
            }

            // Row 3: Media Playback Controls (Rewind | Play/Pause | Fast Forward)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RepeatablePillButton(
                    icon = Icons.Rounded.FastRewind,
                    contentDesc = stringResource(R.string.cd_rewind),
                    testTag = "rewind_button",
                    isHighlighted = uiState.lastPressedAction == RemoteAction.REWIND,
                    onAction = { onAction(RemoteAction.REWIND) },
                    modifier = Modifier.weight(1f),
                )

                PlayPauseButton(
                    isHighlighted = uiState.lastPressedAction == RemoteAction.PLAY_PAUSE,
                    onClick = { onAction(RemoteAction.PLAY_PAUSE) },
                    modifier = Modifier.weight(1.3f),
                )

                RepeatablePillButton(
                    icon = Icons.Rounded.FastForward,
                    contentDesc = stringResource(R.string.cd_fast_forward),
                    testTag = "fast_forward_button",
                    isHighlighted = uiState.lastPressedAction == RemoteAction.FAST_FORWARD,
                    onAction = { onAction(RemoteAction.FAST_FORWARD) },
                    modifier = Modifier.weight(1f),
                )
            }

            // Row 4: Volume Rocker | Mute + TV Settings | Channel Rocker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VerticalRockerPill(
                    label = stringResource(R.string.label_vol),
                    topIcon = Icons.Rounded.Add,
                    bottomIcon = Icons.Rounded.Remove,
                    topDesc = stringResource(R.string.cd_volume_up),
                    bottomDesc = stringResource(R.string.cd_volume_down),
                    topTag = "volume_up_button",
                    bottomTag = "volume_down_button",
                    topHighlighted = uiState.lastPressedAction == RemoteAction.VOLUME_UP,
                    bottomHighlighted = uiState.lastPressedAction == RemoteAction.VOLUME_DOWN,
                    onTopAction = { onAction(RemoteAction.VOLUME_UP) },
                    onBottomAction = { onAction(RemoteAction.VOLUME_DOWN) },
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TactileCircleButton(
                        icon = Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDesc = stringResource(R.string.cd_mute),
                        testTag = "mute_button",
                        isHighlighted = uiState.lastPressedAction == RemoteAction.MUTE,
                        onClick = { onAction(RemoteAction.MUTE) },
                    )
                    TactileCircleButton(
                        icon = Icons.Rounded.Settings,
                        contentDesc = stringResource(R.string.cd_settings),
                        testTag = "tv_settings_button",
                        isHighlighted = uiState.lastPressedAction == RemoteAction.SETTINGS,
                        onClick = { onAction(RemoteAction.SETTINGS) },
                    )
                }

                VerticalRockerPill(
                    label = stringResource(R.string.label_ch),
                    topIcon = Icons.Rounded.KeyboardArrowUp,
                    bottomIcon = Icons.Rounded.KeyboardArrowDown,
                    topDesc = stringResource(R.string.cd_channel_up),
                    bottomDesc = stringResource(R.string.cd_channel_down),
                    topTag = "channel_up_button",
                    bottomTag = "channel_down_button",
                    topHighlighted = uiState.lastPressedAction == RemoteAction.CHANNEL_UP,
                    bottomHighlighted = uiState.lastPressedAction == RemoteAction.CHANNEL_DOWN,
                    onTopAction = { onAction(RemoteAction.CHANNEL_UP) },
                    onBottomAction = { onAction(RemoteAction.CHANNEL_DOWN) },
                )
            }

            // Row 5: Quick Streaming Preset Strip (4 buttons like 4K 2nd Gen remote)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShortcutAppPill(
                    label = stringResource(R.string.shortcut_search),
                    accentColor = palette.voiceAccent,
                    icon = Icons.Rounded.Search,
                    testTag = "shortcut_search_button",
                    onClick = { onAction(RemoteAction.SEARCH) },
                    modifier = Modifier.weight(1f),
                )
                ShortcutAppPill(
                    label = stringResource(R.string.shortcut_prime),
                    accentColor = palette.voiceAccent,
                    icon = null,
                    testTag = "shortcut_prime_button",
                    onClick = { onQuickShortcut("Prime Video") },
                    modifier = Modifier.weight(1f),
                )
                ShortcutAppPill(
                    label = stringResource(R.string.shortcut_netflix),
                    accentColor = palette.powerAccent,
                    icon = null,
                    testTag = "shortcut_netflix_button",
                    onClick = { onQuickShortcut("Netflix") },
                    modifier = Modifier.weight(1f),
                )
                ShortcutAppPill(
                    label = stringResource(R.string.shortcut_youtube),
                    accentColor = palette.emberAccent,
                    icon = null,
                    testTag = "shortcut_youtube_button",
                    onClick = { onQuickShortcut("YouTube") },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun RemoteTopBar(
    connectionState: BluetoothConnectionState,
    onBluetoothClick: () -> Unit,
    onKeyboardClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalRemotePalette.current
    val transition = rememberInfiniteTransition(label = "bt_dot_pulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    val (dotColor, btIcon, titleText, subtitleText) = when (connectionState) {
        is BluetoothConnectionState.Connected -> QuadInfo(
            palette.statusConnected,
            Icons.Rounded.BluetoothConnected,
            connectionState.deviceName,
            stringResource(R.string.status_connected),
        )
        is BluetoothConnectionState.Connecting -> QuadInfo(
            palette.statusConnecting,
            Icons.Rounded.Bluetooth,
            connectionState.deviceName,
            stringResource(R.string.status_connecting),
        )
        BluetoothConnectionState.InitializingHid -> QuadInfo(
            palette.statusConnecting,
            Icons.Rounded.Bluetooth,
            stringResource(R.string.app_name),
            stringResource(R.string.bt_hid_initializing),
        )
        BluetoothConnectionState.ReadyDisconnected -> QuadInfo(
            palette.voiceAccent,
            Icons.Rounded.Bluetooth,
            stringResource(R.string.tap_to_pair),
            stringResource(R.string.status_ready),
        )
        BluetoothConnectionState.BluetoothDisabled -> QuadInfo(
            palette.powerAccent,
            Icons.Rounded.BluetoothDisabled,
            stringResource(R.string.status_bluetooth_off),
            stringResource(R.string.tap_to_pair),
        )
        BluetoothConnectionState.PermissionsRequired -> QuadInfo(
            palette.statusConnecting,
            Icons.Rounded.Bluetooth,
            stringResource(R.string.status_permission_needed),
            stringResource(R.string.tap_to_pair),
        )
        BluetoothConnectionState.Unsupported -> QuadInfo(
            palette.powerAccent,
            Icons.Rounded.BluetoothDisabled,
            stringResource(R.string.status_unsupported),
            stringResource(R.string.tap_to_pair),
        )
        is BluetoothConnectionState.Error -> QuadInfo(
            palette.powerAccent,
            Icons.Rounded.BluetoothDisabled,
            connectionState.message,
            stringResource(R.string.tap_to_pair),
        )
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 2.dp,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, palette.buttonBorder.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .clickable(onClick = onBluetoothClick)
                .testTag("bluetooth_status_pill"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(
                            dotColor.copy(
                                alpha = if (connectionState is BluetoothConnectionState.Connecting) pulseAlpha else 1f
                            )
                        ),
                )
                Icon(
                    imageVector = btIcon,
                    contentDescription = stringResource(R.string.cd_bluetooth_sheet),
                    tint = dotColor,
                    modifier = Modifier.size(18.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        IconButton(
            onClick = onKeyboardClick,
            modifier = Modifier.testTag("keyboard_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Keyboard,
                contentDescription = stringResource(R.string.cd_keyboard),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }

        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier.testTag("settings_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = stringResource(R.string.cd_remote_settings),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

private data class QuadInfo(
    val color: Color,
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
)

@Composable
private fun VoiceMicButton(
    isHighlighted: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalRemotePalette.current
    val scale by animateFloatAsState(
        targetValue = if (isHighlighted) 0.92f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "mic_scale",
    )
    val voiceDesc = stringResource(R.string.cd_voice_search)

    Box(
        modifier = Modifier
            .size(62.dp)
            .scale(scale)
            .shadow(10.dp, CircleShape)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.voiceGlow,
                        palette.buttonFill,
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(palette.voiceAccent, palette.emberAccent.copy(alpha = 0.6f))
                ),
                shape = CircleShape,
            )
            .clickable(onClick = onClick)
            .testTag("voice_search_button")
            .semantics {
                contentDescription = voiceDesc
                role = Role.Button
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Mic,
            contentDescription = null,
            tint = palette.voiceAccent,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun TactileCircleButton(
    icon: ImageVector,
    contentDesc: String,
    testTag: String,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    iconTint: Color? = null,
) {
    val palette = LocalRemotePalette.current
    val fill by animateColorAsState(
        targetValue = if (isHighlighted) palette.buttonPressed else palette.buttonFill,
        label = "circle_btn_fill",
    )
    val scale by animateFloatAsState(
        targetValue = if (isHighlighted) 0.92f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "circle_btn_scale",
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(fill)
            .border(1.dp, palette.buttonBorder.copy(alpha = 0.6f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag)
            .semantics {
                contentDescription = contentDesc
                role = Role.Button
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint ?: MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun RepeatablePillButton(
    icon: ImageVector,
    contentDesc: String,
    testTag: String,
    isHighlighted: Boolean,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalRemotePalette.current
    val scope = rememberCoroutineScope()
    var pressed by remember { mutableStateOf(false) }
    val active = pressed || isHighlighted
    val fill by animateColorAsState(
        targetValue = if (active) palette.buttonPressed else palette.buttonFill,
        label = "pill_fill",
    )
    val scale by animateFloatAsState(
        targetValue = if (active) 0.93f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "pill_scale",
    )

    Box(
        modifier = modifier
            .height(48.dp)
            .scale(scale)
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(fill)
            .border(1.dp, palette.buttonBorder.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
            .testTag(testTag)
            .semantics {
                contentDescription = contentDesc
                role = Role.Button
                onClick(label = contentDesc) {
                    onAction()
                    true
                }
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onAction()
                    val job = scope.launch {
                        delay(340L)
                        while (true) {
                            onAction()
                            delay(130L)
                        }
                    }
                    try {
                        waitForUpOrCancellation()
                    } finally {
                        job.cancel()
                        pressed = false
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun PlayPauseButton(
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalRemotePalette.current
    val fill by animateColorAsState(
        targetValue = if (isHighlighted) palette.voiceGlow else palette.buttonFill,
        label = "play_pause_fill",
    )
    val scale by animateFloatAsState(
        targetValue = if (isHighlighted) 0.93f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "play_pause_scale",
    )
    val desc = stringResource(R.string.cd_play_pause)

    Box(
        modifier = modifier
            .height(50.dp)
            .scale(scale)
            .shadow(5.dp, RoundedCornerShape(25.dp))
            .clip(RoundedCornerShape(25.dp))
            .background(fill)
            .border(
                width = 1.2.dp,
                color = if (isHighlighted) palette.voiceAccent else palette.buttonBorder.copy(alpha = 0.7f),
                shape = RoundedCornerShape(25.dp),
            )
            .clickable(onClick = onClick)
            .testTag("play_pause_button")
            .semantics {
                contentDescription = desc
                role = Role.Button
            },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp),
            )
            Icon(
                imageVector = Icons.Rounded.Pause,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun VerticalRockerPill(
    label: String,
    topIcon: ImageVector,
    bottomIcon: ImageVector,
    topDesc: String,
    bottomDesc: String,
    topTag: String,
    bottomTag: String,
    topHighlighted: Boolean,
    bottomHighlighted: Boolean,
    onTopAction: () -> Unit,
    onBottomAction: () -> Unit,
) {
    val palette = LocalRemotePalette.current

    Column(
        modifier = Modifier
            .width(66.dp)
            .height(126.dp)
            .shadow(6.dp, RoundedCornerShape(33.dp))
            .clip(RoundedCornerShape(33.dp))
            .background(palette.buttonFill)
            .border(1.dp, palette.buttonBorder.copy(alpha = 0.65f), RoundedCornerShape(33.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        RockerHalfButton(
            icon = topIcon,
            contentDesc = topDesc,
            testTag = topTag,
            isHighlighted = topHighlighted,
            onAction = onTopAction,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMuted,
            fontWeight = FontWeight.SemiBold,
        )

        RockerHalfButton(
            icon = bottomIcon,
            contentDesc = bottomDesc,
            testTag = bottomTag,
            isHighlighted = bottomHighlighted,
            onAction = onBottomAction,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
    }
}

@Composable
private fun RockerHalfButton(
    icon: ImageVector,
    contentDesc: String,
    testTag: String,
    isHighlighted: Boolean,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalRemotePalette.current
    val scope = rememberCoroutineScope()
    var pressed by remember { mutableStateOf(false) }
    val active = pressed || isHighlighted
    val tint by animateColorAsState(
        targetValue = if (active) palette.voiceAccent else MaterialTheme.colorScheme.onSurface,
        label = "rocker_tint",
    )

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
            .semantics {
                contentDescription = contentDesc
                role = Role.Button
                onClick(label = contentDesc) {
                    onAction()
                    true
                }
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onAction()
                    val job = scope.launch {
                        delay(340L)
                        while (true) {
                            onAction()
                            delay(120L)
                        }
                    }
                    try {
                        waitForUpOrCancellation()
                    } finally {
                        job.cancel()
                        pressed = false
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun ShortcutAppPill(
    label: String,
    accentColor: Color,
    icon: ImageVector?,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalRemotePalette.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.buttonFill,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, palette.buttonBorder.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                )
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

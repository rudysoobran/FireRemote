package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalRemotePalette
import com.example.voice.VoiceSearchUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceSearchSheet(
    voiceState: VoiceSearchUiState,
    onRequestMicPermission: () -> Unit,
    onToggleListening: () -> Unit,
    onTranscriptChange: (String) -> Unit,
    onSendToTv: (String) -> Unit,
    onTriggerTvVoiceKey: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val palette = LocalRemotePalette.current

    val orbScale by animateFloatAsState(
        targetValue = if (voiceState.isListening) 1f + (voiceState.rmsNormalized * 0.28f) else 1f,
        animationSpec = spring(stiffness = 400f),
        label = "voice_orb_scale",
    )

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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.voice_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("voice_sheet_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                    )
                }
            }

            if (!voiceState.hasMicPermission) {
                Text(
                    text = stringResource(R.string.voice_mic_permission_needed),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = onRequestMicPermission,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("voice_grant_mic_button"),
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.voice_grant_mic))
                }
            } else if (!voiceState.isAvailable) {
                Text(
                    text = stringResource(R.string.voice_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                // Pulsing Voice Orb
                Box(
                    modifier = Modifier
                        .size(112.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .scale(orbScale)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        palette.voiceAccent.copy(alpha = if (voiceState.isListening) 0.4f else 0.16f),
                                        palette.voiceGlow.copy(alpha = 0.05f),
                                    )
                                )
                            ),
                    )
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(palette.buttonFill)
                            .border(
                                width = 2.dp,
                                color = if (voiceState.isListening) palette.voiceAccent else palette.buttonBorder,
                                shape = CircleShape,
                            )
                            .clickable(onClick = onToggleListening)
                            .testTag("voice_orb_toggle_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (voiceState.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = stringResource(R.string.cd_voice_search),
                            tint = palette.voiceAccent,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }

                Text(
                    text = if (voiceState.isListening) {
                        stringResource(R.string.voice_listening)
                    } else {
                        voiceState.errorMessage ?: stringResource(R.string.voice_tap_to_speak)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (voiceState.errorMessage != null && !voiceState.isListening) {
                        palette.emberAccent
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }

            OutlinedTextField(
                value = voiceState.transcript,
                onValueChange = onTranscriptChange,
                placeholder = { Text(stringResource(R.string.voice_search_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (voiceState.transcript.isNotBlank()) {
                            onSendToTv(voiceState.transcript)
                        }
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("voice_transcript_input"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onTriggerTvVoiceKey,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("voice_trigger_tv_key_button"),
                ) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.voice_open_tv_mic))
                }

                Button(
                    onClick = { onSendToTv(voiceState.transcript) },
                    enabled = voiceState.transcript.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("voice_send_to_tv_button"),
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.voice_send_to_tv))
                }
            }
        }
    }
}

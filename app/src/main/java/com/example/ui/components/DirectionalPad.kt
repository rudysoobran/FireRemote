package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.RemoteAction
import com.example.ui.theme.LocalRemotePalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun DirectionalPad(
    lastPressedAction: RemoteAction?,
    swipeEnabled: Boolean,
    onAction: (RemoteAction) -> Unit,
    modifier: Modifier = Modifier,
    diameter: Dp = 236.dp,
) {
    val palette = LocalRemotePalette.current
    val outerGlowColor = palette.voiceAccent

    var activeDirection by remember { mutableStateOf<RemoteAction?>(null) }
    val highlightedAction = activeDirection ?: lastPressedAction

    Box(
        modifier = modifier
            .size(diameter)
            .shadow(
                elevation = 14.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.55f),
                spotColor = Color.Black.copy(alpha = 0.65f),
            )
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.dpadRingOuter,
                        palette.dpadRingInner,
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.buttonBorder.copy(alpha = 0.9f),
                        palette.buttonBorder.copy(alpha = 0.25f),
                    )
                ),
                shape = CircleShape,
            )
            .then(
                if (swipeEnabled) {
                    Modifier.pointerInput(Unit) {
                        var accumX = 0f
                        var accumY = 0f
                        var triggered = false
                        detectDragGestures(
                            onDragStart = {
                                accumX = 0f
                                accumY = 0f
                                triggered = false
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                if (triggered) return@detectDragGestures
                                accumX += dragAmount.x
                                accumY += dragAmount.y
                                val threshold = 42f
                                if (abs(accumX) > threshold || abs(accumY) > threshold) {
                                    triggered = true
                                    val dir = if (abs(accumX) > abs(accumY)) {
                                        if (accumX > 0) RemoteAction.DPAD_RIGHT else RemoteAction.DPAD_LEFT
                                    } else {
                                        if (accumY > 0) RemoteAction.DPAD_DOWN else RemoteAction.DPAD_UP
                                    }
                                    onAction(dir)
                                }
                            },
                        )
                    }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle directional sector highlight & precision ring lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f

            drawCircle(
                color = palette.buttonBorder.copy(alpha = 0.28f),
                radius = radius * 0.52f,
                center = center,
            )

            val glowCenter = when (highlightedAction) {
                RemoteAction.DPAD_UP -> Offset(center.x, radius * 0.34f)
                RemoteAction.DPAD_DOWN -> Offset(center.x, size.height - radius * 0.34f)
                RemoteAction.DPAD_LEFT -> Offset(radius * 0.34f, center.y)
                RemoteAction.DPAD_RIGHT -> Offset(size.width - radius * 0.34f, center.y)
                else -> null
            }
            if (glowCenter != null) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            outerGlowColor.copy(alpha = 0.34f),
                            Color.Transparent,
                        ),
                        center = glowCenter,
                        radius = radius * 0.48f,
                    ),
                    radius = radius * 0.48f,
                    center = glowCenter,
                )
            }
        }

        // UP
        DpadDirectionButton(
            action = RemoteAction.DPAD_UP,
            icon = Icons.Rounded.KeyboardArrowUp,
            contentDesc = stringResource(R.string.cd_dpad_up),
            testTag = "dpad_up_button",
            isHighlighted = highlightedAction == RemoteAction.DPAD_UP,
            onPressedChange = { pressed -> activeDirection = if (pressed) RemoteAction.DPAD_UP else null },
            onAction = onAction,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 8.dp),
        )

        // DOWN
        DpadDirectionButton(
            action = RemoteAction.DPAD_DOWN,
            icon = Icons.Rounded.KeyboardArrowDown,
            contentDesc = stringResource(R.string.cd_dpad_down),
            testTag = "dpad_down_button",
            isHighlighted = highlightedAction == RemoteAction.DPAD_DOWN,
            onPressedChange = { pressed -> activeDirection = if (pressed) RemoteAction.DPAD_DOWN else null },
            onAction = onAction,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-8).dp),
        )

        // LEFT
        DpadDirectionButton(
            action = RemoteAction.DPAD_LEFT,
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDesc = stringResource(R.string.cd_dpad_left),
            testTag = "dpad_left_button",
            isHighlighted = highlightedAction == RemoteAction.DPAD_LEFT,
            onPressedChange = { pressed -> activeDirection = if (pressed) RemoteAction.DPAD_LEFT else null },
            onAction = onAction,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 8.dp),
        )

        // RIGHT
        DpadDirectionButton(
            action = RemoteAction.DPAD_RIGHT,
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDesc = stringResource(R.string.cd_dpad_right),
            testTag = "dpad_right_button",
            isHighlighted = highlightedAction == RemoteAction.DPAD_RIGHT,
            onPressedChange = { pressed -> activeDirection = if (pressed) RemoteAction.DPAD_RIGHT else null },
            onAction = onAction,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-8).dp),
        )

        // CENTER SELECT BUTTON
        CenterSelectButton(
            isHighlighted = highlightedAction == RemoteAction.SELECT,
            onAction = { onAction(RemoteAction.SELECT) },
        )
    }
}

@Composable
private fun DpadDirectionButton(
    action: RemoteAction,
    icon: ImageVector,
    contentDesc: String,
    testTag: String,
    isHighlighted: Boolean,
    onPressedChange: (Boolean) -> Unit,
    onAction: (RemoteAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalRemotePalette.current
    val scope = rememberCoroutineScope()
    val scale by animateFloatAsState(
        targetValue = if (isHighlighted) 0.9f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "dpad_dir_scale",
    )
    val tint by animateColorAsState(
        targetValue = if (isHighlighted) palette.voiceAccent else MaterialTheme.colorScheme.onSurface,
        label = "dpad_dir_tint",
    )

    Box(
        modifier = modifier
            .size(56.dp)
            .scale(scale)
            .clip(CircleShape)
            .testTag(testTag)
            .semantics {
                contentDescription = contentDesc
                role = Role.Button
                onClick(label = contentDesc) {
                    onAction(action)
                    true
                }
            }
            .pointerInput(action) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressedChange(true)
                    onAction(action)
                    val repeatJob = scope.launch {
                        delay(340L)
                        while (true) {
                            onAction(action)
                            delay(115L)
                        }
                    }
                    try {
                        waitForUpOrCancellation()
                    } finally {
                        repeatJob.cancel()
                        onPressedChange(false)
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(30.dp),
        )
    }
}

@Composable
private fun CenterSelectButton(
    isHighlighted: Boolean,
    onAction: () -> Unit,
) {
    val palette = LocalRemotePalette.current
    var pressed by remember { mutableStateOf(false) }
    val active = pressed || isHighlighted
    val scale by animateFloatAsState(
        targetValue = if (active) 0.93f else 1f,
        animationSpec = spring(stiffness = 650f),
        label = "select_scale",
    )
    val borderColor by animateColorAsState(
        targetValue = if (active) palette.voiceAccent else palette.buttonBorder,
        label = "select_border",
    )
    val coreFill by animateColorAsState(
        targetValue = if (active) palette.voiceGlow else palette.selectCore,
        label = "select_fill",
    )

    val selectDesc = stringResource(R.string.cd_dpad_select)

    Box(
        modifier = Modifier
            .size(80.dp)
            .scale(scale)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(coreFill)
            .border(1.5.dp, borderColor, CircleShape)
            .testTag("dpad_select_button")
            .semantics {
                contentDescription = selectDesc
                role = Role.Button
                onClick(label = selectDesc) {
                    onAction()
                    true
                }
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    val up = waitForUpOrCancellation()
                    pressed = false
                    if (up != null) {
                        onAction()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        // Tactile concentric ring on the center select button
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = if (active) palette.voiceAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    shape = CircleShape,
                ),
        )
    }
}

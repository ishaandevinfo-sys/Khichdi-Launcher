package com.example.ui.components

import android.os.SystemClock
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration

/**
 * Unified tap, stationary long-press menu, and long-press-to-drag gesture modifier.
 * Yields immediately to parent scrollables (LazyVerticalGrid / HorizontalPager) if the
 * user moves past touchSlop before the long-press timeout.
 */
fun Modifier.launcherItemGesture(
    key: Any?,
    dragEnabled: Boolean,
    hapticEnabled: Boolean,
    onTap: () -> Unit,
    onLongPressMenu: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: (Offset) -> Unit,
    onDragCancel: () -> Unit
): Modifier = composed {
    val haptic = LocalHapticFeedback.current
    val viewConfig = LocalViewConfiguration.current
    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }

    val currentTap by rememberUpdatedState(onTap)
    val currentLongPress by rememberUpdatedState(onLongPressMenu)
    val currentDragStart by rememberUpdatedState(onDragStart)
    val currentDragMove by rememberUpdatedState(onDragMove)
    val currentDragEnd by rememberUpdatedState(onDragEnd)
    val currentDragCancel by rememberUpdatedState(onDragCancel)
    val currentDragEnabled by rememberUpdatedState(dragEnabled)
    val currentHapticEnabled by rememberUpdatedState(hapticEnabled)

    this
        .onGloballyPositioned { coords ->
            rootTopLeft = coords.positionInRoot()
        }
        .pointerInput(key) {
            val touchSlop = viewConfig.touchSlop
            val longPressTimeout = viewConfig.longPressTimeoutMillis

            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val downPos = down.position
                val startTime = SystemClock.uptimeMillis()
                var longPressed = false
                var movedBeforeLongPress = false
                var releasedBeforeLongPress = false
                var releasedUpConsumed = false

                while (!longPressed && !movedBeforeLongPress && !releasedBeforeLongPress) {
                    val elapsed = SystemClock.uptimeMillis() - startTime
                    val remaining = (longPressTimeout - elapsed).coerceAtLeast(1L)
                    val event = withTimeoutOrNull(remaining) {
                        awaitPointerEvent(PointerEventPass.Main)
                    }
                    if (event == null) {
                        longPressed = true
                    } else {
                        val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                        if (change == null || change.changedToUpIgnoreConsumed()) {
                            releasedBeforeLongPress = true
                            releasedUpConsumed = change?.isConsumed == true
                        } else if ((change.position - downPos).getDistance() > touchSlop) {
                            movedBeforeLongPress = true
                        }
                    }
                }

                if (releasedBeforeLongPress) {
                    if (!down.isConsumed && !releasedUpConsumed) {
                        currentTap()
                    }
                    return@awaitEachGesture
                }

                if (movedBeforeLongPress) {
                    // Let parent HorizontalPager / LazyVerticalGrid handle scrolling normally
                    return@awaitEachGesture
                }

                // Long press triggered while stationary!
                if (currentHapticEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }

                var dragging = false
                var movedAwayWithoutDrag = false
                var lastLocalPos = downPos

                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Main)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                    if (change == null || change.changedToUpIgnoreConsumed()) {
                        if (dragging) {
                            change?.consume()
                            currentDragEnd(rootTopLeft + lastLocalPos)
                        } else if (!movedAwayWithoutDrag) {
                            currentLongPress()
                        }
                        break
                    }

                    lastLocalPos = change.position
                    if (!dragging) {
                        val movedFar = (change.position - downPos).getDistance() > touchSlop
                        if (currentDragEnabled && movedFar) {
                            dragging = true
                            change.consume()
                            currentDragStart(rootTopLeft + change.position)
                        } else if (!currentDragEnabled && movedFar) {
                            movedAwayWithoutDrag = true
                        }
                    } else {
                        if (change.positionChange() != Offset.Zero) {
                            change.consume()
                            currentDragMove(rootTopLeft + change.position)
                        }
                    }
                }
            }
        }
}

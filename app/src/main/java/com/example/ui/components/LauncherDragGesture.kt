package com.example.ui.components

import android.os.SystemClock
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.compositionLocalOf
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
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration

/**
 * Coordinates pointer ownership between launcher items (apps, folders, widgets, dock slots)
 * and the parent Home workspace background so long-pressing or dragging an item NEVER
 * simultaneously triggers the Home context menu or vertical drawer/swipe gestures.
 */
class LauncherItemTouchCoordinator {
    private var activePressCount: Int = 0
    private var activeLongPressCount: Int = 0
    private var lastItemGestureEndUptimeMs: Long = 0L

    val isItemLongPressOrDragActive: Boolean
        get() = activeLongPressCount > 0

    fun shouldBlockBackgroundGesture(cooldownMs: Long = 180L): Boolean {
        return activePressCount > 0 ||
            activeLongPressCount > 0 ||
            (SystemClock.uptimeMillis() - lastItemGestureEndUptimeMs) < cooldownMs
    }

    fun onPressStart() {
        activePressCount++
    }

    fun onPressEnd() {
        activePressCount = (activePressCount - 1).coerceAtLeast(0)
        lastItemGestureEndUptimeMs = SystemClock.uptimeMillis()
    }

    fun onLongPressStart() {
        activeLongPressCount++
    }

    fun onLongPressEnd() {
        activeLongPressCount = (activeLongPressCount - 1).coerceAtLeast(0)
        lastItemGestureEndUptimeMs = SystemClock.uptimeMillis()
    }
}

val LocalLauncherTouchCoordinator = compositionLocalOf<LauncherItemTouchCoordinator?> { null }

/**
 * Unified tap, stationary long-press menu, and smooth drag gesture modifier.
 *
 * - When [immediateDrag] is true (e.g. Edit Home Layout mode), moving past a short
 *   slop immediately picks up and moves the item under the user's hand without waiting
 *   for a long-press delay.
 * - When [immediateDrag] is false (normal Home / Drawer), moving before the long-press
 *   timeout yields cleanly to parent scrollables (HorizontalPager / LazyVerticalGrid);
 *   holding stationary claims ownership so moving drags smoothly 1:1 with the hand while
 *   releasing stationary opens the item context menu without ever mixing with Home menus.
 */
fun Modifier.launcherItemGesture(
    key: Any?,
    dragEnabled: Boolean,
    hapticEnabled: Boolean,
    immediateDrag: Boolean = false,
    onTap: () -> Unit,
    onLongPressMenu: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: (Offset) -> Unit,
    onDragCancel: () -> Unit
): Modifier = composed {
    val haptic = LocalHapticFeedback.current
    val viewConfig = LocalViewConfiguration.current
    val coordinator = LocalLauncherTouchCoordinator.current
    var layoutCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    val currentTap by rememberUpdatedState(onTap)
    val currentLongPress by rememberUpdatedState(onLongPressMenu)
    val currentDragStart by rememberUpdatedState(onDragStart)
    val currentDragMove by rememberUpdatedState(onDragMove)
    val currentDragEnd by rememberUpdatedState(onDragEnd)
    val currentDragCancel by rememberUpdatedState(onDragCancel)
    val currentDragEnabled by rememberUpdatedState(dragEnabled)
    val currentImmediateDrag by rememberUpdatedState(immediateDrag)
    val currentHapticEnabled by rememberUpdatedState(hapticEnabled)
    val currentCoordinator by rememberUpdatedState(coordinator)

    fun localToRootSafe(localPos: Offset, fallbackRoot: Offset, delta: Offset): Offset {
        val c = layoutCoords
        return if (c != null && c.isAttached) {
            c.localToRoot(localPos)
        } else {
            fallbackRoot + delta
        }
    }

    this
        .onGloballyPositioned { coords ->
            layoutCoords = coords
        }
        .pointerInput(key) {
            val touchSlop = viewConfig.touchSlop
            val dragStartSlop = (touchSlop * 0.55f).coerceAtLeast(8f)
            val effectiveLongPressTimeout = minOf(viewConfig.longPressTimeoutMillis, 320L)

            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val downPos = down.position
                val startTime = SystemClock.uptimeMillis()
                var lastRootPos = localToRootSafe(downPos, downPos, Offset.Zero)
                var longPressed = false
                var movedBeforeLongPress = false
                var releasedBeforeLongPress = false
                var releasedUpConsumed = false
                var dragging = false
                var dragEnded = false
                var longPressRegistered = false

                currentCoordinator?.onPressStart()
                try {
                    while (!longPressed && !movedBeforeLongPress && !releasedBeforeLongPress && !dragging) {
                        val elapsed = SystemClock.uptimeMillis() - startTime
                        val remaining = (effectiveLongPressTimeout - elapsed).coerceAtLeast(1L)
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
                            } else {
                                val dist = (change.position - downPos).getDistance()
                                if (currentImmediateDrag && currentDragEnabled && dist > dragStartSlop) {
                                    // Edit Mode: immediately pick up and track the user's hand
                                    change.consume()
                                    currentCoordinator?.onLongPressStart()
                                    longPressRegistered = true
                                    dragging = true
                                    lastRootPos = localToRootSafe(change.position, lastRootPos, change.positionChange())
                                    if (currentHapticEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    currentDragStart(lastRootPos)
                                } else if (dist > touchSlop) {
                                    movedBeforeLongPress = true
                                }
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

                    if (longPressed && !dragging) {
                        // Long press triggered while stationary — claim ownership from parent menus & scrollables
                        currentCoordinator?.onLongPressStart()
                        longPressRegistered = true
                        if (currentHapticEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }

                    var movedAwayWithoutDrag = false

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                        if (change == null || change.changedToUpIgnoreConsumed()) {
                            change?.consume()
                            if (dragging) {
                                dragEnded = true
                                currentDragEnd(lastRootPos)
                            } else if (!movedAwayWithoutDrag) {
                                currentLongPress()
                            }
                            break
                        }

                        // Consume all post-pickup pointer events so parent pagers/menus never interfere
                        change.consume()
                        val delta = change.positionChange()
                        lastRootPos = localToRootSafe(change.position, lastRootPos, delta)

                        if (!dragging) {
                            val distance = (change.position - downPos).getDistance()
                            if (currentDragEnabled && distance > dragStartSlop) {
                                dragging = true
                                currentDragStart(lastRootPos)
                            } else if (!currentDragEnabled && distance > touchSlop) {
                                movedAwayWithoutDrag = true
                            }
                        } else {
                            currentDragMove(lastRootPos)
                        }
                    }
                } finally {
                    if (dragging && !dragEnded) {
                        currentDragCancel()
                    }
                    if (longPressRegistered) {
                        currentCoordinator?.onLongPressEnd()
                    }
                    currentCoordinator?.onPressEnd()
                }
            }
        }
}

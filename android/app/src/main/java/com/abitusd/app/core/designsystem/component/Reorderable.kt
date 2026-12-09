package com.abitusd.app.core.designsystem.component

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.abitusd.app.core.designsystem.theme.AppSpacing
import kotlinx.coroutines.delay

private const val APPLY_WAIT_MS = 1_000L

/**
 * Column whose items are reordered by dragging a handle after a long press (no extra library).
 * The order changes on screen while dragging and [onMove] is called once, when the finger lifts,
 * with the start and end positions. The new order stays on screen until [items] reflects it,
 * or for a second when the move is not applied.
 * [item] receives the modifier for its drag handle and whether it is being dragged.
 */
@Composable
fun <T : Any> ReorderableColumn(
    items: List<T>,
    key: (T) -> Any,
    onMove: (from: Int, to: Int) -> Unit,
    modifier: Modifier = Modifier,
    gap: Dp = AppSpacing.sm,
    item: @Composable (item: T, index: Int, handle: Modifier, dragging: Boolean) -> Unit,
) {
    val latest by rememberUpdatedState(items)
    val move by rememberUpdatedState(onMove)
    val state = remember { ReorderState(key) }
    val gapPx = with(LocalDensity.current) { gap.toPx() }
    val haptics = LocalHapticFeedback.current
    val shown = state.shown(items)
    LaunchedEffect(items) { state.settle(items) }
    // A move that was never applied must not leave a false order on screen.
    LaunchedEffect(state.held, state.dragKey) {
        if (state.held != null && state.dragKey == null) {
            delay(APPLY_WAIT_MS)
            if (latest == state.held) state.held = null
        }
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        shown.forEachIndexed { index, entry ->
            val k = key(entry)
            key(k) {
                val handle =
                    Modifier.pointerInput(k) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                state.start(latest, k)
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                state.drag(k, amount.y, gapPx)
                            },
                            onDragEnd = { state.finish(move) },
                            onDragCancel = { state.finish(move) },
                        )
                    }
                val dragging = state.isDragging(k)
                Box(
                    Modifier
                        .zIndex(if (dragging) 1f else 0f)
                        .graphicsLayer { translationY = if (dragging) state.offset else 0f }
                        .onSizeChanged { state.heights[k] = it.height },
                ) { item(entry, index, handle, dragging) }
            }
        }
    }
}

/** Order on screen while dragging; kept after the drop until the list on [settle] reflects it. */
private class ReorderState<T : Any>(
    private val key: (T) -> Any,
) {
    var order by mutableStateOf<List<T>>(emptyList())
    var held by mutableStateOf<List<T>?>(null)
    var dragKey by mutableStateOf<Any?>(null)
    var start by mutableIntStateOf(-1)
    var offset by mutableFloatStateOf(0f)
    val heights = mutableStateMapOf<Any, Int>()

    fun shown(items: List<T>) = if (dragKey != null || (held != null && items == held)) order else items

    fun isDragging(k: Any) = k == dragKey

    fun settle(items: List<T>) {
        if (dragKey == null && items != held) held = null
    }

    fun start(
        items: List<T>,
        k: Any,
    ) {
        order = items
        held = items
        start = items.indexOfFirst { key(it) == k }
        dragKey = k
        offset = 0f
    }

    fun drag(
        k: Any,
        dy: Float,
        gap: Float,
    ) {
        val at = order.indexOfFirst { key(it) == k }
        val step = ReorderMath.step(at, offset + dy, order.map { heights[key(it)] ?: 0 }, gap)
        if (step.index != at) order = ReorderMath.moved(order, at, step.index)
        offset = step.offset
    }

    fun finish(onMove: (Int, Int) -> Unit) {
        val end = order.indexOfFirst { key(it) == dragKey }
        if (start >= 0 && end >= 0 && end != start) onMove(start, end) else held = null
        dragKey = null
        offset = 0f
    }
}

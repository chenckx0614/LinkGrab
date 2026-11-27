/*
 * 来源：NexioUI（https://github.com/HaoZai000/NexioUI，Apache-2.0，Copyright 2026 HaoZai000）。
 * 相对上游的改动：去掉了两个 OverlayDropdownDialog 重载（依赖未引入的对话框布局），
 * 以及因此不再用到的 import。其余原样。
 */
package com.haooz.nexioui.dropdown

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import com.haooz.softglass.backdrop.GlassBackdrop


/**
 * 单个 [DropdownEntry] 的弹层。
 *
 * @param entry 下拉条目组
 * @param show 是否显示
 * @param onDismiss 关闭回调
 * @param onDismissFinished 退场动画完成回调
 * @param maxHeight 最大高度
 * @param dropdownColors 下拉配色
 * @param renderInRootScaffold 是否在根容器中渲染；弹层始终使用窗口层以保证定位不被裁剪
 * @param collapseOnSelection 选中后是否收起
 * @param liquidGlassBackdrop 玻璃采样层
 * @param onFractionProgress 展开进度回调
 * @param collapseSize 收起态尺寸
 * @param collapseExtra 收起态尺寸补偿
 * @param collapseContent 收起态内容
 * @param dragSelectState 跟手滑选状态
 */
@Composable
fun OverlayDropdownPopup(
    entry: DropdownEntry,
    show: Boolean,
    onDismiss: () -> Unit,
    onDismissFinished: () -> Unit,
    maxHeight: Dp?,
    dropdownColors: DropdownColors,
    renderInRootScaffold: Boolean,
    collapseOnSelection: Boolean = true,
    liquidGlassBackdrop: GlassBackdrop? = null,
    onFractionProgress: ((Float) -> Unit)? = null,
    collapseSize: IntSize? = null,
    collapseExtra: DpSize = DpSize.Zero,
    collapseContent: (@Composable () -> Unit)? = null,
    dragSelectState: DropdownPanelDragSelectState? = null,
) {
    val entries = remember(entry) { listOf(entry) }
    OverlayDropdownPopup(
        entries = entries,
        show = show,
        onDismiss = onDismiss,
        onDismissFinished = onDismissFinished,
        maxHeight = maxHeight,
        dropdownColors = dropdownColors,
        renderInRootScaffold = renderInRootScaffold,
        collapseOnSelection = collapseOnSelection,
        liquidGlassBackdrop = liquidGlassBackdrop,
        onFractionProgress = onFractionProgress,
        collapseSize = collapseSize,
        collapseExtra = collapseExtra,
        collapseContent = collapseContent,
        dragSelectState = dragSelectState,
    )
}

/**
 * 多个 [DropdownEntry] 组的弹层。
 */
@Composable
fun OverlayDropdownPopup(
    entries: List<DropdownEntry>,
    show: Boolean,
    onDismiss: () -> Unit,
    onDismissFinished: () -> Unit,
    maxHeight: Dp?,
    dropdownColors: DropdownColors,
    renderInRootScaffold: Boolean,
    collapseOnSelection: Boolean = entries.size <= 1,
    liquidGlassBackdrop: GlassBackdrop? = null,
    onFractionProgress: ((Float) -> Unit)? = null,
    collapseSize: IntSize? = null,
    collapseExtra: DpSize = DpSize.Zero,
    collapseContent: (@Composable () -> Unit)? = null,
    dragSelectState: DropdownPanelDragSelectState? = null,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val currentEntries by rememberUpdatedState(entries)
    val currentCollapseOnSelection by rememberUpdatedState(collapseOnSelection)
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val currentHapticFeedback by rememberUpdatedState(hapticFeedback)
    val onItemClicked: (Int, Int) -> Unit = remember {
        { entryIdx, itemIdx ->
            currentHapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
            currentEntries.getOrNull(entryIdx)?.let { entry ->
                entry.items.getOrNull(itemIdx)?.onClick?.invoke()
            }
            if (currentCollapseOnSelection) {
                currentOnDismiss()
            }
        }
    }

    DropdownPopupLayout(
        show = show,
        maxHeight = maxHeight,
        liquidGlassBackdrop = liquidGlassBackdrop,
        onDismissRequest = onDismiss,
        onDismissFinished = onDismissFinished,
        onFractionProgress = onFractionProgress,
        collapseSize = collapseSize,
        collapseExtra = collapseExtra,
        collapseContent = collapseContent,
        dragSelectState = dragSelectState,
        renderInRootScaffold = renderInRootScaffold,
    ) {
        DropdownEntriesColumn(
            onFitsOnScreen = { fits -> dragSelectState?.fitsOnScreen = fits },
        ) {
            DropdownEntriesPopupContent(
                entries = entries,
                dropdownColors = dropdownColors,
                onItemClick = onItemClicked,
            )
        }
    }
}

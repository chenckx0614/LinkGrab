package com.linkgrab.app.ui.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.haooz.nexioui.dropdown.DropdownDefaults
import com.haooz.nexioui.dropdown.DropdownEntry
import com.haooz.nexioui.dropdown.DropdownItem
import com.haooz.nexioui.dropdown.OverlayDropdownPopup
import com.haooz.softglass.backdrop.GlassBackdrop

/** 触发钮随面板展开淡出的区间：面板长到 35% 时触发钮已经看不见。 */
private const val TriggerFadeRange = 0.35f

/**
 * 下拉菜单：触发区 + 从触发区尺寸长出来的玻璃面板。
 *
 * 只是 nexioui 那套机制的薄封装 —— 定位、展开形变、退场、点击外部关闭、返回键、
 * 四档材质的面板样式全部由库负责，这里只做两件事：
 * 1. 量出触发区尺寸，作为面板展开的起点（面板从按钮那么大长到列表那么大）；
 * 2. 展开过程中把触发钮淡出，避免和长大的面板叠成两层。
 *
 * 触发区必须是 [NexioMenu] 的第一个子节点：库取「父布局」当锚点，[NexioMenu] 自身
 * 的尺寸就是触发区尺寸，所以面板的位置、对齐方向都不需要手动算。
 *
 * @param show 是否展开
 * @param onDismiss 收起回调（点外部、返回键、选中条目都由库回调到这里）
 * @param items 菜单条目；`onClick` 只管做事，收起由库负责
 * @param backdrop 玻璃面板的采样层
 * @param maxHeight 面板内容最大高度
 * @param onFractionChange 展开进度回调（0f~1f），页面用它决定要不要继续录制玻璃采样层
 * @param fadeTrigger 展开时把触发区淡出。圆形按钮做触发区时要开（面板从圆长出来，
 *   不淡出会和长大的面板叠成两层）；整行做触发区时不要开（行应该留在原地让面板盖住它）
 * @param trigger 触发区内容
 */
@Composable
fun NexioMenu(
    show: Boolean,
    onDismiss: () -> Unit,
    items: List<DropdownItem>,
    backdrop: GlassBackdrop?,
    modifier: Modifier = Modifier,
    maxHeight: Dp? = null,
    onFractionChange: ((Float) -> Unit)? = null,
    fadeTrigger: Boolean = false,
    trigger: @Composable () -> Unit,
) {
    var triggerSize by remember { mutableStateOf(IntSize.Zero) }
    var fraction by remember { mutableFloatStateOf(0f) }
    val entry = remember(items) { DropdownEntry(items) }

    Box(
        modifier = modifier.onGloballyPositioned {
            if (it.size != triggerSize) triggerSize = it.size
        },
    ) {
        Box(
            Modifier.graphicsLayer {
                alpha = if (!fadeTrigger || fraction <= 0f) {
                    1f
                } else {
                    (1f - fraction / TriggerFadeRange).coerceIn(0f, 1f)
                }
            },
        ) {
            trigger()
        }
        OverlayDropdownPopup(
            entry = entry,
            show = show,
            onDismiss = onDismiss,
            onDismissFinished = {},
            maxHeight = maxHeight,
            // 条目不画自己的底色：面板本身就是那块玻璃，条目再垫一层白会把面板切成一条条
            dropdownColors = DropdownDefaults.dropdownColors(
                containerColor = Color.Transparent,
                selectedContainerColor = Color.Transparent,
            ),
            renderInRootScaffold = true,
            liquidGlassBackdrop = backdrop,
            onFractionProgress = {
                fraction = it
                onFractionChange?.invoke(it)
            },
            collapseSize = triggerSize.takeIf { it.width > 0 && it.height > 0 },
        )
    }
}

/** 菜单条目左侧的小图标：20dp 图形 + 10dp 间距，与库的条目内边距对齐。 */
@Composable
fun MenuIcon(icon: ImageVector, tint: Color) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier
            .padding(end = 10.dp)
            .size(20.dp),
    )
}

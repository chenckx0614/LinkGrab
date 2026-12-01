package com.linkgrab.app.ui.glass

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.haooz.nexioui.dropdown.DropdownDefaults
import com.haooz.nexioui.dropdown.DropdownEntry
import com.haooz.nexioui.dropdown.DropdownItem
import com.haooz.nexioui.dropdown.OverlayDropdownPopup
import com.haooz.softglass.backdrop.GlassBackdrop
import com.linkgrab.app.ui.theme.LocalCourseTableStyle

/** 触发钮随面板展开淡出的区间：面板长到 35% 时触发钮已经看不见。 */
private const val TriggerFadeRange = 0.35f

/**
 * 行式下拉收起态胶囊的默认额外补偿：收起态尺寸 = 「当前值 + 箭头」实测宽高 + 此补偿，
 * 仅加在 lerp 起点（展开态终点仍是面板自然尺寸）。
 */
private val CollapseExtra = DpSize(14.dp, 10.dp)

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

/**
 * 行式下拉：面板从「行尾的当前值 + 箭头」原位长出来（课程表同款机制）。
 *
 * 行尾内容渲染两份、尺寸完全一致：
 * 1. 行里那份（[row] 收到的 slot）：弹窗外静态显示；展开两帧后**硬切**隐藏——不要过渡，
 *    展开瞬间消失、退场动画跑完瞬间出现，中间没有半透明状态，否则和弹窗里那份叠成重影。
 *    节点保持渲染、只用 alpha=0：那层 Row 挂了 onSizeChanged 上报 collapseSize，
 *    摘掉节点的话弹窗就不知道从哪长出来了。
 * 2. 弹窗收起态那份（collapseContent）：装在玻璃盒里，随面板长大淡出。
 *
 * 玻璃盒从行尾内容的实测尺寸（外加 [CollapseExtra] 补偿）长到面板自然尺寸；
 * 弹窗的锚点是行尾那个 Row，所以面板右缘对齐行尾、从行尾往下展开。
 *
 * 两帧延迟的原因：第一帧让弹窗画出收起态，第二帧确保它已经上屏，否则中间会空一帧
 * （两份内容都不在屏上）。
 *
 * @param trailing 行尾的「当前值 + 箭头」内容，两份共用
 * @param row 整行内容，参数是行尾 slot（内部已带测量与隐藏逻辑），调用方塞进行尾即可
 */
@Composable
fun NexioRowMenu(
    show: Boolean,
    onDismiss: () -> Unit,
    items: List<DropdownItem>,
    backdrop: GlassBackdrop?,
    modifier: Modifier = Modifier,
    maxHeight: Dp? = null,
    onFractionChange: ((Float) -> Unit)? = null,
    trailing: @Composable () -> Unit,
    row: @Composable (@Composable () -> Unit) -> Unit,
) {
    var triggerSize by remember { mutableStateOf(IntSize.Zero) }
    val entry = remember(items) { DropdownEntry(items) }
    // 行里那份只在「彻底退场」后显示：判据不能用 fraction——退场 spring 阻尼 0.85 会
    // 过冲到负值并在 0 附近振荡，拿阈值判断会在振荡途中误判结束 → 内容提前冒出来。
    // onDismissFinished 是库在所有退场动画结束、snapTo(0) 之后才发的信号。
    var popupFullyDismissed by remember { mutableStateOf(true) }

    LaunchedEffect(show) {
        if (show) {
            repeat(2) { withFrameNanos { } }
            popupFullyDismissed = false
        }
    }

    // 行尾触发内容：**必须**用同一个 composable 渲染两份（行里那份 + 弹窗收起态那份），
    // 尺寸才会完全一致。课程表就是把「文字 + 箭头」做成一个 RowScope 扩展两处共用。
    // 之前行里那份带 spacedBy、弹窗那份是裸 trailing()，箭头紧贴文字，两份宽度不同 ——
    // 面板缩回小胶囊时收起态那份的箭头落点和行里那份对不上，看着就是小箭头错位。
    val trailingContent: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                if (LocalCourseTableStyle.current) 16.dp else 12.dp
            ),
        ) {
            trailing()
        }
    }

    Box(modifier) {
        row {
            // 行尾：测量收起态尺寸 + 硬切显示；弹窗放在同一布局节点里，锚点即此处。
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.onSizeChanged { triggerSize = it },
            ) {
                Box(Modifier.graphicsLayer { alpha = if (popupFullyDismissed) 1f else 0f }) {
                    trailingContent()
                }
                OverlayDropdownPopup(
                    entry = entry,
                    show = show,
                    onDismiss = onDismiss,
                    onDismissFinished = { popupFullyDismissed = true },
                    maxHeight = maxHeight,
                    // 条目不画自己的底色：面板本身就是那块玻璃，条目再垫一层白会把面板切成一条条
                    dropdownColors = DropdownDefaults.dropdownColors(
                        containerColor = Color.Transparent,
                        selectedContainerColor = Color.Transparent,
                    ),
                    renderInRootScaffold = true,
                    liquidGlassBackdrop = backdrop,
                    onFractionProgress = { onFractionChange?.invoke(it) },
                    collapseSize = triggerSize.takeIf { it.width > 0 && it.height > 0 },
                    collapseExtra = CollapseExtra,
                    collapseContent = trailingContent,
                )
            }
        }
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

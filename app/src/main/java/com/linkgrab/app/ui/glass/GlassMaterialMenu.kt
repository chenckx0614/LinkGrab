package com.linkgrab.app.ui.glass

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.softglass.backdrop.GlassBackdrop
import com.linkgrab.app.ui.theme.IOS26IconSize
import com.linkgrab.app.ui.theme.LocalPageListState
import com.linkgrab.app.ui.theme.iosBlue
import kotlinx.coroutines.flow.drop
import kotlin.math.roundToInt

/** 材质档位的展示名，顺序即下拉菜单里的顺序。 */
fun materialEntries(): List<Pair<GlassMaterialLevel, String>> = listOf(
    GlassMaterialLevel.SOFT to "柔光玻璃",
    GlassMaterialLevel.LIQUID to "液态玻璃",
    GlassMaterialLevel.FROSTED to "清透磨砂",
    GlassMaterialLevel.NONE to "无材质",
)

/** 档位展示名；设置还没读出来（null）时按默认的柔光档显示。 */
fun materialLabel(level: GlassMaterialLevel?): String =
    materialEntries().firstOrNull { it.first == (level ?: GlassMaterialLevel.SOFT) }?.second ?: "柔光玻璃"

// [LiquidGlassDropdownMenu] 根部为投影预留的内缩，以及收起态圆钮直径（起点尺寸）
private val TriggerDiameter = 42.dp

/**
 * 设置行上的材质下拉：和右上角「更多」是同一个控件（[LiquidGlassDropdownMenu]），
 * 玻璃面板从触发行的位置长出来，展开后可跟手滑动选档。
 *
 * 放在 [com.linkgrab.app.ui.theme.IOS26StickyPage] 的 overlay 里，[anchor] 是触发行在根坐标里的矩形：
 * 面板右缘对齐行的右缘，顶边落在行的中线上、向下展开。
 * 收起态完全透明（行上仍显示当前档位和箭头，点击由行自己处理），
 * 所以菜单只在展开中或退出动画没跑完时参与组合。
 * 展开期间页面其余部分被一层透明遮罩接住：点外面、按返回、列表一滚都收起。
 */
@Composable
fun BoxScope.GlassMaterialMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    backdrop: GlassBackdrop,
    anchor: Rect?,
    selected: GlassMaterialLevel,
    onSelect: (GlassMaterialLevel) -> Unit,
) {
    // 收起后透明遮罩和返回拦截立刻撤掉；面板还要留在组合里跑完退出动画
    if (expanded) {
        BackHandler { onDismiss() }
        val listState = LocalPageListState.current
        LaunchedEffect(listState) {
            if (listState != null) {
                snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
                    .drop(1)
                    .collect { onDismiss() }
            }
        }

        Box(
            Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onDismiss() },
        )
    }

    if (anchor == null) return
    val fraction = remember { Animatable(0f) }
    // 退出动画期间（fraction 还没回到 0）保持组合，动画跑完才摘掉
    if (!expanded && fraction.value <= 0.0001f) return
    val density = LocalDensity.current
    val menuLeft = with(density) {
        (anchor.right - (TriggerDiameter + LiquidGlassDropdownShadowPadding).toPx()).roundToInt()
    }
    val menuTop = with(density) {
        (anchor.center.y - (TriggerDiameter / 2 + LiquidGlassDropdownShadowPadding).toPx()).roundToInt()
    }
    LiquidGlassDropdownMenu(
        show = expanded,
        backdrop = backdrop,
        onDismiss = onDismiss,
        fraction = fraction,
        materialAlpha = 0f,
        modifier = Modifier
            .align(Alignment.TopStart)
            .offset { IntOffset(menuLeft, menuTop) },
    ) {
        materialEntries().forEach { (level, label) ->
            val isSelected = level == selected
            LiquidGlassDropdownMenuItem(
                text = label,
                onClick = {
                    onDismiss()
                    onSelect(level)
                },
                icon = {
                    // 未选中的项留一个等宽占位，文字才对得齐
                    if (isSelected) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "当前选中",
                            tint = iosBlue(),
                            modifier = Modifier.size(IOS26IconSize.MenuItem),
                        )
                    } else {
                        Box(Modifier.size(IOS26IconSize.MenuItem))
                    }
                },
            )
        }
    }
}

package com.linkgrab.app.ui.glass

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.softglass.backdrop.GlassBackdrop
import com.haooz.softglass.glass.TokenTone
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import com.linkgrab.app.ui.theme.IOS26IconSize
import com.linkgrab.app.ui.theme.LocalPageListState
import com.linkgrab.app.ui.theme.isInDarkTheme
import com.linkgrab.app.ui.theme.iosBlue
import com.linkgrab.app.ui.theme.iosLabel
import kotlinx.coroutines.flow.first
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

/** 下拉菜单里的一项。 */
data class GlassSelectItem(
    val text: String,
    val selected: Boolean,
    val onClick: () -> Unit,
)

private val SelectMenuWidth = 200.dp
private val SelectMenuCorner = 22.dp

/**
 * 锚定在某一行下方的玻璃下拉菜单（与右上角「更多」菜单同一套玻璃材质）。
 *
 * 放在 [com.linkgrab.app.ui.theme.IOS26StickyPage] 的 overlay 里，拿到页面的采样层，
 * 面板底下透出的是真正被模糊的页面内容。[anchor] 是触发行在窗口里的矩形，
 * 面板的右缘与它对齐、顶边贴它的底边；下方放不下时翻到行的上方。
 *
 * 收起时机：选中一项、点空白处、返回键、列表一滚动。
 */
@Composable
fun BoxScope.GlassSelectMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    backdrop: GlassBackdrop,
    anchor: Rect?,
    items: List<GlassSelectItem>,
) {
    val density = LocalDensity.current
    val progress = remember { Animatable(0f) }
    LaunchedEffect(expanded) {
        progress.animateTo(
            if (expanded) 1f else 0f,
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 620f, visibilityThreshold = 0.01f),
        )
    }
    // 展开过才保留到动画收尾，首帧未展开不挂载
    val mounted = expanded || progress.value > 0.01f
    if (!mounted) return

    BackHandler(enabled = expanded) { onDismiss() }
    val listState = LocalPageListState.current
    LaunchedEffect(expanded) {
        val state = listState ?: return@LaunchedEffect
        if (!expanded) return@LaunchedEffect
        val start = state.firstVisibleItemIndex to state.firstVisibleItemScrollOffset
        snapshotFlow { state.firstVisibleItemIndex to state.firstVisibleItemScrollOffset }.first { it != start }
        onDismiss()
    }

    var overlayOrigin by remember { mutableStateOf<Offset?>(null) }
    var overlayHeight by remember { mutableIntStateOf(0) }
    var menuHeight by remember { mutableIntStateOf(0) }
    val menuWidth = with(density) { SelectMenuWidth.roundToPx() }
    val minLeft = with(density) { 8.dp.roundToPx() }
    val origin = overlayOrigin
    val left = if (origin != null && anchor != null) {
        (anchor.right - menuWidth - origin.x).roundToInt().coerceAtLeast(minLeft)
    } else {
        minLeft
    }
    val top = if (origin != null && anchor != null) {
        val below = (anchor.bottom - origin.y).roundToInt()
        if (menuHeight > 0 && below + menuHeight > overlayHeight) {
            (anchor.top - origin.y).roundToInt() - menuHeight
        } else {
            below
        }
    } else {
        0
    }

    val style = rememberGlassStyle(tone = TokenTone)
    val blurPx = rememberGlassBlurPx(GlassSize.Panel)
    // 展开成大面板后底色要比收起态的圆钮透：实色底会把采样出的页面内容盖住
    val fallback = if (isInDarkTheme()) Color(0xFF242424).copy(alpha = 0.44f)
    else Color(0xFFFAFAFA).copy(alpha = 0.32f)

    // 透明遮罩：点空白处收起
    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned {
                overlayOrigin = it.positionInWindow()
                overlayHeight = it.size.height
            }
            .clickable(interactionSource = null, indication = null, onClick = onDismiss),
    ) {
        Column(
            modifier = Modifier
                .offset { IntOffset(left, top) }
                .width(SelectMenuWidth)
                .onSizeChanged { menuHeight = it.height }
                .graphicsLayer {
                    val p = progress.value
                    alpha = p
                    scaleX = lerp(0.92f, 1f, p)
                    scaleY = lerp(0.92f, 1f, p)
                    // 从触发行的右上角长出来
                    transformOrigin = TransformOrigin(1f, 0f)
                }
                .softGlass(
                    backdrop = backdrop,
                    shape = { ContinuousRoundedRectangle(SelectMenuCorner) },
                    style = style,
                    fallback = fallback,
                    blur = blurPx,
                )
                .padding(vertical = 8.dp),
        ) {
            items.forEach { item ->
                GlassSelectRow(item = item, onDismiss = onDismiss)
            }
        }
    }
}

@Composable
private fun GlassSelectRow(item: GlassSelectItem, onDismiss: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 680f),
        label = "selectRowScale",
    )
    val accent = iosBlue()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(ContinuousRoundedRectangle(15.dp))
            .background(if (item.selected) accent.copy(alpha = 0.10f) else Color.Transparent)
            .clickable(
                interactionSource = source,
                indication = null,
                role = Role.RadioButton,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                item.onClick()
                onDismiss()
            }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = item.text,
            color = if (item.selected) accent else iosLabel(),
            fontSize = 15.sp,
            fontWeight = if (item.selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        if (item.selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(IOS26IconSize.Inline),
            )
        }
    }
}

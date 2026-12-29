package com.linkgrab.app.ui.glass

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.haooz.nexioui.bottombar.BottomBar
import com.haooz.nexioui.bottombar.BottomBarAction
import com.haooz.nexioui.bottombar.BottomBarDefaults
import com.haooz.nexioui.bottombar.BottomBarItem
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.softglass.LocalGlassMaterialLevel
import com.haooz.softglass.backdrop.GlassBackdrop

/** 与 NexioUI / 课程表完全一致的底栏尺寸：每格占屏 0.21（2 格 = 42%）+ 10dp 间距 + 56dp 圆形设置钮。 */
private const val TAB_WIDTH_FRACTION = BottomBarDefaults.TabWidthFraction
private val ACTION_GAP = BottomBarDefaults.ActionGap
private val BAR_HEIGHT = BottomBarDefaults.Height

private val tabs = listOf(
    BottomBarItem(Icons.Default.Home, "首页"),
    BottomBarItem(Icons.Default.Build, "工具箱"),
)

/**
 * 主界面底栏：左侧 2 页签胶囊（首页 / 工具箱）+ 右侧独立圆形「设置」按钮。
 *
 * 按材质档位分流：
 * - **液态档**：[LiquidGlassBottomTabs] + [LiquidGlassCircleActionButton]；
 * - **其余档位**（柔光 / 清透磨砂 / 无材质）：nexioui 的 [BottomBar]（自带独立右侧圆钮）。
 *
 * 右侧圆形设置钮通过 [onSettingsBoundsChanged] 上报窗口坐标，供设置二级页做一镜到底展开与收回。
 */
@Composable
fun LinkGrabBottomBar(
    selectedTabIndex: () -> Int,
    onTabSelected: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onSettingsBoundsChanged: (Rect) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    hideSettingsButton: Boolean = false,
) {
    val index = selectedTabIndex().coerceIn(0, tabs.lastIndex)
    if (LocalGlassMaterialLevel.current == GlassMaterialLevel.LIQUID) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .height(BAR_HEIGHT),
            contentAlignment = Alignment.Center,
        ) {
            val pillWidth = maxWidth * TAB_WIDTH_FRACTION * tabs.size
            Row(verticalAlignment = Alignment.CenterVertically) {
                LiquidGlassBottomTabs(
                    selectedTabIndex = { index },
                    onTabSelected = onTabSelected,
                    backdrop = backdrop,
                    tabsCount = tabs.size,
                    containerHeight = BAR_HEIGHT,
                    modifier = Modifier.width(pillWidth),
                ) {
                    LiquidGlassBottomTab(Icons.Default.Home, "首页")
                    LiquidGlassBottomTab(Icons.Default.Build, "工具箱")
                }
                Spacer(Modifier.width(ACTION_GAP))
                LiquidGlassCircleActionButton(
                    icon = Icons.Default.Settings,
                    contentDescription = "设置",
                    backdrop = backdrop,
                    onClick = onOpenSettings,
                    size = BAR_HEIGHT,
                    modifier = Modifier
                        .graphicsLayer { alpha = if (hideSettingsButton) 0f else 1f }
                        .onGloballyPositioned {
                            onSettingsBoundsChanged(it.boundsInWindow())
                        },
                )
            }
        }
    } else {
        BottomBar(
            items = tabs,
            selectedIndex = index,
            onSelect = onTabSelected,
            backdrop = backdrop,
            modifier = modifier,
            height = BAR_HEIGHT,
            action = BottomBarAction(
                icon = Icons.Default.Settings,
                contentDescription = "设置",
                onClick = onOpenSettings,
            ),
            onActionBoundsChanged = onSettingsBoundsChanged,
            hideAction = hideSettingsButton,
            actionGap = ACTION_GAP,
            tabWidthFraction = TAB_WIDTH_FRACTION,
        )
    }
}

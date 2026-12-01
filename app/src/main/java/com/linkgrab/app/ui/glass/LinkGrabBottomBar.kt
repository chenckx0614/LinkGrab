package com.linkgrab.app.ui.glass

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.haooz.nexioui.bottombar.BottomBar
import com.haooz.nexioui.bottombar.BottomBarItem
import com.haooz.softglass.GlassMaterialLevel
import com.haooz.softglass.LocalGlassMaterialLevel
import com.haooz.softglass.backdrop.GlassBackdrop

/** 单个页签占屏宽的比例，与 nexioui [BottomBar] 的 `tabWidthFraction` 保持一致。 */
private const val TAB_WIDTH_FRACTION = 0.21f

private val tabs = listOf(
    BottomBarItem(Icons.Default.Home, "首页"),
    BottomBarItem(Icons.Default.Person, "我的"),
    BottomBarItem(Icons.Default.Build, "工具箱"),
)

/**
 * 主界面底栏，按材质档位分流：
 *
 * - **液态档**：3.1.0 那版液态玻璃底栏（[LiquidGlassBottomTabs]）——玻璃胶囊 + 染色捕获层
 *   + 采样双 backdrop 的折射滑块，按压/拖动时滑块带色散和 squash & stretch；
 * - **其余档位**（柔光 / 清透磨砂 / 无材质）：nexioui 的 [BottomBar]，选中只是滑块到位，图标颜色不变。
 *
 * 两套底栏的页签、选中值和回调完全一致，切档当场换外观，不用重启。
 */
@Composable
fun LinkGrabBottomBar(
    selectedTabIndex: () -> Int,
    onTabSelected: (Int) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
) {
    val index = selectedTabIndex().coerceIn(0, tabs.lastIndex)
    if (LocalGlassMaterialLevel.current == GlassMaterialLevel.LIQUID) {
        LiquidGlassBottomTabs(
            selectedTabIndex = { index },
            onTabSelected = onTabSelected,
            backdrop = backdrop,
            tabsCount = tabs.size,
            // 悬浮胶囊按「每格占屏 0.21」取宽（与 nexioui BottomBar 同一个密度），
            // 不铺满：3 格 = 屏宽 63%，居中悬浮。通栏那种长度看着不像 iOS 的底栏。
            modifier = modifier.fillMaxWidth(TAB_WIDTH_FRACTION * tabs.size),
        ) {
            LiquidGlassBottomTab(Icons.Default.Home, "首页")
            LiquidGlassBottomTab(Icons.Default.Person, "我的")
            LiquidGlassBottomTab(Icons.Default.Build, "工具箱")
        }
    } else {
        BottomBar(
            items = tabs,
            selectedIndex = index,
            onSelect = onTabSelected,
            backdrop = backdrop,
            modifier = modifier,
        )
    }
}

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
 * - **液态档**：用回 3.4.12 之前那一版 iOS 悬浮胶囊（[IosLiquidBottomTabs]）——整条通栏玻璃胶囊，
 *   选中项靠「强调色捕获层 + 玻璃滑块」变成实色，按压时滑块会跟手拉伸；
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
        IosLiquidBottomTabs(
            selectedTabIndex = { index },
            onTabSelected = onTabSelected,
            backdrop = backdrop,
            tabsCount = tabs.size,
            // 悬浮胶囊按「每格占屏 0.21」取宽（与 nexioui BottomBar 同一个密度），
            // 不铺满：3 格 = 屏宽 63%，居中悬浮。通栏那种长度看着不像 iOS 的底栏。
            modifier = modifier.fillMaxWidth(TAB_WIDTH_FRACTION * tabs.size),
        ) {
            IosLiquidBottomTab(Icons.Default.Home, "首页", index = 0)
            IosLiquidBottomTab(Icons.Default.Person, "我的", index = 1)
            IosLiquidBottomTab(Icons.Default.Build, "工具箱", index = 2)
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

package com.linkgrab.app.ui.glass

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.haooz.nexioui.bottombar.BottomBar
import com.haooz.nexioui.bottombar.BottomBarItem
import com.haooz.softglass.backdrop.GlassBackdrop

/**
 * 主界面底栏：nexioui 的 `BottomBar` 原样（页签胶囊 + 滑块，点按切换、拖动跟手、松手吸附、快甩翻页）。
 * 玻璃样式随材质档位走：柔光 / 液态 / 清透磨砂 / 无材质，档位由 [com.linkgrab.app.ui.theme.LinkGrabTheme]
 * 同步进 nexioui 的全局材质配置，这里不用管。
 *
 * 胶囊在组件内部自己水平居中，[modifier] 只负责底部留白。
 */
@Composable
fun LinkGrabBottomBar(
    selectedTabIndex: () -> Int,
    onTabSelected: (Int) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
) {
    val tabs = listOf(
        BottomBarItem(Icons.Default.Home, "首页"),
        BottomBarItem(Icons.Default.Person, "我的"),
        BottomBarItem(Icons.Default.Build, "工具箱"),
    )
    BottomBar(
        items = tabs,
        selectedIndex = selectedTabIndex().coerceIn(0, tabs.lastIndex),
        onSelect = onTabSelected,
        backdrop = backdrop,
        modifier = modifier,
    )
}

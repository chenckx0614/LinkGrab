package com.linkgrab.app.ui.glass

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.haooz.nexioui.dropdown.DropdownItem
import com.haooz.softglass.GlassMaterialLevel
import com.linkgrab.app.ui.theme.LocalPageBackdrop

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

/**
 * 设置行上的材质下拉：玻璃面板从行尾的「当前档位 + 箭头」原位长出来，当前档位打勾。
 * 展开机制见 [NexioRowMenu]。
 *
 * @param expanded 是否展开
 * @param onExpandedChange 展开状态变化
 * @param selected 当前档位
 * @param onSelect 选中档位（收起由库负责）
 * @param onFractionChange 展开进度回调，页面据此决定要不要继续录制玻璃采样层
 * @param trailing 行尾内容：当前档位名 + 上下箭头
 * @param row 整行内容，参数是行尾 slot，调用方塞进列表行的内容 lambda
 */
@Composable
fun MaterialMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    selected: GlassMaterialLevel,
    onSelect: (GlassMaterialLevel) -> Unit,
    modifier: Modifier = Modifier,
    onFractionChange: (Float) -> Unit = {},
    trailing: @Composable () -> Unit,
    row: @Composable (@Composable () -> Unit) -> Unit,
) {
    NexioRowMenu(
        show = expanded,
        onDismiss = { onExpandedChange(false) },
        items = materialEntries().map { (level, label) ->
            DropdownItem(
                text = label,
                selected = level == selected,
                onClick = { onSelect(level) },
            )
        },
        backdrop = LocalPageBackdrop.current,
        modifier = modifier,
        onFractionChange = onFractionChange,
        trailing = trailing,
        row = row,
    )
}

package com.linkgrab.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linkgrab.app.ui.glass.GlassDialogButton
import com.linkgrab.app.ui.glass.IOS26GlassDialog
import com.linkgrab.app.ui.theme.iosSecondaryLabel

/**
 * 实况保存方式弹窗：统一采用课程表同款 [IOS26GlassDialog]（OverlayDialog 原生标题摘要 +
 * NexioUI FlatTextButton G2 圆角按钮）。
 */
@Composable
internal fun LivePhotoSaveDialog(
    show: Boolean,
    count: Int,
    onDismiss: () -> Unit,
    onSave: (Boolean) -> Unit,
) {
    IOS26GlassDialog(
        show = show,
        title = "保存 $count 张实况照片",
        summary = "合成实况可在支持动态照片的相册中直接播放；若需保留原始图片与独立视频，可选择分开保存。",
        onDismissRequest = onDismiss,
    ) {
        Text(
            text = "合成实况会将封面转为高质量 JPEG（超大图片自动缩至 1600 万像素）。",
            fontSize = 12.5.sp,
            color = iosSecondaryLabel().copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
            lineHeight = 18.sp,
        )
        Spacer(Modifier.height(18.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GlassDialogButton(
                text = "保存为实况照片",
                onClick = { onSave(true) },
                primary = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GlassDialogButton(
                    text = "取消",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                GlassDialogButton(
                    text = "分开保存",
                    onClick = { onSave(false) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

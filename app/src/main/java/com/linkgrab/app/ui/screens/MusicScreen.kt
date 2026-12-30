package com.linkgrab.app.ui.screens

import com.haooz.softglass.shape.ContinuousRoundedRectangle
import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.haooz.softglass.backdrop.backdrops.layerBackdrop
import com.haooz.softglass.backdrop.backdrops.rememberLayerBackdrop
import com.linkgrab.app.data.api.MusicParser
import com.linkgrab.app.data.model.MusicResult
import com.linkgrab.app.ui.theme.IOS26BlurHeader
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.extended.Music
import com.linkgrab.app.ui.theme.IOS26Button
import com.linkgrab.app.ui.theme.pageHeaderHeight
import com.linkgrab.app.ui.theme.pageHeaderScrollThresholdPx
import com.linkgrab.app.ui.theme.IOS26IconCapsule
import com.linkgrab.app.ui.theme.IOS26Panel
import com.linkgrab.app.ui.theme.IOS27CircularProgressIndicator
import com.linkgrab.app.ui.theme.IOS27TextField
import com.linkgrab.app.ui.theme.iosBackground
import com.linkgrab.app.ui.theme.iosBlue
import com.linkgrab.app.ui.theme.iosError
import com.linkgrab.app.ui.theme.iosLabel
import com.linkgrab.app.ui.theme.iosSecondaryLabel
import com.linkgrab.app.ui.theme.iosSeparator
import com.linkgrab.app.ui.theme.iosTertiaryBackground
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

private val qualityOptions = listOf(
    "128k" to "标准",
    "320k" to "高品",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val parser = remember { MusicParser() }

    var input by remember { mutableStateOf("") }
    var parsing by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<MusicResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var quality by remember { mutableStateOf("128k") }
    var downloading by remember { mutableStateOf(false) }

    fun doParse() {
        if (input.isBlank() || parsing) return
        parsing = true
        error = null
        result = null
        CoroutineScope(Dispatchers.Main).launch {
            val r = parser.parse(input)
            r.onSuccess {
                result = it
                // 按解析结果自动选中可用音质，避免网易云/QQ 音乐默认卡在无地址的档位
                quality = if (it.playUrl320k != null) "320k" else "128k"
            }
                .onFailure { error = it.message ?: "解析失败" }
            parsing = false
        }
    }

    val headerBackdrop = rememberLayerBackdrop()
    val scrollState = rememberScrollState()
    val headerScrolled = scrollState.value >
        pageHeaderScrollThresholdPx()
    val headerLayerActive = com.linkgrab.app.ui.glass.glassRecordingActive() &&
        com.linkgrab.app.ui.theme.rememberBackdropLayerActive(headerScrolled)
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = iosBackground(),
    ) { _ ->
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .then(if (headerLayerActive) Modifier.layerBackdrop(headerBackdrop) else Modifier)
                    .background(iosBackground()),
            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(top = topInset + pageHeaderHeight())
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(20.dp))
                IOS26IconCapsule(NexioIcons.Music, iosBlue())
                Spacer(Modifier.height(20.dp))
                Text(
                    "音乐解析下载",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = iosLabel(),
                    letterSpacing = (-0.4).sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "粘贴酷我 / 网易云 / QQ 音乐的分享链接",
                    color = iosSecondaryLabel(),
                    fontSize = 14.sp,
                )
                Spacer(Modifier.height(28.dp))

                // ---- 输入面板 ----
                IOS26Panel(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    IOS27TextField(
                        value = input,
                        onValueChange = { input = it },
                        label = "音乐分享链接",
                        placeholder = "https://kuwo.cn/…  /  music.163.com/…  /  y.qq.com/…",
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        singleLine = false,
                    )
                    if (error != null) {
                        Text(
                            error.orEmpty(),
                            color = iosError(),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    IOS26Button(
                        text = if (parsing) "解析中…" else "解析",
                        onClick = { doParse() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // ---- 结果面板 ----
                result?.let { music ->
                    Spacer(Modifier.height(20.dp))
                    IOS26Panel(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (music.coverUrl != null) {
                                AsyncImage(
                                    model = music.coverUrl,
                                    contentDescription = music.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(ContinuousRoundedRectangle(14.dp))
                                        .background(iosTertiaryBackground()),
                                )
                            } else {
                                Box(
                                    Modifier
                                        .size(64.dp)
                                        .clip(ContinuousRoundedRectangle(14.dp))
                                        .background(iosBlue().copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    androidx.compose.material3.Icon(
                                        NexioIcons.Music,
                                        contentDescription = null,
                                        tint = iosBlue(),
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    music.title.ifEmpty { "未知歌曲" },
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = iosLabel(),
                                )
                                Text(
                                    music.artist.ifEmpty { "未知歌手" },
                                    fontSize = 14.sp,
                                    color = iosSecondaryLabel(),
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                        }

                        // 音质选择：只展示真正有直链的档位。
                        val available = qualityOptions.filter { (q, _) ->
                            if (q == "128k") music.playUrl128k != null else music.playUrl320k != null
                        }
                        if (available.size > 1) {
                            Spacer(Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                available.forEach { (q, label) ->
                                    QualityChip(
                                        label = "$label $q",
                                        selected = quality == q,
                                        onClick = { quality = q },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        // 歌词。
                        if (music.lyric.isNotEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "歌词",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = iosSecondaryLabel(),
                            )
                            Spacer(Modifier.height(6.dp))
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 220.dp)
                                    .clip(ContinuousRoundedRectangle(12.dp))
                                    .background(iosTertiaryBackground().copy(alpha = 0.5f))
                                    .verticalScroll(rememberScrollState())
                                    .padding(12.dp),
                            ) {
                                Text(
                                    music.lyric,
                                    fontSize = 13.sp,
                                    color = iosLabel().copy(alpha = 0.85f),
                                    lineHeight = 20.sp,
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        IOS26Button(
                            text = when {
                                downloading -> "下载中…"
                                else -> "下载 $quality"
                            },
                            onClick = {
                                val url = if (quality == "320k") {
                                    music.playUrl320k ?: music.playUrl128k
                                } else {
                                    music.playUrl128k ?: music.playUrl320k
                                }
                                if (url != null && !downloading) {
                                    downloading = true
                                    CoroutineScope(Dispatchers.IO).launch {
                                        try {
                                            downloadMusic(context, url, music)
                                            withContext(Dispatchers.Main) {
                                                downloading = false
                                                Toast.makeText(
                                                    context,
                                                    "已保存到音乐库",
                                                    Toast.LENGTH_SHORT,
                                                ).show()
                                            }
                                        } catch (e: Exception) {
                                            withContext(Dispatchers.Main) {
                                                downloading = false
                                                Toast.makeText(
                                                    context,
                                                    "下载失败：${e.message}",
                                                    Toast.LENGTH_SHORT,
                                                ).show()
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))
                Text(
                    "支持酷我、网易云、QQ 音乐的单曲链接：在对应 App 里「分享 → 复制链接」，" +
                        "再粘贴到上面。VIP / 数字专辑歌曲接口不给直链，会提示需要会员。",
                    color = iosSecondaryLabel(),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                Spacer(Modifier.height(40.dp))
            }
            }

            IOS26BlurHeader(
                title = "音乐解析下载",
                backdrop = headerBackdrop,
                scrolled = headerScrolled,
                modifier = Modifier.align(Alignment.TopCenter),
                onBack = onBack,
            )
        }
    }
}

@Composable
private fun QualityChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background by androidx.compose.animation.animateColorAsState(
        if (selected) iosBlue() else iosTertiaryBackground(),
        animationSpec = androidx.compose.animation.core.tween(180),
        label = "qualityChipBg",
    )
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .clip(ContinuousRoundedRectangle(12.dp))
            .background(background)
            .border(
                width = 0.5.dp,
                color = if (selected) iosBlue() else iosSeparator().copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
            )
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                onClick()
            }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = if (selected) Color.White else iosLabel(),
        )
    }
}

/** 用 OkHttp 把直链下载下来，写入系统音乐库（Music/LinkGrab）。 */
private suspend fun downloadMusic(
    context: Context,
    url: String,
    music: MusicResult,
) = withContext(Dispatchers.IO) {
    val client = com.linkgrab.app.data.api.SharedHttp.newClient {
        connectTimeout(20, TimeUnit.SECONDS)
        readTimeout(60, TimeUnit.SECONDS)
    }
    val request = Request.Builder()
        .url(com.linkgrab.app.data.model.MediaResult.secureUrl(url))
        .header(
            "User-Agent",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/120.0 Safari/537.36",
        )
        .header("Range", "bytes=0-")
        .build()

    val safeName = buildString {
        if (music.artist.isNotEmpty()) append(music.artist).append(" - ")
        append(music.title.ifEmpty { "music_${music.rid}" })
    }.replace(Regex("""[\\/:*?"<>|]"""), "_")

    val contentValues = ContentValues().apply {
        put(MediaStore.Audio.Media.DISPLAY_NAME, "$safeName.mp3")
        put(MediaStore.Audio.Media.MIME_TYPE, "audio/mpeg")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Audio.Media.RELATIVE_PATH, Environment.DIRECTORY_MUSIC + "/LinkGrab")
            put(MediaStore.Audio.Media.IS_PENDING, 1)
        }
    }
    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, contentValues)
        ?: throw Exception("无法创建文件")

    try {
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw Exception("下载失败（HTTP ${resp.code}）")
            }
            val body = resp.body ?: throw Exception("空响应")
            resolver.openOutputStream(uri)?.use { out ->
                body.byteStream().use { input -> input.copyTo(out) }
            } ?: throw Exception("无法写入文件")
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.clear()
            contentValues.put(MediaStore.Audio.Media.IS_PENDING, 0)
            resolver.update(uri, contentValues, null, null)
        }
    } catch (e: Throwable) {
        runCatching { resolver.delete(uri, null, null) }
        throw e
    }
}

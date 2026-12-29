package com.linkgrab.app.data.api

import com.linkgrab.app.data.model.MediaResult
import com.linkgrab.app.data.model.MediaType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import okhttp3.Cookie
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import java.util.zip.CRC32
import kotlin.random.Random

/**
 * Native Xiaohongshu (RED) parser with multiple fallback strategies.
 *
 * The app has no X-S/X-T signature and no user Cookie, so it relies on the
 * server-rendered page. 2026 年起小红书会向无 cookie 客户端返回验证壳页，
 * 因此请求前必须先引导出 a1 / webId 匿名会话（见 anonymous session region），
 * 且不能携带站内 Referer（会被当成 SPA 导航重定向到登录页）。
 * 短链（xhslink.com/cn 等）必须完整展开，xsec_token 随跳转链传递。
 *
 * XHS serves different HTML shells depending on UA, link age, and whether the
 * note requires login. This parser tries several extraction methods in order
 * and returns the first one that yields usable media.
 *
 * Strategies:
 * 1. Desktop UA + window.__INITIAL_STATE__ (richest: title, author, live photos)
 * 2. Desktop UA + JSON-LD / og:image / generic xhscdn regex
 * 3. Mobile UA + __INITIAL_STATE__ (some notes render the state only on mobile)
 * 4. Mobile UA + meta/regex fallback
 */
class XhsParser {

    private val json = Json { ignoreUnknownKeys = true }

    private val client = SharedHttp.client

    private val noRedirectClient = client.newBuilder()
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    // UA 与 Cronet 内置 Chromium 版本保持同源：XHS 会比对 UA 与 sec-ch-ua，
    // 两者版本号对不上就按伪造客户端处理（见 CronetFetcher.browserHeaders 注释）。
    private val desktopUa get() = CronetFetcher.DESKTOP_CHROME_UA
    private val mobileUa get() = CronetFetcher.MOBILE_CHROME_UA

    private val undefinedValue = Regex("""(?<=[:\[,])\s*undefined(?=\s*[,}\]])""")
    private val statePattern = Regex(
        """window\.__INITIAL_STATE__\s*=\s*(.*?)</script>""",
        RegexOption.DOT_MATCHES_ALL,
    )
    private val shortLinkHost = Regex("""https?://(?:www\.)?(xhslink\.com|xhslink\.cn|xslink\.com|xhs\.link)/""")
    private val anchorPattern = Regex("""href\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)

    /** 笔记页地址：/explore/{24位id} 或 /discovery/item/{24位id} */
    private val notePathPattern = Regex("""xiaohongshu\.com/(?:explore|discovery/item)/([0-9a-fA-F]{24})""")

    /** 该地址是否为笔记直链（用于判断短链是否被降级跳到了信息流页）。 */
    fun isNoteUrl(url: String): Boolean = notePathPattern.containsMatchIn(url)

    /**
     * 同一篇笔记在小红书有两套公开页面入口。部分网络/UA 对 explore
     * 返回信息流或验证页，但 discovery/item 仍会下发完整 SSR 状态树。
     * 保留原查询参数（尤其 xsec_token/xsec_source）是关键。
     */
    fun alternateNoteUrl(url: String): String? {
        val match = notePathPattern.find(url) ?: return null
        val id = match.groupValues[1]
        val replacement = if ("/explore/" in url) "/discovery/item/$id" else "/explore/$id"
        return url.replace(Regex("/(?:explore|discovery/item)/$id"), replacement)
            .takeIf { it != url }
    }

    suspend fun parse(shareUrl: String): Result<MediaResult> = withContext(Dispatchers.IO) {
        runCatching {
            // 1) Short links must be expanded first: the canonical page needs xsec_token.
            val target = expandShortLink(shareUrl)

            // 展开结果必须落在笔记页（/explore/{id} 或 /discovery/item/{id}）。
            // 小红书对「不认识的客户端」会把短链降级跳到 /explore 信息流页，
            // 这时候别拿信息流页去解析，退回原始短链直接跟重定向再试。
            val resolvedTarget =
                if (target == shareUrl || notePathPattern.containsMatchIn(target)) target else shareUrl

            // 2) Try desktop first (fastest, most complete)
            val (finalUrl, desktopHtml) = fetch(resolvedTarget, desktopUa)
            if (isNotFoundPage(finalUrl, desktopHtml)) {
                // 典型原因：Shield 的 TLS 指纹检测把 HTTP 客户端 302 到登录页
                // （ParseRepository 会让 WebView 通道接手重试，这里说明真实原因）
                return@withContext Result.failure(
                    Exception("小红书网页端对当前网络环境做了安全拦截，未能获取笔记内容；请稍后重试或在 App 内重新分享")
                )
            }

            parseFromHtml(desktopHtml)?.let { return@withContext Result.success(it) }

            // 3) Desktop didn't yield content. Try mobile rendering.
            val (_, mobileHtml) = fetch(resolvedTarget, mobileUa)
            parseFromHtml(mobileHtml)?.let { return@withContext Result.success(it) }

            // 4) Last resort: any xhscdn image we can scrape from the page
            scrapeAnyImages(desktopHtml + mobileHtml)
                ?.let { return@withContext Result.success(it) }

            return@withContext Result.failure(
                Exception("无法从页面提取到图片或视频，可能需要登录或该笔记暂不可见")
            )
        }.getOrElse { e ->
            Result.failure(Exception("小红书解析失败: ${e.message}"))
        }
    }

    // region: strategies

    /**
     * Try all structured extraction methods against a single HTML body.
     */
    private fun parseFromHtml(html: String): MediaResult? {
        if (html.isBlank()) return null

        // 出口统一升级为 https：SSR 下发的图片地址是明文 http，
        // Android 默认禁止明文流量，不升级会「解析成功但看不到图」。
        // Strategy A: __INITIAL_STATE__ JSON
        parseInitialState(html)?.let { root ->
            val result = parseInitialStateRoot(root)
            if (result != null && result.hasContent) return result.withSecureUrls()
        }

        // Strategy B: JSON-LD structured data
        parseJsonLd(html)?.let { return it.withSecureUrls() }

        // Strategy C: OpenGraph + meta tags
        parseMetaTags(html)?.let { return it.withSecureUrls() }

        return null
    }

    private fun parseInitialStateRoot(root: JsonObject): MediaResult? {
        val noteBlock = root["note"]?.jsonObject
            ?: root["noteDetailMap"]?.jsonObject?.let { return parseNoteDetailMap(it) }
            ?: return null

        val detailMap = noteBlock["noteDetailMap"]?.jsonObject ?: return null
        val noteId = noteBlock.string("currentNoteId")
            ?.takeIf { it.isNotEmpty() && it != "undefined" }

        val data = noteId?.let { id ->
            detailMap[id]?.jsonObject?.get("note")?.jsonObject
                ?: detailMap.entries.firstOrNull { (k, v) ->
                    k.startsWith(id) && (v as? JsonObject)?.get("note") != null
                }?.value?.jsonObject?.get("note")?.jsonObject
        } ?: detailMap.entries.firstOrNull { (_, v) ->
            (v as? JsonObject)?.get("note") != null
        }?.value?.jsonObject?.get("note")?.jsonObject
            ?: return null

        return buildMediaResult(data)
    }

    private fun parseNoteDetailMap(detailMap: JsonObject): MediaResult? {
        val data = detailMap.entries.firstOrNull { (_, v) ->
            (v as? JsonObject)?.get("note") != null
        }?.value?.jsonObject?.get("note")?.jsonObject ?: return null
        return buildMediaResult(data)
    }

    private fun buildMediaResult(data: JsonObject): MediaResult? {
        val title = data.string("title")?.takeIf { it.isNotBlank() }
            ?: data.string("desc")?.takeIf { it.isNotBlank() }
            ?: "小红书笔记"
        val author = data["user"]?.jsonObject?.string("nickname") ?: ""
        val source = data.string("source") ?: "xiaohongshu"

        // ---- video note ----
        val stream = data["video"]?.jsonObject
            ?.get("media")?.jsonObject
            ?.get("stream")?.jsonObject
        val videoUrl = pickVideoUrl(stream)
        val firstCover = data["imageList"]?.jsonArray
            ?.firstOrNull()?.jsonObject
            ?.let { pickImageUrl(it) }

        if (!videoUrl.isNullOrEmpty()) {
            return MediaResult(
                type = MediaType.VIDEO,
                title = title,
                videoUrl = videoUrl,
                coverUrl = firstCover,
                author = author,
                source = source,
            )
        }

        // ---- image note (图集 + 实况) ----
        val images = mutableListOf<String>()
        val livePhotos = mutableMapOf<Int, List<String>>()

        data["imageList"]?.jsonArray?.forEach { imgEl ->
            val img = imgEl as? JsonObject ?: return@forEach
            val imageUrl = pickImageUrl(img) ?: return@forEach
            val targetIndex = images.size
            images.add(imageUrl)

            // 实况照片：多路探测，保留全部候选地址供下载时回退
            val liveUrls = pickLivePhotoCandidates(img)
            if (liveUrls.isNotEmpty()) {
                livePhotos[targetIndex] = liveUrls
            }
        }

        if (images.isEmpty()) return null

        return MediaResult(
            type = MediaType.IMAGE,
            title = title,
            images = images,
            coverUrl = images.first(),
            livePhotos = livePhotos,
            author = author,
            source = source,
        )
    }

    private fun parseJsonLd(html: String): MediaResult? {
        val ldPattern = Regex(
            """<script[^>]*type=["']application/ld\+json["'][^>]*>(.*?)</script>""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val matches = ldPattern.findAll(html).toList()
        if (matches.isEmpty()) return null

        for (match in matches) {
            val raw = match.groupValues[1].trim()
            val obj = runCatching { json.parseToJsonElement(raw).jsonObject }.getOrNull() ?: continue

            val type = obj.string("@type") ?: continue
            if (type !in listOf("VideoObject", "ImageObject", "Article", "SocialMediaPosting")) continue

            val title = obj.string("headline")
                ?: obj.string("name")
                ?: obj.string("description")?.takeIf { it.length <= 60 }
                ?: "小红书笔记"

            // VideoObject
            obj.string("contentUrl")?.takeIf { it.isNotBlank() }?.let { videoUrl ->
                return MediaResult(
                    type = MediaType.VIDEO,
                    title = title,
                    videoUrl = videoUrl,
                    coverUrl = obj.string("thumbnailUrl"),
                    source = "xiaohongshu",
                )
            }

            // ImageObject / Article with image
            obj["image"]?.let { imageEl ->
                val urls = when (imageEl) {
                    is JsonPrimitive -> listOfNotNull(imageEl.contentOrNull)
                    is JsonArray -> imageEl.jsonArray.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                    else -> emptyList()
                }
                val contentUrls = urls.filter { isContentImage(it) }
                if (contentUrls.isNotEmpty()) {
                    return MediaResult(
                        type = MediaType.IMAGE,
                        title = title,
                        images = contentUrls.take(20),
                        coverUrl = contentUrls.first(),
                        source = "xiaohongshu",
                    )
                }
            }
        }
        return null
    }

    private fun parseMetaTags(html: String): MediaResult? {
        val title = Regex("""<meta[^>]+(?:property|name)=["']og:title["'][^>]+content=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
            .find(html)?.groupValues?.get(1)
            ?.replace(" - 小红书", "")
            ?.trim()
            ?: extractTitle(html)

        val ogImages = Regex(
            """<meta[^>]+(?:property|name)=["']og:image["'][^>]+content=["']([^"']+)["']""",
            RegexOption.IGNORE_CASE,
        ).findAll(html)
            .mapNotNull { it.groupValues.getOrNull(1) }
            .filter { isContentImage(it) }
            .toList()

        if (ogImages.isNotEmpty()) {
            return MediaResult(
                type = MediaType.IMAGE,
                title = title,
                images = ogImages.distinct().take(20),
                coverUrl = ogImages.first(),
                source = "xiaohongshu",
            )
        }
        return null
    }

    private fun scrapeAnyImages(html: String): MediaResult? {
        if (html.isBlank()) return null
        val title = extractTitle(html)

        // 1) urlDefault from __INITIAL_STATE__ / inline scripts
        val urlDefaultPattern = Regex(""""urlDefault"\s*:\s*"([^"]+)""")
        val fromScripts = urlDefaultPattern.findAll(html)
            .mapNotNull { it.groupValues.getOrNull(1) }
            .filter { isContentImage(it) }
            .toList()

        // 2) Any xhscdn image URL
        val cdnPattern = Regex("""https?://[a-z0-9.-]*xhscdn\.com/[^\s"'<>\\]+\.(?:jpg|jpeg|png|webp)(?:\?[^\s"'<>\\]*)?""")
        val fromCdn = cdnPattern.findAll(html)
            .mapNotNull { it.value }
            .filter { isContentImage(it) }
            .toList()

        val all = (fromScripts + fromCdn).distinct().take(20)
        if (all.isEmpty()) return null

        return MediaResult(
            type = MediaType.IMAGE,
            title = title,
            images = all,
            coverUrl = all.first(),
            source = "xiaohongshu",
        ).withSecureUrls()
    }

    // endregion

    // region: anonymous session
    //
    // 2026 年起小红书对不带 cookie 的请求经常返回验证壳页（而不是 SSR 内容），
    // 必须像浏览器一样先引导出 a1 / webId 匿名会话再访问笔记页。
    // 逻辑移植自 tamnd/xiaohongshu-cli（Apache-2.0）：先访问一次首页读
    // Set-Cookie，IP 被墙拿不到 a1 时回退到本地合成。

    private class AnonSession(val a1: String, val webId: String)

    @Volatile
    private var anonSession: AnonSession? = null

    private fun anonSession(): AnonSession {
        anonSession?.let { return it }
        synchronized(this) {
            anonSession?.let { return it }
            return bootstrapSession().also { anonSession = it }
        }
    }

    private fun bootstrapSession(): AnonSession {
        try {
            val builder = Request.Builder().url("https://www.xiaohongshu.com/explore")
            CronetFetcher.browserHeaders(desktopUa).forEach { (k, v) -> builder.header(k, v) }
            val request = builder.build()
            noRedirectClient.newCall(request).execute().use { resp ->
                var a1: String? = null
                var webId: String? = null
                for (cookie in Cookie.parseAll("https://www.xiaohongshu.com/".toHttpUrl(), resp.headers)) {
                    when (cookie.name) {
                        "a1" -> a1 = cookie.value
                        "webId" -> webId = cookie.value
                    }
                }
                if (!a1.isNullOrEmpty()) return AnonSession(a1, webId ?: md5Hex(a1))
            }
        } catch (_: Exception) {
            // 首页引导失败不阻断解析，走合成 cookie 兜底
        }
        val a1 = syntheticA1()
        return AnonSession(a1, md5Hex(a1))
    }

    /**
     * 合成 a1：hex(毫秒时间戳) + 30 位 [a-z0-9] + "50000" + crc32 十进制，
     * 截断到 52 位 —— 与浏览器实际下发的 a1 同构。
     */
    private fun syntheticA1(): String {
        val tsHex = java.lang.Long.toHexString(System.currentTimeMillis())
        val charset = "abcdefghijklmnopqrstuvwxyz0123456789"
        val random = buildString { repeat(30) { append(charset[Random.nextInt(charset.length)]) } }
        val aPart = tsHex + random + "50000"
        val crc = CRC32().apply { update(aPart.toByteArray()) }.value
        val full = aPart + crc.toString()
        return if (full.length > 52) full.substring(0, 52) else full
    }

    private fun md5Hex(value: String): String =
        MessageDigest.getInstance("MD5").digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private fun cookieHeader(): String {
        val session = anonSession()
        return "a1=${session.a1}; webId=${session.webId}"
    }

    /**
     * 供外部通道（Cronet 等）复用的匿名会话 Cookie。
     * 小红书 2026 年起对不带 a1/webId 的请求返回验证壳页 —— 之前主通道
     * Cronet 没带这个 Cookie，偶尔拿到验证壳页导致解析「时好时坏」。
     */
    fun sessionCookieHeader(): String = cookieHeader()

    // endregion

    // region: network

    /**
     * 展开分享短链（xhslink.com / xhslink.cn 等）为带 xsec_token 的笔记直链。
     * 非短链输入原样返回。
     *
     * 实测：短链跳转这一步**不做 TLS 指纹检测**，任何 HTTP 客户端都能拿到
     * 302 Location（诊断脚本里连被笔记页指纹墙拦截的 urllib 都能成功展开），
     * 所以它是全链路里最可靠的一环，供 WebView 主通道先调用。
     */
    fun expandShareLink(url: String): String = expandShortLink(url)

    private fun expandShortLink(url: String): String {
        if (!shortLinkHost.containsMatchIn(url)) return url
        var current = url
        var hops = 0
        // 短链可能是一串 302，也可能返回 200 + HTML 跳转指针，逐跳解到非短链为止
        while (shortLinkHost.containsMatchIn(current) && hops < 6) {
            val next = nextHop(current) ?: break
            if (next == current) break
            current = next
            hops++
        }
        return current
    }

    /**
     * 一跳：优先 30x 的 location 头；没有的话（xhslink.cn 这类短链会返回
     * 200 + `<a href="…">Found</a>` 跳转页，并不发 302）从页面里抠出第一个
     * 指向小红书的链接。
     *
     * 短链的解析对客户端环境敏感：对「不认识的客户端」小红书会把它降级跳到
     * /explore 信息流页而不是笔记页。分享短链生来是给手机端开的，所以先用
     * 移动 UA + 匿名会话 cookie 试，再用桌面 UA 试一遍。
     */
    private fun nextHop(url: String): String? {
        for (userAgent in listOf(mobileUa, desktopUa)) {
            tryHop(url, userAgent)?.let { return it }
        }
        return null
    }

    private fun tryHop(url: String, userAgent: String): String? {
        return try {
            val builder = Request.Builder().url(url)
            CronetFetcher.browserHeaders(userAgent).forEach { (k, v) -> builder.header(k, v) }
            val request = builder
                .header("Cookie", cookieHeader())
                .build()
            noRedirectClient.newCall(request).execute().use { resp ->
                val location = resp.header("location")?.takeIf { it.isNotBlank() }
                if (location != null) {
                    return resp.request.url.resolve(location)?.toString()
                }
                val body = resp.body?.string() ?: return null
                anchorPattern.findAll(body)
                    .mapNotNull { it.groupValues.getOrNull(1)?.trim()?.replace("&amp;", "&") }
                    .firstOrNull { it.contains("xiaohongshu.com") }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetch(url: String, userAgent: String): Pair<String, String> {
        // 注意不要带 Referer：站内 Referer 会被小红书当成 SPA 导航，
        // 直接 302 到登录页（参考 xiaohongshu-cli 的抓取说明）。
        val builder = Request.Builder().url(url)
        CronetFetcher.browserHeaders(userAgent).forEach { (k, v) -> builder.header(k, v) }
        val request = builder
            .header("Cookie", cookieHeader())
            .build()
        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) throw Exception("HTTP ${resp.code}")
            val body = resp.body?.string() ?: throw Exception("空响应")
            return resp.request.url.toString() to body
        }
    }

    private fun isNotFoundPage(finalUrl: String, html: String): Boolean {
        if (Regex("""xiaohongshu\.com/404""").containsMatchIn(finalUrl)) return true
        if ("""error_code=\d+""".toRegex().containsMatchIn(finalUrl)) return true
        return "noteDetailMap" !in html && "__INITIAL_STATE__" in html
    }

    // endregion

    // region: payload helpers

    private fun parseInitialState(html: String): JsonObject? {
        val raw = statePattern.find(html)?.groupValues?.get(1)?.trim()
            ?.trimStart('=')
            ?.trim()
            ?: return null
        return parseStateObject(raw)
    }

    /**
     * 供 Cronet / WebView 等外部通道复用：直接解析拿到的笔记页 HTML。
     * OkHttp 被 TLS 指纹墙拦截时，这些通道负责把 HTML 取回来，解析逻辑同一份。
     */
    fun parseHtml(html: String): MediaResult? = parseFromHtml(html)

    // region: web feed API（WebView 签名通道专用）
    //
    // 官方 /api/sns/web/v1/feed 需要 X-S/X-T 签名，纯 HTTP 客户端无法伪造；
    // 但 WebView 加载笔记页后页面 JS 环境自带签名器 window._webmsxyw，
    // 注入 JS 在站内 origin 直接调 feed 接口即可拿到完整 JSON —— 这是
    // SSR __INITIAL_STATE__ 之外的另一条官方数据通道（image_list 更全，
    // 部分 SSR 缺图的笔记在 feed 接口里有原图地址）。

    /**
     * WebView 注入脚本：提取 noteId/xsec_token → 页面签名器签名 →
     * fetch feed 接口 → 把响应 JSON 文本存进 window.__lgFeedResult。
     * evaluateJavascript 不 await Promise，所以用全局变量 + Kotlin 侧轮询。
     */
    fun feedApiInjectedJs(): String = """
        (function(){
          try {
            if (window.__lgFeedStarted) return;
            window.__lgFeedStarted = true;
            window.__lgFeedResult = null;
            var m = location.href.match(/(?:explore|discovery\/item|red_video)\/([0-9a-fA-F]{24})/);
            if (!m) { window.__lgFeedResult = 'ERR:no_note_id'; return; }
            if (typeof window._webmsxyw !== 'function') { window.__lgFeedResult = 'ERR:no_signer'; return; }
            var q = new URLSearchParams(location.search);
            var body = {
              source_note_id: m[1],
              image_formats: ['jpg', 'webp', 'avif'],
              extra: { need_body_topic: '1' },
              xsec_source: q.get('xsec_source') || 'pc_feed',
              xsec_token: q.get('xsec_token') || ''
            };
            var sign = window._webmsxyw('/api/sns/web/v1/feed', body);
            var xs = sign['X-S'] || sign['x-s'] || '';
            var xt = sign['X-T'] || sign['x-t'] || '';
            fetch('https://edith.xiaohongshu.com/api/sns/web/v1/feed', {
              method: 'POST',
              credentials: 'include',
              headers: { 'Content-Type': 'application/json', 'x-s': xs, 'x-t': String(xt) },
              body: JSON.stringify(body)
            }).then(function(r){ return r.text(); }).then(function(t){
              window.__lgFeedResult = t;
            }).catch(function(e){ window.__lgFeedResult = 'ERR:fetch:' + e; });
          } catch (e) { window.__lgFeedResult = 'ERR:exc:' + e; }
        })()
    """.trimIndent()

    /** 轮询读取脚本结果用。 */
    fun feedApiResultJs(): String = """window.__lgFeedResult || null"""

    /**
     * 解析 feed 接口（/api/sns/web/v1/feed）的响应 JSON。
     * 字段是 snake_case（image_list / master_url），与 SSR 的 camelCase 不同。
     */
    fun parseFeedApiJson(raw: String): MediaResult? {
        if (raw.isBlank() || raw.startsWith("ERR")) return null
        val root = runCatching { json.parseToJsonElement(raw).jsonObject }.getOrNull() ?: return null
        if (root.string("success") == "false") return null
        val card = root["data"]?.jsonObject?.get("items")?.jsonArray
            ?.firstOrNull()?.jsonObject?.get("note_card")?.jsonObject ?: return null

        val title = card.string("title")?.takeIf { it.isNotBlank() }
            ?: card.string("desc")?.takeIf { it.isNotBlank() }
            ?: "小红书笔记"
        val author = card["user"]?.jsonObject?.string("nickname") ?: ""

        val imageList = card.anyKey("image_list", "imageList")?.jsonArray

        // ---- video note ----
        val stream = card["video"]?.jsonObject
            ?.get("media")?.jsonObject
            ?.get("stream")?.jsonObject
        val videoUrl = pickFeedVideoUrl(stream)
        if (!videoUrl.isNullOrEmpty()) {
            val cover = imageList?.firstOrNull()?.jsonObject?.let { pickFeedImageUrl(it) }
            return MediaResult(
                type = MediaType.VIDEO,
                title = title,
                videoUrl = videoUrl,
                coverUrl = cover,
                author = author,
                source = "xiaohongshu",
            ).withSecureUrls()
        }

        // ---- image note ----
        val images = mutableListOf<String>()
        val livePhotos = mutableMapOf<Int, List<String>>()
        imageList?.forEach { el ->
            val img = el as? JsonObject ?: return@forEach
            val imgUrl = pickFeedImageUrl(img) ?: return@forEach
            val targetIndex = images.size
            images.add(imgUrl)
            val liveUrls = pickFeedLiveCandidates(img)
            if (liveUrls.isNotEmpty()) livePhotos[targetIndex] = liveUrls
        }
        if (images.isEmpty()) return null
        return MediaResult(
            type = MediaType.IMAGE,
            title = title,
            images = images,
            coverUrl = images.first(),
            livePhotos = livePhotos,
            author = author,
            source = "xiaohongshu",
        ).withSecureUrls()
    }

    /** feed 接口图片地址清洗：复用无签名原图换算（sns-webpic → sns-img），并兜底截 `!` 后缀。 */
    private fun cleanFeedImageUrl(url: String, fileId: String? = null): String {
        val upgraded = originalImageUrl(url, fileId)
        if (upgraded != MediaResult.secureUrl(url)) return upgraded
        var u = upgraded.replace("/sns-webp/", "/sns-img/")
        val bang = u.indexOf('!')
        // 只截文件名之后的 ! 后缀（如 xxx.jpg!webp），别误伤路径里合法的字符
        if (bang > u.lastIndexOf('/')) u = u.substring(0, bang)
        return u
    }

    private fun pickFeedImageUrl(img: JsonObject): String? {
        val fileId = img.string("file_id") ?: img.string("fileId")
        // info_list 按场景挑：WB_ORIGIN 原图 → WB_DFT 默认 → 任意一个
        val infoList = img["info_list"]?.jsonArray
        if (infoList != null && infoList.isNotEmpty()) {
            val scenes = infoList.mapNotNull { it as? JsonObject }
            val preferred = scenes.firstOrNull { it.string("image_scene")?.contains("WB_ORIGIN") == true }
                ?: scenes.firstOrNull { it.string("image_scene")?.contains("WB_DFT") == true }
                ?: scenes.first()
            preferred.string("url")?.takeIf { it.isNotBlank() }?.let { return cleanFeedImageUrl(it, fileId) }
        }
        val direct = img.string("url")
            ?: img.string("url_default") ?: img.string("urlDefault")
            ?: img.string("url_pre") ?: img.string("urlPre")
        return direct?.takeIf { it.isNotBlank() }?.let { cleanFeedImageUrl(it, fileId) }
    }

    private fun pickFeedVideoUrl(stream: JsonObject?): String? {
        if (stream == null) return null
        for (codec in listOf("h264", "h265", "hevc", "av1", "h266")) {
            val entries = stream[codec] as? JsonArray ?: continue
            for (el in entries) {
                val entry = el as? JsonObject ?: continue
                val url = entry.string("master_url") ?: entry.string("masterUrl")
                if (!url.isNullOrEmpty()) return url
            }
        }
        return null
    }

    private fun pickFeedLiveCandidates(img: JsonObject): List<String> = pickLivePhotoCandidates(img)

    private fun JsonObject.anyKey(vararg keys: String): JsonElement? {
        for (key in keys) this[key]?.let { return it }
        return null
    }

    // endregion

    /**
     * 从 `window.__INITIAL_STATE__` 的原始字面量解析（供 WebView 通道复用：
     * 浏览器端把 script 文本抠出来传回来，会带 undefined 字面量）。
     */
    fun parseStateLiteral(rawLiteral: String): MediaResult? {
        val root = parseStateObject(rawLiteral) ?: return null
        return parseInitialStateRoot(root)?.takeIf { it.hasContent }
    }

    private val jsConstructorValue = Regex(
        """(?<=[:\[,])\s*new\s+(?:Set|Map|Date|RegExp|WeakSet|WeakMap)\s*\([^)]*\)""",
    )
    private val jsSpecialNumber = Regex("""(?<=[:\[,])\s*(?:NaN|-?Infinity)(?=\s*[,}\]])""")

    private fun sanitizeJsState(raw: String): String {
        val s1 = undefinedValue.replace(raw, "null")
        val s2 = jsConstructorValue.replace(s1, "null")
        return jsSpecialNumber.replace(s2, "null")
    }

    /**
     * 当整棵 `window.__INITIAL_STATE__` 因无关分支（如 `noteFeedback.pendingNoteIds: new Set([])`）
     * 含非 JSON 语法导致整体解析失败时，按花括号配对精准抠出 `"noteDetailMap":{...}` 子对象单独解析，
     * 彻底隔离无关节点的语法变动。
     */
    private fun extractBalancedObjectAfterKey(raw: String, key: String): String? {
        val marker = "\"$key\""
        var searchFrom = 0
        while (searchFrom < raw.length) {
            val keyPos = raw.indexOf(marker, searchFrom)
            if (keyPos < 0) return null
            var i = keyPos + marker.length
            while (i < raw.length && raw[i].isWhitespace()) i++
            if (i >= raw.length || raw[i] != ':') {
                searchFrom = keyPos + marker.length
                continue
            }
            i++
            while (i < raw.length && raw[i].isWhitespace()) i++
            if (i >= raw.length || raw[i] != '{') {
                searchFrom = i
                continue
            }
            val start = i
            var depth = 0
            var inString = false
            var escaped = false
            while (i < raw.length) {
                val c = raw[i]
                if (inString) {
                    if (escaped) escaped = false
                    else if (c == '\\') escaped = true
                    else if (c == '"') inString = false
                } else {
                    when (c) {
                        '"' -> inString = true
                        '{' -> depth++
                        '}' -> {
                            depth--
                            if (depth == 0) return raw.substring(start, i + 1)
                        }
                    }
                }
                i++
            }
            return null
        }
        return null
    }

    private fun parseStateObject(raw: String): JsonObject? {
        val normalized = raw.trim().trimStart('=').trim().trimEnd(';').trim()
        val sanitized = sanitizeJsState(normalized)

        val candidates = buildList {
            add(sanitized)
            val aggressive = sanitized.replace(Regex("""\bundefined\b"""), "null")
            if (aggressive != sanitized) add(aggressive)
        }

        for (candidate in candidates) {
            runCatching {
                json.parseToJsonElement(candidate).jsonObject
            }.getOrNull()?.let { return it }
        }

        // 兜底：跳过外围无关节点（如含任意 JS 表达式的其它 store），直接单抠 noteDetailMap
        val detailMapRaw = extractBalancedObjectAfterKey(normalized, "noteDetailMap") ?: return null
        val detailObj = runCatching {
            json.parseToJsonElement(sanitizeJsState(detailMapRaw)).jsonObject
        }.getOrNull() ?: return null
        return JsonObject(mapOf("noteDetailMap" to detailObj))
    }

    private fun pickVideoUrl(stream: JsonObject?): String? {
        if (stream == null) return null
        for (codec in listOf("h264", "h265", "hevc", "av1", "h266")) {
            val entries = stream[codec] as? JsonArray ?: continue
            for (el in entries) {
                val entry = el as? JsonObject ?: continue
                val url = entry.string("masterUrl") ?: entry.string("master_url")
                if (!url.isNullOrEmpty()) return url
            }
        }
        return null
    }

    /**
     * 图片地址：一律换成**无签名原图**。
     *
     * SSR 下发的 `urlDefault` 长这样：
     * ```
     * http://sns-webpic-qc.xhscdn.com/202610122014/828a9cdc…/1040g008…!nd_dft_wlteh_webp_3
     *                                 ↑ 签名时间戳      ↑ 32位hash        ↑ 压缩处理参数
     * ```
     * 它有两个坑：
     * 1. **带时效**：实测同一张图，20:14 签发的地址 20:21 还能取，19:14 签发的
     *    已经 403。解析完不立刻下载就存不下——这正是「解析成功但保存失败」的来源。
     * 2. **是压缩图**：实测同一张笔记图，压缩版 90KB，原图 1.8MB。
     *
     * 换成同区域的 `sns-img` 域名、去掉签名段与处理后缀，得到的就是无签名、
     * 长期有效、画质明显更好的原图：
     * ```
     * https://sns-img-qc.xhscdn.com/1040g008…
     * https://sns-img-qc.xhscdn.com/notes_pre_post/1040g3k8…
     * ```
     * 注意 `notes_pre_post/` 是 fileId 的一部分，必须保留（见 fileId 字段）。
     * 域名里没有 `sns-webpic`（例如 ci.xiaohongshu.com）时无法换算，退回原地址。
     */
    private fun pickImageUrl(img: JsonObject): String? {
        val raw = img.string("urlDefault")
            ?: img.string("urlPre")
            ?: img.string("url")
            ?: img.string("originUrl")
        if (raw.isNullOrBlank()) return null
        return originalImageUrl(raw, img.string("fileId"))
    }

    /** 签名段：/<10~14位时间戳>/<32位hex>/，去掉后就剩 fileId。 */
    private val signedPathPattern = Regex("""(?:https?://[^/]+)?/\d{10,14}/[0-9a-fA-F]{32}/""")

    private fun originalImageUrl(raw: String, fileId: String?): String {
        val host = raw.substringAfter("://", "").substringBefore('/')
        val id = fileId?.takeIf { it.isNotBlank() }
            ?: signedPathPattern.find(raw)?.let { raw.substring(it.range.last + 1).substringBefore('!') }
        val stable = if (host.contains("sns-webpic") && !id.isNullOrBlank()) {
            "https://${host.replace("sns-webpic", "sns-img")}/$id"
        } else {
            null
        }
        // 换算不出来就用原地址，但必须升级为 https（Android 默认禁止明文 HTTP）
        return MediaResult.secureUrl(stable ?: raw)
    }

    /**
     * 实况照片的视频地址候选列表，按可靠性排序：
     * stream.{h264,h265,hevc,av1,h266} → video.media.stream / media.stream →
     * video.url → livePhotoUrl / live_photo_url / livePhotoMedia → originVideoKey。
     *
     * 每个 stream 条目还带 `backupUrls` / `backup_urls`，一并收进来 —— CDN 主地址可能 403
     * 或签名过期，下载时按顺序回退，避免「实况保存报错」。
     */
    private fun pickLivePhotoCandidates(img: JsonObject): List<String> {
        val candidates = mutableListOf<String>()

        fun addStreamEntry(entry: JsonObject?) {
            val e = entry ?: return
            (e.string("masterUrl") ?: e.string("master_url"))
                ?.takeIf { it.isNotBlank() }?.let { candidates.add(it) }
            (e.anyKey("backupUrls", "backup_urls") as? JsonArray)
                ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                ?.filter { it.isNotBlank() }
                ?.let { candidates.addAll(it) }
        }

        fun collectFromStream(streamEl: JsonElement?) {
            when (streamEl) {
                is JsonObject -> {
                    for (codec in listOf("h264", "h265", "hevc", "av1", "h266")) {
                        val arr = streamEl[codec] as? JsonArray ?: continue
                        arr.forEach { addStreamEntry(it as? JsonObject) }
                    }
                    // 兼容直接平铺在 stream 对象上的 masterUrl
                    addStreamEntry(streamEl)
                }
                is JsonArray -> streamEl.forEach { addStreamEntry(it as? JsonObject) }
                else -> Unit
            }
        }

        // 1) imageList[].stream / media.stream / video.media.stream
        collectFromStream(img["stream"])
        collectFromStream((img["media"] as? JsonObject)?.get("stream"))
        val videoObj = img["video"] as? JsonObject
        collectFromStream((videoObj?.get("media") as? JsonObject)?.get("stream"))
        collectFromStream(videoObj?.get("stream"))

        // 2) imageList[].video.url / livePhotoUrl / live_photo_url / livePhotoMedia
        videoObj?.string("url")?.takeIf { it.isNotBlank() }?.let { candidates.add(it) }
        (img.string("livePhotoUrl") ?: img.string("live_photo_url"))
            ?.takeIf { it.isNotBlank() }?.let { candidates.add(it) }
        (img.anyKey("livePhotoMedia", "live_photo_media") as? JsonObject)
            ?.string("url")?.takeIf { it.isNotBlank() }?.let { candidates.add(it) }

        // 3) originVideoKey 兜底（部分节点下发无水印 key）
        val originKey = (videoObj?.get("consumer") as? JsonObject)?.let {
            it.string("originVideoKey") ?: it.string("origin_video_key")
        } ?: img.string("originVideoKey") ?: img.string("origin_video_key")
        if (!originKey.isNullOrBlank()) {
            candidates.add("https://sns-video-bd.xhscdn.com/${originKey.trimStart('/')}")
        }

        if (candidates.isEmpty() && !isLivePhotoFlag(img)) return emptyList()
        return candidates.distinct()
    }

    private fun isLivePhotoFlag(img: JsonObject): Boolean {
        val livePhoto = img.anyKey("livePhoto", "live_photo")
        if (livePhoto is JsonPrimitive) {
            val raw = livePhoto.contentOrNull?.trim()?.lowercase()
            if (raw == "true" || raw == "1") return true
        }
        return img["stream"] != null || img["video"] != null ||
            img.string("livePhotoUrl") != null || img.string("live_photo_url") != null ||
            img["livePhotoMedia"] != null
    }

    private fun extractTitle(html: String): String {
        val titlePattern = Regex("""<title>([^<]+)</title>""")
        return titlePattern.find(html)?.groupValues?.get(1)
            ?.replace(" - 小红书", "")
            ?.trim()
            ?: "小红书笔记"
    }

    private fun isContentImage(url: String): Boolean {
        val lower = url.lowercase()
        return !lower.contains("avatar") &&
            !lower.contains("icon") &&
            !lower.contains("logo") &&
            !lower.contains("emoji") &&
            !lower.contains("sticker") &&
            !lower.contains("180x180") &&
            !lower.contains("thumbnail") &&
            !lower.contains("fe-platform") &&
            !lower.contains("fe-static") &&
            !lower.contains("fe-video")
    }

    private val MediaResult.hasContent: Boolean
        get() = when (type) {
            MediaType.IMAGE -> images.isNotEmpty()
            MediaType.VIDEO -> !videoUrl.isNullOrEmpty()
            else -> false
        }

    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull

    // endregion
}

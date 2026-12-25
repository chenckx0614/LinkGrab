package com.linkgrab.app.data.api

import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * 全应用共享的 OkHttp 基础设施。
 *
 * 之前各解析器与下载函数（包括 MusicScreen.downloadMusic / QuarkPan.download）
 * 各自 `OkHttpClient.Builder().build()`，不仅丢失了 HTTP/2 多路复用与 TLS 会话票据，
 * 每次下载还会新建独立的 Dispatcher 线程池与 ConnectionPool 造成资源浪费。
 *
 * 需要自定义超时、CookieJar 或重定向策略时，一律通过 [newClient] / `client.newBuilder()`
 * 派生，以共享同一个连接池与线程池。
 */
object SharedHttp {
    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .connectionPool(ConnectionPool(10, 5, TimeUnit.MINUTES))
            .build()
    }

    /** 派生共享连接池的轻量客户端，不额外分配线程池。 */
    fun newClient(configure: OkHttpClient.Builder.() -> Unit = {}): OkHttpClient =
        client.newBuilder().apply(configure).build()
}

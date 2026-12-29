package com.linkgrab.app.data.api

import com.linkgrab.app.data.model.MediaType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class XhsParserTest {

    private val parser = XhsParser()

    @Test
    fun parseHtml_handlesNewSetInInitialStateAndExtractsLivePhoto() {
        val html = """
            <!doctype html><html><head>
            <meta property="og:image" content="//picasso-static.xiaohongshu.com/fe-platform/icon.png">
            <meta property="og:image" content="http://sns-webpic-qc.xhscdn.com/202612291108/2171aff986c7ea654e65a9246a84a37e/note_pre_post_uhdr/1040g3r8327jap4j9n8ag5p3112jqh5v5qnrau3g!nd_dft_wlteh_webp_3">
            </head><body>
            <script>window.__INITIAL_STATE__={
              "note":{
                "currentNoteId":"6af97dd9000000002b03eb20",
                "noteDetailMap":{
                  "6af97dd9000000002b03eb20":{
                    "note":{
                      "title":"7:00a.m.",
                      "user":{"nickname":"Jio."},
                      "type":"normal",
                      "imageList":[{
                        "urlDefault":"http://sns-webpic-qc.xhscdn.com/202612291108/2171aff986c7ea654e65a9246a84a37e/note_pre_post_uhdr/1040g3r8327jap4j9n8ag5p3112jqh5v5qnrau3g!nd_dft_wlteh_webp_3",
                        "fileId":"note_pre_post_uhdr/1040g3r8327jap4j9n8ag5p3112jqh5v5qnrau3g",
                        "livePhoto":true,
                        "stream":{
                          "h265":[],
                          "h266":[],
                          "av1":[],
                          "h264":[{
                            "masterUrl":"http://sns-video-v6.xhscdn.com/stream/1/10/19/sample.mp4?sign=abc",
                            "backupUrls":["http://sns-bak-v1.xhscdn.com/stream/1/10/19/sample.mp4?sign=abc"]
                          }]
                        }
                      }]
                    }
                  }
                }
              },
              "nioStore":{"error":undefined},
              "noteFeedback":{"pendingNoteIds":new Set([]),"errors":{}}
            }</script></body></html>
        """.trimIndent()

        val result = parser.parseHtml(html)
        assertNotNull(result)
        result!!
        assertEquals(MediaType.IMAGE, result.type)
        assertEquals("7:00a.m.", result.title)
        assertEquals("Jio.", result.author)
        assertEquals(
            listOf("https://sns-img-qc.xhscdn.com/note_pre_post_uhdr/1040g3r8327jap4j9n8ag5p3112jqh5v5qnrau3g"),
            result.images,
        )
        assertTrue(result.isLivePhoto(0))
        assertEquals(
            listOf(
                "https://sns-video-v6.xhscdn.com/stream/1/10/19/sample.mp4?sign=abc",
                "https://sns-bak-v1.xhscdn.com/stream/1/10/19/sample.mp4?sign=abc",
            ),
            result.livePhotoCandidates(0),
        )
    }

    @Test
    fun parseHtml_fallsBackToBalancedNoteDetailMapOnUnknownJsSyntax() {
        val html = """
            <script>window.__INITIAL_STATE__={
              "note":{
                "currentNoteId":undefined,
                "noteDetailMap":{
                  "abc123":{
                    "note":{
                      "title":"fallback",
                      "imageList":[{
                        "urlDefault":"http://sns-webpic-qc.xhscdn.com/202612291108/0123456789abcdef0123456789abcdef/abc_id!nd_dft",
                        "livePhoto":1,
                        "stream":{"hevc":[{"masterUrl":"//sns-video-hw.xhscdn.com/live.mp4"}]}
                      }]
                    }
                  }
                }
              },
              "brokenStore":{"fn": () => 42}
            }</script>
        """.trimIndent()

        val result = parser.parseHtml(html)
        assertNotNull(result)
        result!!
        assertEquals(listOf("https://sns-img-qc.xhscdn.com/abc_id"), result.images)
        assertEquals(listOf("https://sns-video-hw.xhscdn.com/live.mp4"), result.livePhotoCandidates(0))
    }

    @Test
    fun parseFeedApiJson_upgradesHttpUrlsToHttps() {
        val raw = """
            {
              "success": true,
              "data": {
                "items": [{
                  "note_card": {
                    "title": "feed live",
                    "image_list": [{
                      "url_default": "http://sns-webpic-qc.xhscdn.com/202612291108/0123456789abcdef0123456789abcdef/id1!nd_dft",
                      "live_photo": true,
                      "stream": {
                        "h264": [{"master_url": "http://sns-video-v6.xhscdn.com/a.mp4"}]
                      }
                    }]
                  }
                }]
              }
            }
        """.trimIndent()

        val result = parser.parseFeedApiJson(raw)
        assertNotNull(result)
        result!!
        assertEquals(listOf("https://sns-img-qc.xhscdn.com/id1"), result.images)
        assertEquals(listOf("https://sns-video-v6.xhscdn.com/a.mp4"), result.livePhotoCandidates(0))
    }
}

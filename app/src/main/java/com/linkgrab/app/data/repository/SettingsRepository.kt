package com.linkgrab.app.data.repository

import android.content.Context
import com.haooz.softglass.GlassMaterialLevel
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    companion object {
        private val COLOR_MODE_KEY = intPreferencesKey("color_mode")
        private val MATERIAL_KEY = intPreferencesKey("material")
        private val MONET_KEY = intPreferencesKey("monet_color")
        private val LIVE_UPDATES_KEY = intPreferencesKey("live_updates")
        private val GUIDE_SHOWN_KEY = intPreferencesKey("guide_shown")
        /** 已看过的引导页版本号（40 = 4.0 这套四页引导）。 */
        private val GUIDE_VERSION_KEY = intPreferencesKey("guide_version")
        private const val GUIDE_VERSION = 40
        private val AUTO_CHECK_UPDATE_KEY = intPreferencesKey("auto_check_update")
        private val UPDATE_REMINDER_KEY = intPreferencesKey("update_reminder")
        private val DOWNLOAD_SOURCE_KEY = stringPreferencesKey("download_source")
        private val DOWNLOAD_CONCURRENCY_KEY = intPreferencesKey("download_concurrency")
        private val AUTO_ORGANIZE_KEY = intPreferencesKey("auto_organize")
        private val TOOLBOX_BROWSER_KEY = intPreferencesKey("toolbox_open_in_browser")
        private val CLIPBOARD_DETECT_KEY = intPreferencesKey("clipboard_auto_detect")
        private val SWIPE_SWITCH_KEY = intPreferencesKey("swipe_switch_pages")
        private val QUALITY_LABEL_KEY = stringPreferencesKey("preferred_quality_label")
        /** 用户用系统文件选择器挑的保存目录（SAF tree uri）；空 = 存到相册默认位置。 */
        private val SAVE_TREE_KEY = stringPreferencesKey("custom_save_tree")
        /** 2027 新年祝福当天已展示过的日期（如 "2026-12-31"），每天最多弹一次。 */
        private val NEW_YEAR_SEEN_DAY_KEY = stringPreferencesKey("new_year_2027_seen_day")
    }

    val colorMode: Flow<Int> = context.dataStore.data.map { preferences ->
        // 默认浅色：装完就是白底，想要深色或跟随系统自己在设置里选
        preferences[COLOR_MODE_KEY] ?: 1
    }

    /** 玻璃材质档，默认柔光。旧的主题键（visual_style）不再读取：两套界面已并成一套。 */
    val material: Flow<GlassMaterialLevel> = context.dataStore.data.map { preferences ->
        storedToMaterial(preferences[MATERIAL_KEY] ?: 0)
    }

    /** 莫奈取色：用系统壁纸主色当按钮/开关的强调色，默认关。 */
    val monetColor: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[MONET_KEY] == 1
    }

    val liveUpdatesEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[LIVE_UPDATES_KEY] == 1
    }

    /**
     * 引导页按「版本」判断要不要弹，而不是只判断首次安装：
     * 全新安装（没有任何记录）要弹；从 3.x 升上来的老用户也要再弹一次 4.0 这套引导。
     * 旧版本只记了「看过」（guide_shown = 1），没有版本号，统一当作「看过 3.x」。
     */
    val guideNeeded: Flow<Boolean> = context.dataStore.data.map { preferences ->
        val seenVersion = preferences[GUIDE_VERSION_KEY]
            ?: if (preferences[GUIDE_SHOWN_KEY] != null) GUIDE_VERSION - 1 else 0
        seenVersion < GUIDE_VERSION
    }


    val autoCheckUpdate: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[AUTO_CHECK_UPDATE_KEY] != 0 // 默认开
    }

    val updateReminder: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[UPDATE_REMINDER_KEY] != 0 // 默认开
    }

    /** 更新下载源："gitee"（默认）/ "github"。 */
    val downloadSource: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[DOWNLOAD_SOURCE_KEY] ?: "gitee"
    }

    /** 下载队列并发数，默认 2（3.0 起可调 1-4）。 */
    val downloadConcurrency: Flow<Int> = context.dataStore.data.map { preferences ->
        (preferences[DOWNLOAD_CONCURRENCY_KEY] ?: 2).coerceIn(1, 4)
    }

    /** 下载完成按平台/日期自动归档子目录，默认关（避免每天新建相册）。 */
    val autoOrganize: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[AUTO_ORGANIZE_KEY] == 1 // 默认关
    }

    /** 工具箱网页类工具是否用系统浏览器打开；默认关（应用内打开）。 */
    val toolboxOpenInBrowser: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[TOOLBOX_BROWSER_KEY] == 1
    }

    suspend fun setColorMode(mode: Int) {
        context.dataStore.edit { preferences ->
            preferences[COLOR_MODE_KEY] = mode
        }
    }

    suspend fun setMaterial(level: GlassMaterialLevel) {
        context.dataStore.edit { preferences ->
            preferences[MATERIAL_KEY] = materialToStored(level)
        }
    }

    suspend fun setMonetColor(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[MONET_KEY] = if (enabled) 1 else 0
        }
    }

    suspend fun setLiveUpdatesEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[LIVE_UPDATES_KEY] = if (enabled) 1 else 0
        }
    }

    suspend fun setGuideShown() {
        context.dataStore.edit { preferences ->
            preferences[GUIDE_SHOWN_KEY] = 1 // 兼容旧键
            preferences[GUIDE_VERSION_KEY] = GUIDE_VERSION
        }
    }

    suspend fun setAutoCheckUpdate(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[AUTO_CHECK_UPDATE_KEY] = if (enabled) 1 else 0
        }
    }

    suspend fun setUpdateReminder(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[UPDATE_REMINDER_KEY] = if (enabled) 1 else 0
        }
    }

    suspend fun setDownloadSource(source: String) {
        context.dataStore.edit { preferences ->
            preferences[DOWNLOAD_SOURCE_KEY] = source
        }
    }

    suspend fun setDownloadConcurrency(n: Int) {
        context.dataStore.edit { preferences ->
            preferences[DOWNLOAD_CONCURRENCY_KEY] = n.coerceIn(1, 4)
        }
    }

    suspend fun setAutoOrganize(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[AUTO_ORGANIZE_KEY] = if (enabled) 1 else 0
        }
    }

    suspend fun setToolboxOpenInBrowser(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[TOOLBOX_BROWSER_KEY] = if (enabled) 1 else 0
        }
    }

    /** 回前台时是否自动识别剪贴板里的分享链接（默认开）。 */
    val clipboardDetect: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[CLIPBOARD_DETECT_KEY] != 0 // 默认开
    }

    suspend fun setClipboardDetect(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[CLIPBOARD_DETECT_KEY] = if (enabled) 1 else 0
        }
    }

    /** 主界面左右滑动手势是否切换页面（默认开；关掉后只能点底栏切页）。 */
    val swipeSwitchPages: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[SWIPE_SWITCH_KEY] != 0 // 默认开
    }

    suspend fun setSwipeSwitchPages(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SWIPE_SWITCH_KEY] = if (enabled) 1 else 0
        }
    }

    /** 上次选的保存清晰度（按 label 存，如 "1080P"；空串表示没选过 → 用最高档）。 */
    val preferredQuality: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[QUALITY_LABEL_KEY] ?: ""
    }

    suspend fun setPreferredQuality(label: String) {
        context.dataStore.edit { preferences ->
            preferences[QUALITY_LABEL_KEY] = label
        }
    }

    /** 自定义保存目录（SAF）；null 表示存到相册/视频库的默认位置。 */
    val customSaveTree: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[SAVE_TREE_KEY]?.takeIf { it.isNotBlank() }
    }

    suspend fun setCustomSaveTree(treeUri: String?) {
        context.dataStore.edit { preferences ->
            if (treeUri.isNullOrBlank()) preferences.remove(SAVE_TREE_KEY) else preferences[SAVE_TREE_KEY] = treeUri
        }
    }

    val newYearSeenDay: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[NEW_YEAR_SEEN_DAY_KEY]
    }

    suspend fun markNewYearSeen(dayKey: String) {
        context.dataStore.edit { preferences ->
            preferences[NEW_YEAR_SEEN_DAY_KEY] = dayKey
        }
    }
}

/** 存储值 → 档位。显式映射，枚举顺序变了也不会串档；未知值回落到柔光。 */
private fun storedToMaterial(value: Int): GlassMaterialLevel = when (value) {
    1 -> GlassMaterialLevel.LIQUID
    2 -> GlassMaterialLevel.FROSTED
    3 -> GlassMaterialLevel.NONE
    else -> GlassMaterialLevel.SOFT
}

private fun materialToStored(level: GlassMaterialLevel): Int = when (level) {
    GlassMaterialLevel.LIQUID -> 1
    GlassMaterialLevel.FROSTED -> 2
    GlassMaterialLevel.NONE -> 3
    GlassMaterialLevel.SOFT -> 0
}

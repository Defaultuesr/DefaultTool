package com.defaultuesr.defaulttool.i18n

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * 轻量多语言内核：以简体中文原文作为 key，按当前语言查表返回译文。
 * 翻译表以 JSON 形式随 APK 内置（assets/i18n/<lang>.json），全部离线，不联网。
 */
object Loc {
    /** 可选语言：跟随系统 + 5 种语言 */
    val LANGUAGE_CODES = listOf("system", "zh", "zh-Hant", "en", "ja", "ko")

    /** 语言名称（始终以该语言自身书写，便于用户识别） */
    val LANGUAGE_NATIVE_NAMES = mapOf(
        "system" to null,
        "zh" to "简体中文",
        "zh-Hant" to "繁體中文",
        "en" to "English",
        "ja" to "日本語",
        "ko" to "한국어"
    )

    /** 当前生效语言（zh / zh-Hant / en / ja / ko），为 Compose 状态，切换后自动重组 */
    var lang by mutableStateOf("zh")
        private set

    private var systemLang = "zh"
    private val tables = mutableMapOf<String, Map<String, String>>()
    private var loaded = false

    fun init(context: Context) {
        if (!loaded) {
            loaded = true
            listOf("en", "zh-Hant", "ja", "ko").forEach { loadTable(context, it) }
        }
        systemLang = resolveSystem(context)
    }

    /** 应用语言偏好：system / zh / zh-Hant / en / ja / ko */
    fun applyPreference(preference: String) {
        lang = if (preference == "system") systemLang else preference.takeIf { it in tables || it == "zh" } ?: "zh"
    }

    private fun loadTable(context: Context, code: String) {
        runCatching {
            val raw = context.assets.open("i18n/$code.json").bufferedReader().use { it.readText() }
            val obj = org.json.JSONObject(raw)
            val map = HashMap<String, String>(obj.length())
            obj.keys().forEach { key -> map[key] = obj.optString(key) }
            tables[code] = map
        }
    }

    private fun resolveSystem(context: Context): String {
        val locale = context.resources.configuration.locales[0]
        return when {
            locale.language == "zh" && (locale.country == "TW" || locale.country == "HK" || locale.country == "MO") -> "zh-Hant"
            locale.language == "zh" -> "zh"
            locale.language == "ja" -> "ja"
            locale.language == "ko" -> "ko"
            locale.language == "en" -> "en"
            else -> "en"
        }
    }

    /** 翻译纯文本（中文原文作为 key），缺失时回退中文原文 */
    fun t(key: String): String {
        if (lang == "zh") return key
        return tables[lang]?.get(key) ?: key
    }

    /** 翻译带占位符的模板并格式化，占位符使用 %s / %d / %.1f */
    fun f(key: String, vararg args: Any?): String {
        val pattern = t(key)
        return runCatching { String.format(pattern, *args) }.getOrElse { key }
    }

    /** 语言自称（设置页展示用），system 时返回当前系统语言名称 */
    fun displayName(code: String): String {
        if (code == "system") return t("跟随系统")
        return LANGUAGE_NATIVE_NAMES[code] ?: code
    }
}

import Foundation

/// 轻量多语言内核：以简体中文原文作为 key，从内置 i18n/<lang>.json 查表返回译文。
/// 全部离线，不联网。
enum L {
    static let languageCodes = ["system", "zh", "zh-Hant", "en", "ja", "ko"]
    static let nativeNames: [String: String] = [
        "zh": "简体中文",
        "zh-Hant": "繁體中文",
        "en": "English",
        "ja": "日本語",
        "ko": "한국어"
    ]

    /// 当前生效语言（zh / zh-Hant / en / ja / ko）
    static private(set) var current = "zh"
    private static var tables: [String: [String: String]] = [:]

    static func load() {
        guard tables.isEmpty else { return }
        for code in ["en", "zh-Hant", "ja", "ko"] {
            let url = Bundle.main.url(forResource: code, withExtension: "json", subdirectory: "i18n")
                ?? Bundle.main.url(forResource: code, withExtension: "json")
            if let url, let data = try? Data(contentsOf: url),
               let map = try? JSONSerialization.jsonObject(with: data) as? [String: String] {
                tables[code] = map
            }
        }
    }

    static func resolveSystem() -> String {
        let preferred = Locale.preferredLanguages.first ?? "zh-Hans"
        if preferred.hasPrefix("zh-Hant") || preferred.hasPrefix("zh-TW") || preferred.hasPrefix("zh-HK") || preferred.hasPrefix("zh-MO") {
            return "zh-Hant"
        }
        if preferred.hasPrefix("zh") { return "zh" }
        if preferred.hasPrefix("ja") { return "ja" }
        if preferred.hasPrefix("ko") { return "ko" }
        return "en"
    }

    /// 应用语言偏好：system / zh / zh-Hant / en / ja / ko
    static func apply(_ preference: String) {
        load()
        if preference == "system" {
            current = resolveSystem()
        } else if preference == "zh" || tables[preference] != nil {
            current = preference
        } else {
            current = "zh"
        }
    }

    static func displayName(_ code: String) -> String {
        if code == "system" { return t("跟随系统") }
        return nativeNames[code] ?? code
    }

    /// 翻译纯文本，缺失时回退中文原文
    static func t(_ key: String) -> String {
        if current == "zh" { return key }
        return tables[current]?[key] ?? key
    }

    /// 翻译带 %@ / %d / %.1f 占位符的模板并格式化
    static func f(_ key: String, _ args: Any...) -> String {
        // 与 Android 端统一使用 %s 作为对象占位符；Foundation 的格式化需要 %@
        let pattern = t(key).replacingOccurrences(of: "%s", with: "%@")
        let values: [CVarArg] = args.map { arg in
            if let string = arg as? String { return string }
            if let int = arg as? Int { return NSNumber(value: int) }
            if let int64 = arg as? Int64 { return NSNumber(value: int64) }
            if let double = arg as? Double { return NSNumber(value: double) }
            if let bool = arg as? Bool { return NSNumber(value: bool) }
            return String(describing: arg)
        }
        return String(format: pattern, arguments: values)
    }
}

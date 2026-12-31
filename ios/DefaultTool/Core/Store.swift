import SwiftUI
import UIKit

struct NoteItem: Identifiable, Codable, Equatable {
    var id: UUID = UUID()
    var title: String
    var content: String
    var updatedAt: Date = Date()
}

/// 本地偏好与轻量数据仓储，全部数据仅保存在设备本地，不联网、不上传。
final class ToolStore: ObservableObject {

    @Published var language: String {
        didSet {
            defaults.set(language, forKey: Keys.language)
            L.apply(language)
        }
    }
    @Published var appearance: String {
        didSet { defaults.set(appearance, forKey: Keys.appearance) }
    }
    @Published var accentHex: String {
        didSet { defaults.set(accentHex, forKey: Keys.accent) }
    }
    @Published var autoCopy: Bool {
        didSet { defaults.set(autoCopy, forKey: Keys.autoCopy) }
    }
    @Published var favorites: [String] {
        didSet { defaults.set(favorites, forKey: Keys.favorites) }
    }
    @Published var notes: [NoteItem] {
        didSet { saveNotes() }
    }
    @Published var recent: [String] {
        didSet { defaults.set(recent, forKey: Keys.recent) }
    }

    private let defaults = UserDefaults.standard

    private enum Keys {
        static let language = "dt_language"
        static let appearance = "dt_appearance"
        static let accent = "dt_accent"
        static let autoCopy = "dt_auto_copy"
        static let favorites = "dt_favorites"
        static let notes = "dt_notes"
        static let recent = "dt_recent"
    }

    struct AccentSwatch: Identifiable {
        let name: String
        let hex: String
        var id: String { hex }
    }

    static let accentPalette: [AccentSwatch] = [
        AccentSwatch(name: L.t("暮紫"), hex: "#6B5CE7"),
        AccentSwatch(name: L.t("海蓝"), hex: "#2F6FED"),
        AccentSwatch(name: L.t("青碧"), hex: "#0EA5A4"),
        AccentSwatch(name: L.t("森绿"), hex: "#2E9E5B"),
        AccentSwatch(name: L.t("琥珀"), hex: "#E08A1E"),
        AccentSwatch(name: L.t("珊瑚"), hex: "#E5574F"),
        AccentSwatch(name: L.t("玫红"), hex: "#D9468F"),
        AccentSwatch(name: L.t("石墨"), hex: "#5B6472")
    ]

    init() {
        let savedLanguage = defaults.string(forKey: Keys.language) ?? "system"
        language = savedLanguage
        L.apply(savedLanguage)
        appearance = defaults.string(forKey: Keys.appearance) ?? "system"
        accentHex = defaults.string(forKey: Keys.accent) ?? "#6B5CE7"
        autoCopy = defaults.object(forKey: Keys.autoCopy) as? Bool ?? true
        favorites = defaults.stringArray(forKey: Keys.favorites) ?? []
        recent = defaults.stringArray(forKey: Keys.recent) ?? []
        if let data = defaults.data(forKey: Keys.notes),
           let decoded = try? JSONDecoder().decode([NoteItem].self, from: data) {
            notes = decoded
        } else {
            notes = []
        }
    }

    var accentColor: Color { Color(hex: accentHex) }

    var colorScheme: ColorScheme? {
        switch appearance {
        case "light": return .light
        case "dark": return .dark
        default: return nil
        }
    }

    private func saveNotes() {
        if let data = try? JSONEncoder().encode(notes) {
            defaults.set(data, forKey: Keys.notes)
        }
    }

    func isFavorite(_ route: ToolRoute) -> Bool { favorites.contains(route.rawValue) }

    func toggleFavorite(_ route: ToolRoute) {
        if let index = favorites.firstIndex(of: route.rawValue) {
            favorites.remove(at: index)
        } else {
            favorites.append(route.rawValue)
        }
    }

    func markRecent(_ route: ToolRoute) {
        var list = recent.filter { $0 != route.rawValue }
        list.insert(route.rawValue, at: 0)
        if list.count > 8 { list = Array(list.prefix(8)) }
        recent = list
    }

    func addNote(title: String, content: String, editing: NoteItem? = nil) {
        if var existing = editing, let index = notes.firstIndex(where: { $0.id == existing.id }) {
            existing.title = title
            existing.content = content
            existing.updatedAt = Date()
            notes[index] = existing
        } else {
            notes.insert(NoteItem(title: title, content: content), at: 0)
        }
    }

    func deleteNote(_ note: NoteItem) {
        notes.removeAll { $0.id == note.id }
    }

    func resetAll() {
        appearance = "system"
        accentHex = "#6B5CE7"
        autoCopy = true
        favorites = []
        recent = []
        notes = []
    }
}

extension Color {
    init(hex: String) {
        let cleaned = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var value: UInt64 = 0
        Scanner(string: cleaned).scanHexInt64(&value)
        let r, g, b, a: Double
        switch cleaned.count {
        case 8:
            r = Double((value >> 24) & 0xFF) / 255
            g = Double((value >> 16) & 0xFF) / 255
            b = Double((value >> 8) & 0xFF) / 255
            a = Double(value & 0xFF) / 255
        case 6:
            r = Double((value >> 16) & 0xFF) / 255
            g = Double((value >> 8) & 0xFF) / 255
            b = Double(value & 0xFF) / 255
            a = 1
        default:
            r = 0.42; g = 0.36; b = 0.91; a = 1
        }
        self.init(.sRGB, red: r, green: g, blue: b, opacity: a)
    }
}

extension Color {
    var hexString: String {
        let uiColor = UIColor(self)
        var r: CGFloat = 0, g: CGFloat = 0, b: CGFloat = 0, a: CGFloat = 0
        uiColor.getRed(&r, green: &g, blue: &b, alpha: &a)
        return String(format: "#%02X%02X%02X", Int(round(r * 255)), Int(round(g * 255)), Int(round(b * 255)))
    }
}

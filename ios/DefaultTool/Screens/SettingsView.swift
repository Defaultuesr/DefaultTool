import SwiftUI
import UIKit

struct SettingsView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var toast: String?
    @State private var showResetConfirm = false

    private var appVersion: String {
        let bundle = Bundle.main
        let version = bundle.infoDictionary?["CFBundleShortVersionString"] as? String ?? "1.0.0"
        let build = bundle.infoDictionary?["CFBundleVersion"] as? String ?? "1"
        return "\(version) (\(build))"
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 14) {
                    languageCard
                    appearanceCard
                    accentCard
                    generalCard
                    aboutCard
                }
                .pagePadding()
            }
            .background(Color(.systemGroupedBackground))
            .navigationTitle(L.t("设置"))
            .toast($toast)
            .confirmationDialog(L.t("清除全部本地数据？"), isPresented: $showResetConfirm, titleVisibility: .visible) {
                Button(L.t("清除"), role: .destructive) {
                    store.resetAll()
                    toast = L.t("已恢复默认设置")
                }
                Button(L.t("取消"), role: .cancel) {}
            } message: {
                Text(L.t("将清空收藏、最近使用、便签与外观设置，文件不会被删除。"))
            }
        }
    }

    private var languageCard: some View {
        SectionCard(title: L.t("语言"), icon: "globe") {
            Picker(L.t("语言"), selection: Binding(
                get: { store.language },
                set: { store.language = $0 }
            )) {
                ForEach(L.languageCodes, id: \.self) { code in
                    Text(L.displayName(code)).tag(code)
                }
            }
            .pickerStyle(.menu)
            .tint(store.accentColor)
            Text(L.t("支持 简体中文、繁體中文、English、日本語、한국어"))
                .font(.caption)
                .foregroundStyle(.secondary)
        }
    }

    private var appearanceCard: some View {
        SectionCard(title: L.t("外观"), icon: "circle.lefthalf.filled") {
            Picker(L.t("外观模式"), selection: Binding(
                get: { store.appearance },
                set: { store.appearance = $0 }
            )) {
                Text(L.t("跟随系统")).tag("system")
                Text(L.t("浅色")).tag("light")
                Text(L.t("深色")).tag("dark")
            }
            .pickerStyle(.segmented)
        }
    }

    private var accentCard: some View {
        SectionCard(title: L.t("主题色"), icon: "paintpalette") {
            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 14), count: 4), spacing: 14) {
                ForEach(ToolStore.accentPalette) { item in
                    Button {
                        store.accentHex = item.hex
                    } label: {
                        VStack(spacing: 6) {
                            ZStack {
                                Circle()
                                    .fill(Color(hex: item.hex))
                                    .frame(width: 44, height: 44)
                                if store.accentHex.uppercased() == item.hex.uppercased() {
                                    Image(systemName: "checkmark")
                                        .font(.subheadline.weight(.bold))
                                        .foregroundStyle(.white)
                                }
                            }
                            .overlay(
                                Circle()
                                    .stroke(store.accentColor.opacity(store.accentHex.uppercased() == item.hex.uppercased() ? 0.35 : 0), lineWidth: 3)
                                    .padding(-4)
                            )
                            Text(item.name)
                                .font(.caption2)
                                .foregroundStyle(.secondary)
                        }
                    }
                    .buttonStyle(.plain)
                }
            }
            Divider()
            ColorPicker(L.t("自定义主题色"), selection: Binding(
                get: { Color(hex: store.accentHex) },
                set: { store.accentHex = $0.hexString }
            ), supportsOpacity: false)
            Text(L.f("当前色值：%s", store.accentHex.uppercased()))
                .font(.caption)
                .foregroundStyle(.secondary)
        }
    }

    private var generalCard: some View {
        SectionCard(title: L.t("通用"), icon: "gearshape") {
            Toggle(isOn: Binding(
                get: { store.autoCopy },
                set: { store.autoCopy = $0 }
            )) {
                VStack(alignment: .leading, spacing: 2) {
                    Text(L.t("转换结果自动复制"))
                    Text(L.t("生成 Base64、哈希、AES、JSON 后写入剪贴板"))
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
            }
            .tint(store.accentColor)
            Divider()
            NavigationLink {
                NotesView()
                    .navigationTitle(L.t("便签"))
                    .navigationBarTitleDisplayMode(.inline)
            } label: {
                HStack {
                    Label(L.t("本地便签"), systemImage: "note.text")
                    Spacer()
                    Text(L.f("%d 条", store.notes.count))
                        .foregroundStyle(.secondary)
                    Image(systemName: "chevron.right")
                        .font(.caption.weight(.semibold))
                        .foregroundStyle(.tertiary)
                }
            }
            .buttonStyle(.plain)
            Divider()
            NavigationLink {
                FileHashView()
                    .navigationTitle(L.t("文件校验"))
                    .navigationBarTitleDisplayMode(.inline)
            } label: {
                HStack {
                    Label(L.t("文件哈希校验"), systemImage: "checkmark.shield")
                    Spacer()
                    Image(systemName: "chevron.right")
                        .font(.caption.weight(.semibold))
                        .foregroundStyle(.tertiary)
                }
            }
            .buttonStyle(.plain)
        }
    }

    private var aboutCard: some View {
        SectionCard(title: L.t("关于"), icon: "info.circle") {
            KeyValueRow(label: L.t("应用名称"), value: "DefaultTool")
            Divider()
            KeyValueRow(label: L.t("版本"), value: appVersion)
            Divider()
            KeyValueRow(label: L.t("包名"), value: Bundle.main.bundleIdentifier ?? "com.defaultuesr.defaulttool")
            Divider()
            KeyValueRow(label: L.t("平台"), value: "iOS 16.0+（SwiftUI）")
            Divider()
            Link(destination: URL(string: "https://github.com/Defaultuesr/DefaultTool")!) {
                HStack {
                    Label(L.t("GitHub 开源仓库"), systemImage: "link")
                    Spacer()
                    Image(systemName: "arrow.up.right.square")
                        .foregroundStyle(.tertiary)
                }
            }
            .buttonStyle(.plain)
            Divider()
            Button(role: .destructive) {
                showResetConfirm = true
            } label: {
                Label(L.t("清除本地数据"), systemImage: "trash")
            }
            .buttonStyle(.plain)
            Text(L.t("iOS 版与 Android 版共享同一套离线工具能力：Android 端使用 MIUIX Compose 全组件构建，iOS 端基于 SwiftUI 复刻相同功能。所有计算、解析与哈希均在设备本地完成，不收集任何隐私数据。"))
                .font(.caption)
                .foregroundStyle(.secondary)
        }
    }
}

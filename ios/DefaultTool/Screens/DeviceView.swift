import SwiftUI

// MARK: - 设备 Tab

struct DeviceView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var toast: String?

    private var storage: (total: Int64, available: Int64)? { DeviceTools.storageInfo() }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 14) {
                    deviceHeader

                    if let storage, storage.total > 0 {
                        SectionCard(title: L.t("存储空间"), icon: "internaldrive") {
                            let used = storage.total - storage.available
                            let ratio = Double(used) / Double(storage.total)
                            ProgressView(value: min(max(ratio, 0), 1))
                                .tint(store.accentColor)
                            HStack {
                                Label(L.f("已用 %s", TextTools.formatBytes(used)), systemImage: "circle.fill")
                                    .font(.caption)
                                    .foregroundStyle(.secondary)
                                Spacer()
                                Text(L.f("共 %s", TextTools.formatBytes(storage.total)))
                                    .font(.caption)
                                    .foregroundStyle(.secondary)
                            }
                        }
                    }

                    SectionCard(title: L.t("快捷入口"), icon: "square.grid.2x2") {
                        LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 12), count: 4), spacing: 14) {
                            NavigationLink {
                                DeviceInfoView()
                            } label: {
                                DeviceQuickTile(title: L.t("设备信息"), icon: "info.circle", color: store.accentColor)
                            }
                            .buttonStyle(.plain)
                            NavigationLink {
                                ShortcutsView()
                            } label: {
                                DeviceQuickTile(title: L.t("系统设置"), icon: "gearshape", color: store.accentColor)
                            }
                            .buttonStyle(.plain)
                            NavigationLink {
                                NetworkInfoView()
                            } label: {
                                DeviceQuickTile(title: L.t("网络信息"), icon: "wifi", color: store.accentColor)
                            }
                            .buttonStyle(.plain)
                            NavigationLink {
                                FilesView()
                            } label: {
                                DeviceQuickTile(title: L.t("文件管理"), icon: "folder", color: store.accentColor)
                            }
                            .buttonStyle(.plain)
                        }
                    }

                    SectionCard(title: L.t("关于本机"), icon: "iphone") {
                        KeyValueRow(label: L.t("设备型号"), value: DeviceTools.marketingName(DeviceTools.machineIdentifier()))
                        Divider()
                        KeyValueRow(label: L.t("系统版本"), value: "\(UIDevice.current.systemName) \(UIDevice.current.systemVersion)")
                        Divider()
                        KeyValueRow(label: L.t("应用版本"), value: appVersion)
                    }
                }
                .pagePadding()
            }
            .background(Color(.systemGroupedBackground))
            .navigationTitle(L.t("设备"))
            .toast($toast)
        }
    }

    private var appVersion: String {
        let bundle = Bundle.main
        let version = bundle.infoDictionary?["CFBundleShortVersionString"] as? String ?? "1.0.0"
        let build = bundle.infoDictionary?["CFBundleVersion"] as? String ?? "1"
        return "\(version) (\(build))"
    }

    private var deviceHeader: some View {
        HStack(spacing: 14) {
            ZStack {
                RoundedRectangle(cornerRadius: 18, style: .continuous)
                    .fill(store.accentColor.opacity(0.16))
                    .frame(width: 60, height: 60)
                Image(systemName: "iphone")
                    .font(.title2)
                    .foregroundStyle(store.accentColor)
            }
            VStack(alignment: .leading, spacing: 4) {
                Text(UIDevice.current.name)
                    .font(.headline)
                    .lineLimit(1)
                Text("\(DeviceTools.marketingName(DeviceTools.machineIdentifier())) · \(UIDevice.current.systemName) \(UIDevice.current.systemVersion)")
                    .font(.footnote)
                    .foregroundStyle(.secondary)
            }
            Spacer(minLength: 0)
        }
        .padding(16)
        .background(
            RoundedRectangle(cornerRadius: 22, style: .continuous)
                .fill(Color(.secondarySystemGroupedBackground))
        )
    }
}

struct DeviceQuickTile: View {
    let title: String
    let icon: String
    let color: Color

    var body: some View {
        VStack(spacing: 8) {
            ZStack {
                RoundedRectangle(cornerRadius: 14, style: .continuous)
                    .fill(color.opacity(0.14))
                    .frame(width: 50, height: 50)
                Image(systemName: icon)
                    .font(.title3)
                    .foregroundStyle(color)
            }
            Text(title)
                .font(.caption)
                .foregroundStyle(.primary)
                .lineLimit(1)
                .minimumScaleFactor(0.8)
        }
        .frame(maxWidth: .infinity)
    }
}

// MARK: - 设备信息

struct DeviceInfoView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var rows: [InfoRow] = []
    @State private var toast: String?

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("硬件与系统"), icon: "cpu") {
                ForEach(rows.indices, id: \.self) { index in
                    KeyValueRow(label: rows[index].label, value: rows[index].value)
                    if index < rows.count - 1 { Divider() }
                }
            }
            SecondaryButton(title: L.t("复制全部信息"), icon: "doc.on.doc") {
                let text = rows.map { "\($0.label)：\($0.value)" }.joined(separator: "\n")
                UIPasteboard.general.string = text
                toast = L.t("已复制全部设备信息")
            }
        }
        .toast($toast)
        .onAppear {
            if rows.isEmpty {
                rows = DeviceTools.deviceInfo()
            }
        }
    }
}

// MARK: - 系统设置入口

struct ShortcutsView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var toast: String?

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("系统设置页面"), icon: "gearshape") {
                ForEach(DeviceTools.shortcuts.indices, id: \.self) { index in
                    let shortcut = DeviceTools.shortcuts[index]
                    Button {
                        DeviceTools.openShortcut(shortcut) { success in
                            if !success {
                                toast = L.f("无法打开「%s」，已尝试跳转应用设置", shortcut.title)
                            }
                        }
                    } label: {
                        HStack(spacing: 12) {
                            ZStack {
                                RoundedRectangle(cornerRadius: 10, style: .continuous)
                                    .fill(store.accentColor.opacity(0.14))
                                    .frame(width: 38, height: 38)
                                Image(systemName: shortcut.icon)
                                    .font(.subheadline.weight(.semibold))
                                    .foregroundStyle(store.accentColor)
                            }
                            VStack(alignment: .leading, spacing: 2) {
                                Text(shortcut.title)
                                    .font(.subheadline.weight(.medium))
                                    .foregroundStyle(.primary)
                                Text(shortcut.summary)
                                    .font(.caption)
                                    .foregroundStyle(.secondary)
                            }
                            Spacer()
                            Image(systemName: "arrow.up.right.square")
                                .font(.footnote)
                                .foregroundStyle(.tertiary)
                        }
                        .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                    if index < DeviceTools.shortcuts.count - 1 { Divider() }
                }
                Text(L.t("部分入口使用系统私有设置链接，若系统限制会自动回退到本应用设置页面。"))
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
        }
        .toast($toast)
    }
}

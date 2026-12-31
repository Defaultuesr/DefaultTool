import SwiftUI
import UIKit

// MARK: - 文件 Tab

struct FilesView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var current: URL = FileTools.documents
    @State private var entries: [FileEntry] = []
    @State private var selected: FileEntry?
    @State private var pendingDelete: FileEntry?
    @State private var showNewFolder = false
    @State private var newFolderName = ""

    private var relativePath: String { FileTools.relativePath(for: current) }
    private var canGoUp: Bool { current.path != FileTools.documents.path }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 14) {
                    pathBar

                    if entries.isEmpty {
                        SectionCard(title: L.t("空目录")) {
                            Text(L.t("这里还没有文件。可以在工具页生成图片或在此新建文件夹，也可通过「文件」App 的 DefaultTool 目录拷入文件。"))
                                .font(.subheadline)
                                .foregroundStyle(.secondary)
                        }
                    } else {
                        SectionCard(title: L.f("%d 个项目", entries.count), icon: "folder") {
                            ForEach(entries) { entry in
                                fileRow(entry)
                                if entry.id != entries.last?.id { Divider() }
                            }
                        }
                    }
                }
                .pagePadding()
            }
            .background(Color(.systemGroupedBackground))
            .navigationTitle(L.t("文件"))
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button {
                        newFolderName = ""
                        showNewFolder = true
                    } label: {
                        Image(systemName: "folder.badge.plus")
                    }
                    .tint(store.accentColor)
                }
            }
            .refreshable { reload() }
            .onAppear { reload() }
            .newFolderPrompt(show: $showNewFolder, name: $newFolderName) {
                createFolder()
            }
            .sheet(item: $selected) { entry in
                FileDetailSheet(entry: entry)
                    .environmentObject(store)
            }
            .confirmationDialog(
                L.f("删除「%s」？", pendingDelete?.name ?? ""),
                isPresented: Binding(
                    get: { pendingDelete != nil },
                    set: { if !$0 { pendingDelete = nil } }
                ),
                titleVisibility: .visible
            ) {
                Button(L.t("删除"), role: .destructive) {
                    if let target = pendingDelete, FileTools.delete(target.url) {
                        reload()
                    }
                    pendingDelete = nil
                }
                Button(L.t("取消"), role: .cancel) { pendingDelete = nil }
            } message: {
                Text(L.t("删除后无法恢复。"))
            }
        }
    }

    private var pathBar: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 8) {
                Image(systemName: "folder.fill")
                    .foregroundStyle(store.accentColor)
                Text(relativePath)
                    .font(.system(.footnote, design: .monospaced))
                    .lineLimit(1)
                    .truncationMode(.middle)
                Spacer(minLength: 0)
            }
            HStack(spacing: 10) {
                Button {
                    if canGoUp { current = current.deletingLastPathComponent() }
                } label: {
                    Label(L.t("上一级"), systemImage: "arrow.up")
                        .font(.footnote.weight(.medium))
                }
                .buttonStyle(.bordered)
                .controlSize(.small)
                .disabled(!canGoUp)

                Button {
                    current = ImageTools.outputDirectory
                } label: {
                    Label(L.t("输出目录"), systemImage: "tray.and.arrow.down")
                        .font(.footnote.weight(.medium))
                }
                .buttonStyle(.bordered)
                .controlSize(.small)

                Spacer()
            }
        }
        .padding(14)
        .background(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .fill(Color(.secondarySystemGroupedBackground))
        )
    }

    private func fileRow(_ entry: FileEntry) -> some View {
        Button {
            if entry.isDirectory {
                current = entry.url
            } else {
                selected = entry
            }
        } label: {
            HStack(spacing: 12) {
                ZStack {
                    RoundedRectangle(cornerRadius: 10, style: .continuous)
                        .fill(store.accentColor.opacity(0.12))
                        .frame(width: 38, height: 38)
                    Image(systemName: icon(for: entry))
                        .font(.subheadline.weight(.semibold))
                        .foregroundStyle(store.accentColor)
                }
                VStack(alignment: .leading, spacing: 2) {
                    Text(entry.name)
                        .font(.subheadline.weight(.medium))
                        .foregroundStyle(.primary)
                        .lineLimit(1)
                        .truncationMode(.middle)
                    Text(entry.isDirectory ? L.t("文件夹") : "\(TextTools.formatBytes(entry.size)) · \(formatted(entry.modified))")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                Spacer()
                Image(systemName: entry.isDirectory ? "chevron.right" : "chevron.left.forwardslash.chevron.right")
                    .font(.caption)
                    .foregroundStyle(.tertiary)
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .contextMenu {
            Button(role: .destructive) {
                pendingDelete = entry
            } label: {
                Label(L.t("删除"), systemImage: "trash")
            }
            Button {
                UIPasteboard.general.string = entry.url.path
            } label: {
                Label(L.t("复制路径"), systemImage: "doc.on.doc")
            }
        }
    }

    private func icon(for entry: FileEntry) -> String {
        if entry.isDirectory { return "folder.fill" }
        let ext = entry.url.pathExtension.lowercased()
        switch ext {
        case "png", "jpg", "jpeg", "heic", "gif", "webp": return "photo"
        case "txt", "md", "json", "xml", "log": return "doc.text"
        case "zip", "rar", "7z", "gz": return "doc.zipper"
        default: return "doc"
        }
    }

    private func formatted(_ date: Date) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "MM-dd HH:mm"
        return formatter.string(from: date)
    }

    private func reload() {
        entries = FileTools.list(current)
    }

    private func createFolder() {
        if FileTools.createFolder(in: current, name: newFolderName) != nil {
            reload()
        }
    }
}

// MARK: - 新建文件夹弹窗

struct NewFolderAlertModifier: ViewModifier {
    @Binding var isPresented: Bool
    @Binding var name: String
    let onConfirm: () -> Void

    func body(content: Content) -> some View {
        content.alert(L.t("新建文件夹"), isPresented: $isPresented) {
            TextField(L.t("文件夹名称"), text: $name)
            Button(L.t("创建")) { onConfirm() }
            Button(L.t("取消"), role: .cancel) {}
        }
    }
}

extension View {
    func newFolderPrompt(show: Binding<Bool>, name: Binding<String>, onConfirm: @escaping () -> Void) -> some View {
        modifier(NewFolderAlertModifier(isPresented: show, name: name, onConfirm: onConfirm))
    }
}

// MARK: - 文件详情

struct FileDetailSheet: View {
    let entry: FileEntry
    @EnvironmentObject private var store: ToolStore
    @Environment(\.dismiss) private var dismiss
    @State private var hashes: [(name: String, value: String)] = []
    @State private var working = false
    @State private var toast: String?

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 14) {
                    SectionCard(title: L.t("基础信息"), icon: "doc.text") {
                        KeyValueRow(label: L.t("名称"), value: entry.name)
                        Divider()
                        KeyValueRow(label: L.t("大小"), value: TextTools.formatBytes(entry.size))
                        Divider()
                        KeyValueRow(label: L.t("路径"), value: FileTools.relativePath(for: entry.url))
                        Divider()
                        KeyValueRow(label: L.t("修改时间"), value: formattedDate(entry.modified))
                    }

                    SectionCard(title: L.t("哈希校验"), icon: "number") {
                        AccentButton(title: working ? L.t("计算中…") : L.t("计算 MD5 / SHA-1 / SHA-256 / SHA-512"), icon: "lock.shield", disabled: working) {
                            computeHashes()
                        }
                        ForEach(hashes.indices, id: \.self) { index in
                            ResultBox(title: hashes[index].name, text: hashes[index].value)
                        }
                    }
                }
                .pagePadding()
            }
            .background(Color(.systemGroupedBackground))
            .navigationTitle(L.t("文件详情"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(L.t("完成")) { dismiss() }
                }
            }
            .toast($toast)
        }
    }

    private func formattedDate(_ date: Date) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
        return formatter.string(from: date)
    }

    private func computeHashes() {
        working = true
        let url = entry.url
        Task.detached(priority: .userInitiated) {
            var output: [(name: String, value: String)] = []
            for algorithm in FileTools.hashAlgorithms {
                let value = FileTools.hashFile(url, algorithm: algorithm)
                output.append((algorithm, value))
            }
            await MainActor.run {
                hashes = output
                working = false
            }
        }
    }
}

// MARK: - 文件校验工具页

struct FileHashView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var files: [URL] = []
    @State private var selectedName = L.t("暂无文件")
    @State private var selectedURL: URL?
    @State private var results: [String: String] = [:]
    @State private var working = false
    @State private var toast: String?

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("选择文件"), icon: "folder") {
                if files.isEmpty {
                    Text(L.t("未在「内部存储」或「DefaultTool输出」中找到文件。可先在文件页或图像工具中生成文件。"))
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                } else {
                    MenuPicker(
                        label: L.t("文件"),
                        options: files.map { $0.lastPathComponent },
                        selection: Binding(
                            get: { selectedName },
                            set: { name in
                                selectedName = name
                                selectedURL = files.first { $0.lastPathComponent == name }
                            }
                        )
                    )
                }
                AccentButton(title: working ? L.t("计算中…") : L.t("计算全部摘要"), icon: "number", disabled: selectedURL == nil || working) {
                    compute()
                }
            }

            if !results.isEmpty {
                ForEach(TextTools.hashAlgorithms, id: \.self) { algorithm in
                    if let value = results[algorithm] {
                        ResultBox(title: algorithm, text: value)
                    }
                }
            }
        }
        .toast($toast)
        .onAppear { loadFiles() }
    }

    private func loadFiles() {
        var list: [URL] = []
        let manager = FileManager.default
        for directory in [FileTools.documents, ImageTools.outputDirectory] {
            if let urls = try? manager.contentsOfDirectory(
                at: directory,
                includingPropertiesForKeys: [.isRegularFileKey],
                options: [.skipsHiddenFiles]
            ) {
                for url in urls {
                    let values = try? url.resourceValues(forKeys: [.isRegularFileKey])
                    if values?.isRegularFile == true {
                        list.append(url)
                    }
                }
            }
        }
        files = list
        if selectedURL == nil, let first = list.first {
            selectedURL = first
            selectedName = first.lastPathComponent
        }
    }

    private func compute() {
        guard let url = selectedURL else { return }
        working = true
        results = [:]
        Task.detached(priority: .userInitiated) {
            var output: [String: String] = [:]
            for algorithm in FileTools.hashAlgorithms {
                output[algorithm] = FileTools.hashFile(url, algorithm: algorithm)
            }
            await MainActor.run {
                results = output
                working = false
            }
        }
    }
}

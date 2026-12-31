import SwiftUI
import UIKit

struct NoteEditorTarget: Identifiable {
    let id = UUID()
    var note: NoteItem?
}

struct NotesView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var editorTarget: NoteEditorTarget?
    @State private var toast: String?
    @State private var pendingDelete: NoteItem?

    private var dateFormatter: DateFormatter {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd HH:mm"
        return formatter
    }

    var body: some View {
        ToolPage {
            if store.notes.isEmpty {
                SectionCard(title: L.t("还没有便签"), icon: "note.text") {
                    Text(L.t("点击下方按钮新建一条便签，标题与正文仅保存在本机，不会联网。"))
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                }
            } else {
                ForEach(store.notes) { note in
                    NoteCard(
                        note: note,
                        dateText: dateFormatter.string(from: note.updatedAt),
                        onEdit: { editorTarget = NoteEditorTarget(note: note) },
                        onCopy: {
                            UIPasteboard.general.string = note.content.isEmpty ? note.title : "\(note.title)\n\(note.content)"
                            toast = L.t("已复制到剪贴板")
                        },
                        onDelete: { pendingDelete = note }
                    )
                }
            }

            AccentButton(title: L.t("新建便签"), icon: "square.and.pencil") {
                editorTarget = NoteEditorTarget(note: nil)
            }
        }
        .toast($toast)
        .sheet(item: $editorTarget) { target in
            NoteEditorSheet(note: target.note)
                .environmentObject(store)
        }
        .confirmationDialog(
            L.f("删除便签「%s」？", pendingDelete?.title ?? ""),
            isPresented: Binding(
                get: { pendingDelete != nil },
                set: { if !$0 { pendingDelete = nil } }
            ),
            titleVisibility: .visible
        ) {
            Button(L.t("删除"), role: .destructive) {
                if let target = pendingDelete {
                    store.deleteNote(target)
                }
                pendingDelete = nil
            }
            Button(L.t("取消"), role: .cancel) { pendingDelete = nil }
        }
    }
}

struct NoteCard: View {
    let note: NoteItem
    let dateText: String
    let onEdit: () -> Void
    let onCopy: () -> Void
    let onDelete: () -> Void

    var body: some View {
        SectionCard {
            HStack(alignment: .top) {
                VStack(alignment: .leading, spacing: 6) {
                    Text(note.title.isEmpty ? L.t("未命名便签") : note.title)
                        .font(.headline)
                    if !note.content.isEmpty {
                        Text(note.content)
                            .font(.subheadline)
                            .foregroundStyle(.secondary)
                            .lineLimit(4)
                            .fixedSize(horizontal: false, vertical: true)
                    }
                    Text(dateText)
                        .font(.caption2)
                        .foregroundStyle(.tertiary)
                }
                Spacer(minLength: 8)
                Menu {
                    Button {
                        onEdit()
                    } label: {
                        Label(L.t("编辑"), systemImage: "pencil")
                    }
                    Button {
                        onCopy()
                    } label: {
                        Label(L.t("复制内容"), systemImage: "doc.on.doc")
                    }
                    Button(role: .destructive) {
                        onDelete()
                    } label: {
                        Label(L.t("删除"), systemImage: "trash")
                    }
                } label: {
                    Image(systemName: "ellipsis.circle")
                        .font(.title3)
                        .foregroundStyle(.secondary)
                }
            }
        }
        .contentShape(Rectangle())
        .onTapGesture { onEdit() }
    }
}

struct NoteEditorSheet: View {
    @EnvironmentObject private var store: ToolStore
    @Environment(\.dismiss) private var dismiss
    let note: NoteItem?

    @State private var title = ""
    @State private var content = ""

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 14) {
                    SectionCard(title: L.t("标题")) {
                        TextField(L.t("给便签起个标题"), text: $title)
                            .inputBox()
                    }
                    SectionCard(title: L.t("内容")) {
                        MultiLineInput(placeholder: L.t("写点什么…"), text: $content, minHeight: 180, monospaced: false)
                    }
                }
                .pagePadding()
            }
            .background(Color(.systemGroupedBackground))
            .navigationTitle(note == nil ? L.t("新建便签") : L.t("编辑便签"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(L.t("取消")) { dismiss() }
                }
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(L.t("保存")) {
                        let trimmedTitle = title.trimmingCharacters(in: .whitespacesAndNewlines)
                        store.addNote(
                            title: trimmedTitle.isEmpty ? L.t("未命名便签") : trimmedTitle,
                            content: content,
                            editing: note
                        )
                        dismiss()
                    }
                    .fontWeight(.semibold)
                }
            }
            .onAppear {
                if let note {
                    title = note.title
                    content = note.content
                }
            }
        }
    }
}

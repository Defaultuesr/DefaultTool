import SwiftUI

struct ToolGroup: Identifiable {
    let category: ToolCategory
    let routes: [ToolRoute]
    var id: String { category.id }
}

struct ToolsView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var query = ""
    @State private var favoritesOnly = false

    private var filtered: [ToolRoute] {
        let keyword = query.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        return ToolRoute.allCases.filter { route in
            if favoritesOnly && !store.isFavorite(route) { return false }
            if keyword.isEmpty { return true }
            return route.title.lowercased().contains(keyword)
                || route.subtitle.lowercased().contains(keyword)
                || route.category.title.localizedCaseInsensitiveContains(keyword)
        }
    }

    private var groups: [ToolGroup] {
        ToolCategory.allCases.compactMap { category in
            let routes = filtered.filter { $0.category == category }
            return routes.isEmpty ? nil : ToolGroup(category: category, routes: routes)
        }
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 14) {
                    Toggle(isOn: $favoritesOnly) {
                        Label(L.t("仅看收藏"), systemImage: "star.fill")
                            .font(.subheadline)
                    }
                    .tint(store.accentColor)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 10)
                    .background(
                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                            .fill(Color(.secondarySystemGroupedBackground))
                    )

                    if groups.isEmpty {
                        SectionCard(title: L.t("暂无工具")) {
                            Text(favoritesOnly
                                 ? L.t("还没有收藏任何工具，点击工具右侧的星标即可收藏。")
                                 : L.t("没有匹配的工具。"))
                                .font(.subheadline)
                                .foregroundStyle(.secondary)
                        }
                    }

                    ForEach(groups) { group in
                        SectionCard(title: "\(group.category.title) · \(group.routes.count)", icon: group.category.icon) {
                            ToolRowList(routes: group.routes, showFavorite: true)
                        }
                    }
                }
                .pagePadding()
            }
            .background(Color(.systemGroupedBackground))
            .navigationTitle(L.t("工具"))
            .navigationDestination(for: ToolRoute.self) { route in
                ToolDetailView(route: route)
            }
            .searchable(text: $query, prompt: L.t("搜索工具名称或功能"))
            .scrollDismissesKeyboard(.interactively)
        }
    }
}

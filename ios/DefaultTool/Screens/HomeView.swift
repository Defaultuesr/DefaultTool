import SwiftUI

struct HomeView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var query = ""

    private var searchResults: [ToolRoute] {
        let keyword = query.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        guard !keyword.isEmpty else { return [] }
        return ToolRoute.allCases.filter {
            $0.title.lowercased().contains(keyword)
                || $0.subtitle.lowercased().contains(keyword)
                || $0.category.title.localizedCaseInsensitiveContains(keyword)
        }
    }

    private var favoriteRoutes: [ToolRoute] {
        store.favorites.compactMap { ToolRoute(rawValue: $0) }
    }

    private var recentRoutes: [ToolRoute] {
        store.recent.compactMap { ToolRoute(rawValue: $0) }
    }

    private var greeting: String {
        let hour = Calendar.current.component(.hour, from: Date())
        switch hour {
        case 5..<11: return L.t("早上好")
        case 11..<14: return L.t("中午好")
        case 14..<18: return L.t("下午好")
        default: return L.t("晚上好")
        }
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 14) {
                    searchField

                    if !query.trimmingCharacters(in: .whitespaces).isEmpty {
                        if searchResults.isEmpty {
                            SectionCard(title: L.t("搜索结果")) {
                                Text(L.t("没有找到匹配的工具，换个关键词试试。"))
                                    .font(.subheadline)
                                    .foregroundStyle(.secondary)
                            }
                        } else {
                            SectionCard(title: L.f("搜索结果 · %d", searchResults.count)) {
                                ToolRowList(routes: searchResults, showFavorite: true)
                            }
                        }
                    } else {
                        banner
                        quickGrid

                        if !recentRoutes.isEmpty {
                            SectionCard(title: L.t("最近使用"), icon: "clock.arrow.circlepath") {
                                ToolRowList(routes: Array(recentRoutes.prefix(5)), showFavorite: false)
                            }
                        }

                        if !favoriteRoutes.isEmpty {
                            SectionCard(title: L.t("我的收藏"), icon: "star.fill") {
                                ToolRowList(routes: favoriteRoutes, showFavorite: true)
                            }
                        }

                        ForEach(ToolCategory.allCases) { category in
                            let routes = ToolRoute.tools(in: category)
                            if !routes.isEmpty {
                                SectionCard(title: "\(category.title) · \(routes.count)", icon: category.icon) {
                                    ToolRowList(routes: routes, showFavorite: true)
                                }
                            }
                        }
                    }
                }
                .pagePadding()
            }
            .background(Color(.systemGroupedBackground))
            .navigationTitle("DefaultTool")
            .navigationBarTitleDisplayMode(.large)
            .navigationDestination(for: ToolRoute.self) { route in
                ToolDetailView(route: route)
            }
            .scrollDismissesKeyboard(.interactively)
        }
    }

    private var searchField: some View {
        HStack(spacing: 8) {
            Image(systemName: "magnifyingglass")
                .foregroundStyle(.secondary)
            TextField(L.f("搜索 %d 个工具", ToolRoute.allCases.count), text: $query)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
                .submitLabel(.search)
            if !query.isEmpty {
                Button {
                    query = ""
                } label: {
                    Image(systemName: "xmark.circle.fill")
                        .foregroundStyle(.tertiary)
                }
                .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 11)
        .background(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .fill(Color(.secondarySystemGroupedBackground))
        )
    }

    private var banner: some View {
        HStack(spacing: 14) {
            ZStack {
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .fill(store.accentColor.opacity(0.16))
                    .frame(width: 54, height: 54)
                Image(systemName: "wrench.and.screwdriver.fill")
                    .font(.title3)
                    .foregroundStyle(store.accentColor)
            }
            VStack(alignment: .leading, spacing: 4) {
                Text(L.f("%s，欢迎使用 DefaultTool", greeting))
                    .font(.headline)
                Text(L.f("%d 个离线工具 · 数据仅保存在本机", ToolRoute.allCases.count))
                    .font(.footnote)
                    .foregroundStyle(.secondary)
            }
            Spacer(minLength: 0)
        }
        .padding(16)
        .background(
            RoundedRectangle(cornerRadius: 22, style: .continuous)
                .fill(
                    LinearGradient(
                        colors: [store.accentColor.opacity(0.18), store.accentColor.opacity(0.05)],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    )
                )
        )
    }

    private var quickGrid: some View {
        let quick: [ToolRoute] = [.calculator, .qr, .base64, .ip]
        return LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 12), count: 4), spacing: 12) {
            ForEach(quick, id: \.self) { route in
                NavigationLink(value: route) {
                    VStack(spacing: 8) {
                        Image(systemName: route.icon)
                            .font(.title3)
                            .foregroundStyle(store.accentColor)
                            .frame(height: 26)
                        Text(route.title)
                            .font(.caption2)
                            .foregroundStyle(.primary)
                            .lineLimit(1)
                            .minimumScaleFactor(0.75)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 14)
                    .background(
                        RoundedRectangle(cornerRadius: 16, style: .continuous)
                            .fill(Color(.secondarySystemGroupedBackground))
                    )
                }
                .buttonStyle(.plain)
            }
        }
    }
}

// MARK: - 工具行列表

struct ToolRowList: View {
    let routes: [ToolRoute]
    var showFavorite: Bool = true

    var body: some View {
        VStack(spacing: 10) {
            ForEach(routes, id: \.self) { route in
                ToolRow(route: route, showFavorite: showFavorite)
                if route != routes.last {
                    Divider()
                }
            }
        }
    }
}

struct ToolRow: View {
    let route: ToolRoute
    var showFavorite: Bool = true

    @EnvironmentObject private var store: ToolStore

    var body: some View {
        ZStack(alignment: .trailing) {
            NavigationLink(value: route) {
                HStack(spacing: 12) {
                    ZStack {
                        RoundedRectangle(cornerRadius: 10, style: .continuous)
                            .fill(store.accentColor.opacity(0.14))
                            .frame(width: 38, height: 38)
                        Image(systemName: route.icon)
                            .font(.subheadline.weight(.semibold))
                            .foregroundStyle(store.accentColor)
                    }
                    VStack(alignment: .leading, spacing: 2) {
                        Text(route.title)
                            .font(.subheadline.weight(.medium))
                            .foregroundStyle(.primary)
                        Text(route.subtitle)
                            .font(.caption)
                            .foregroundStyle(.secondary)
                            .lineLimit(1)
                    }
                    Spacer(minLength: showFavorite ? 56 : 16)
                }
                .padding(.vertical, 4)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)

            HStack(spacing: 10) {
                if showFavorite {
                    Button {
                        store.toggleFavorite(route)
                    } label: {
                        Image(systemName: store.isFavorite(route) ? "star.fill" : "star")
                            .font(.footnote)
                            .foregroundStyle(store.isFavorite(route) ? Color.orange : Color.secondary.opacity(0.6))
                            .frame(width: 26, height: 26)
                            .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                }
                Image(systemName: "chevron.right")
                    .font(.caption.weight(.semibold))
                    .foregroundStyle(.tertiary)
                    .allowsHitTesting(false)
            }
        }
    }
}

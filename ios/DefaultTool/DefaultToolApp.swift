import SwiftUI

@main
struct DefaultToolApp: App {
    @StateObject private var store = ToolStore()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(store)
                .tint(store.accentColor)
                .preferredColorScheme(store.colorScheme)
        }
    }
}

struct RootView: View {
    @EnvironmentObject private var store: ToolStore

    var body: some View {
        TabView {
            HomeView()
                .tabItem { Label(L.t("首页"), systemImage: "house.fill") }
            ToolsView()
                .tabItem { Label(L.t("工具"), systemImage: "square.grid.2x2.fill") }
            DeviceView()
                .tabItem { Label(L.t("设备"), systemImage: "iphone") }
            FilesView()
                .tabItem { Label(L.t("文件"), systemImage: "folder.fill") }
            SettingsView()
                .tabItem { Label(L.t("设置"), systemImage: "gearshape.fill") }
        }
        .id(store.language)
    }
}

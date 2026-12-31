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
                .tabItem { Label("首页", systemImage: "house.fill") }
            ToolsView()
                .tabItem { Label("工具", systemImage: "square.grid.2x2.fill") }
            DeviceView()
                .tabItem { Label("设备", systemImage: "iphone") }
            FilesView()
                .tabItem { Label("文件", systemImage: "folder.fill") }
            SettingsView()
                .tabItem { Label("设置", systemImage: "gearshape.fill") }
        }
    }
}

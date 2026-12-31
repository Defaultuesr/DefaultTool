import SwiftUI

struct ToolDetailView: View {
    let route: ToolRoute
    @EnvironmentObject private var store: ToolStore

    var body: some View {
        Group {
            switch route {
            case .calculator: CalculatorView()
            case .base64: Base64View()
            case .url: URLCodecView()
            case .hash: HashView()
            case .aes: AESView()
            case .json: JSONView()
            case .timestamp: TimestampView()
            case .password: PasswordView()
            case .uuid: UUIDView()
            case .unit: UnitView()
            case .life: LifeView()
            case .radix: RadixView()
            case .bmi: BmiView()
            case .qr: QRCodeView()
            case .compress: CompressView()
            case .grid: GridSliceView()
            case .palette: PaletteView()
            case .solid: SolidColorView()
            case .ip: NetworkInfoView()
            case .latency: LatencyView()
            case .port: PortProbeView()
            case .dns: DNSView()
            case .device: DeviceInfoView()
            case .shortcuts: ShortcutsView()
            case .filehash: FileHashView()
            case .notes: NotesView()
            }
        }
        .navigationTitle(route.title)
        .navigationBarTitleDisplayMode(.inline)
        .onAppear { store.markRecent(route) }
    }
}

/// 统一工具页面骨架
struct ToolPage<Content: View>: View {
    @ViewBuilder var content: Content

    var body: some View {
        ScrollView {
            VStack(spacing: 14) {
                content
            }
            .pagePadding()
        }
        .background(Color(.systemGroupedBackground))
        .scrollDismissesKeyboard(.interactively)
    }
}

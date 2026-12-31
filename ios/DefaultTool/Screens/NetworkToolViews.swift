import SwiftUI

// MARK: - 网络信息

struct NetworkInfoView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var localIP = NetworkTools.localIPAddress()
    @State private var publicIP = ""
    @State private var status = ""
    @State private var loading = false

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("连接状态"), icon: "wifi") {
                KeyValueRow(label: L.t("网络类型"), value: status.isEmpty ? L.t("检测中…") : status)
                Divider()
                KeyValueRow(label: L.t("局域网 IP"), value: localIP)
                Divider()
                KeyValueRow(label: L.t("公网 IP"), value: publicIP.isEmpty ? (loading ? L.t("查询中…") : "—") : publicIP)
                HStack(spacing: 10) {
                    AccentButton(title: loading ? L.t("刷新中…") : L.t("刷新 IP 信息"), icon: "arrow.clockwise", disabled: loading) {
                        loading = true
                        localIP = NetworkTools.localIPAddress()
                        Task {
                            let ip = await NetworkTools.publicIP()
                            let path = await NetworkTools.pathStatus()
                            await MainActor.run {
                                publicIP = ip
                                status = path
                                loading = false
                            }
                        }
                    }
                    SecondaryButton(title: L.t("复制全部"), icon: "doc.on.doc") {
                        UIPasteboard.general.string = L.f("局域网 IP：%s\n公网 IP：%s", localIP, publicIP)
                    }
                    .frame(width: 110)
                }
            }
            SectionCard(title: L.t("说明"), icon: "info.circle") {
                Text(L.t("公网 IP 通过 api.ipify.org 查询，仅在点击刷新时访问网络；局域网 IP 从本机网卡读取，不上传任何数据。需要授予「本地网络」权限以完成端口探测和 DNS 解析。"))
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
        }
        .task {
            loading = true
            status = await NetworkTools.pathStatus()
            publicIP = await NetworkTools.publicIP()
            localIP = NetworkTools.localIPAddress()
            loading = false
        }
    }
}

// MARK: - 连接延迟

struct LatencyView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var host = "www.baidu.com"
    @State private var portText = "443"
    @State private var running = false
    @State private var lines: [String] = []
    @State private var summary = ""

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("目标")) {
                TextField(L.t("主机名或 IP"), text: $host)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .keyboardType(.URL)
                    .inputBox()
                TextField(L.t("端口，默认 443"), text: $portText)
                    .keyboardType(.numberPad)
                    .inputBox()
                AccentButton(title: running ? L.t("测试中…") : L.t("开始测试（4 次）"), icon: "speedometer", disabled: running) {
                    start()
                }
                Text(L.t("iOS 不允许发送 ICMP 报文，这里通过 TCP 建连耗时衡量到目标主机的网络延迟。"))
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }

            if !lines.isEmpty || !summary.isEmpty {
                SectionCard(title: L.t("测试结果"), icon: "chart.bar") {
                    ForEach(lines.indices, id: \.self) { index in
                        Text(lines[index])
                            .font(.system(.callout, design: .monospaced))
                            .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    if !summary.isEmpty {
                        Divider()
                        Text(summary)
                            .font(.subheadline.weight(.medium))
                            .foregroundStyle(store.accentColor)
                    }
                }
            }
        }
    }

    private func start() {
        let target = host.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !target.isEmpty, let port = Int(portText), (1...65535).contains(port) else {
            lines = [L.t("请输入有效的主机和端口")]
            summary = ""
            return
        }
        running = true
        lines = []
        summary = ""
        Task {
            var times: [Double] = []
            var failure = ""
            for attempt in 1...4 {
                let result = await NetworkTools.probe(host: target, port: port, timeout: 4)
                await MainActor.run {
                    if result.open {
                        times.append(result.elapsed)
                        lines.append(L.f("第 %d 次：%.1f ms", attempt, result.elapsed * 1000))
                    } else {
                        lines.append(L.f("第 %d 次：失败（%s）", attempt, result.message))
                        failure = result.message
                    }
                }
                if !result.open { break }
            }
            await MainActor.run {
                if let minValue = times.min(), let maxValue = times.max() {
                    let avg = times.reduce(0, +) / Double(times.count)
                    summary = String(
                        format: L.t("%@:%ld 可达 · 最小 %.1f ms / 平均 %.1f ms / 最大 %.1f ms"),
                        target, port, minValue * 1000, avg * 1000, maxValue * 1000
                    )
                } else {
                    summary = L.f("目标不可达：%s", failure)
                }
                running = false
            }
        }
    }
}

// MARK: - 端口探测

struct PortProbeView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var host = "127.0.0.1"
    @State private var portText = "80"
    @State private var running = false
    @State private var result: PortProbeResult?

    private let presets = [21, 22, 23, 53, 80, 443, 445, 3389, 8080]

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("探测目标")) {
                TextField(L.t("主机名或 IP"), text: $host)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .keyboardType(.URL)
                    .inputBox()
                TextField(L.t("端口（1-65535）"), text: $portText)
                    .keyboardType(.numberPad)
                    .inputBox()
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        ForEach(presets, id: \.self) { preset in
                            Button("\(preset)") {
                                portText = "\(preset)"
                            }
                            .font(.footnote.weight(.medium))
                            .buttonStyle(.bordered)
                            .tint(store.accentColor)
                        }
                    }
                    .padding(.horizontal, 2)
                }
                AccentButton(title: running ? L.t("探测中…") : L.t("开始探测"), icon: "network", disabled: running) {
                    probe()
                }
            }

            if let result {
                SectionCard(title: L.t("探测结果"), icon: result.open ? "checkmark.circle" : "xmark.circle") {
                    HStack(spacing: 10) {
                        Image(systemName: result.open ? "checkmark.circle.fill" : "xmark.circle.fill")
                            .font(.title2)
                            .foregroundStyle(result.open ? .green : .red)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(result.open ? L.t("端口开放") : L.t("端口未开放或不可达"))
                                .font(.headline)
                            Text(result.message)
                                .font(.footnote)
                                .foregroundStyle(.secondary)
                        }
                    }
                }
            }
        }
    }

    private func probe() {
        let target = host.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !target.isEmpty, let port = Int(portText), (1...65535).contains(port) else {
            result = PortProbeResult(open: false, elapsed: 0, message: L.t("请输入有效的主机和端口"))
            return
        }
        running = true
        Task {
            let probeResult = await NetworkTools.probe(host: target, port: port, timeout: 4)
            await MainActor.run {
                result = probeResult
                running = false
            }
        }
    }
}

// MARK: - DNS 解析

struct DNSView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var domain = "www.baidu.com"
    @State private var running = false
    @State private var addresses: [String] = []

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("域名")) {
                TextField(L.t("例如 example.com"), text: $domain)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .keyboardType(.URL)
                    .inputBox()
                AccentButton(title: running ? L.t("解析中…") : L.t("开始解析"), icon: "antenna.radiowaves.left.and.right", disabled: running) {
                    resolve()
                }
            }

            if !addresses.isEmpty {
                SectionCard(title: L.f("解析结果 · %d", addresses.count), icon: "list.bullet") {
                    ForEach(addresses, id: \.self) { address in
                        HStack {
                            Text(address)
                                .font(.system(.callout, design: .monospaced))
                                .textSelection(.enabled)
                            Spacer()
                            Button {
                                UIPasteboard.general.string = address
                            } label: {
                                Image(systemName: "doc.on.doc")
                            }
                            .buttonStyle(.bordered)
                            .controlSize(.small)
                        }
                        if address != addresses.last { Divider() }
                    }
                }
            }
        }
    }

    private func resolve() {
        let target = domain.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !target.isEmpty else { return }
        running = true
        Task {
            let list = await NetworkTools.resolve(host: target)
            await MainActor.run {
                addresses = list
                running = false
            }
        }
    }
}

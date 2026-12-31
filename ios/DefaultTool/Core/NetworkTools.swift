import Foundation
import Network

private final class ResumeOnce {
    private let lock = NSLock()
    private var done = false

    func fire(_ block: () -> Void) {
        lock.lock()
        let first = !done
        done = true
        lock.unlock()
        if first { block() }
    }
}

struct PortProbeResult {
    let open: Bool
    let elapsed: Double
    let message: String
}

enum NetworkTools {

    /// 本机局域网 IPv4（优先 en0）
    static func localIPAddress() -> String {
        var fallback = "未连接"
        var ifaddr: UnsafeMutablePointer<ifaddrs>?
        guard getifaddrs(&ifaddr) == 0, let first = ifaddr else { return fallback }
        defer { freeifaddrs(ifaddr) }
        var pointer: UnsafeMutablePointer<ifaddrs>? = first
        while let current = pointer {
            let interface = current.pointee
            if let addr = interface.ifa_addr, addr.pointee.sa_family == UInt8(AF_INET) {
                let name = String(cString: interface.ifa_name)
                var host = [CChar](repeating: 0, count: Int(NI_MAXHOST))
                let result = getnameinfo(
                    addr,
                    socklen_t(addr.pointee.sa_len),
                    &host,
                    socklen_t(host.count),
                    nil,
                    0,
                    NI_NUMERICHOST
                )
                if result == 0 {
                    let ip = String(cString: host)
                    if name == "en0" { return ip }
                    if fallback == "未连接", name.hasPrefix("en") || name.hasPrefix("pdp_ip") {
                        fallback = ip
                    }
                }
            }
            pointer = interface.ifa_next
        }
        return fallback
    }

    /// 当前网络连接类型
    static func pathStatus() async -> String {
        await withCheckedContinuation { (continuation: CheckedContinuation<String, Never>) in
            let monitor = NWPathMonitor()
            let queue = DispatchQueue(label: "com.defaultuesr.defaulttool.path")
            let once = ResumeOnce()
            monitor.pathUpdateHandler = { path in
                once.fire {
                    monitor.cancel()
                    if path.status == .satisfied {
                        var parts: [String] = []
                        if path.usesInterfaceType(.wifi) { parts.append("Wi-Fi") }
                        if path.usesInterfaceType(.cellular) { parts.append("蜂窝网络") }
                        if path.usesInterfaceType(.wiredEthernet) { parts.append("有线网络") }
                        if path.usesInterfaceType(.other) { parts.append("其它") }
                        if path.isExpensive { parts.append("按流量计费") }
                        if path.isConstrained { parts.append("低数据模式") }
                        continuation.resume(returning: parts.isEmpty ? "已连接" : parts.joined(separator: " · "))
                    } else {
                        continuation.resume(returning: "未连接")
                    }
                }
            }
            monitor.start(queue: queue)
        }
    }

    /// 公网 IP（通过 api.ipify.org）
    static func publicIP() async -> String {
        var request = URLRequest(url: URL(string: "https://api.ipify.org?format=json")!)
        request.timeoutInterval = 8
        request.cachePolicy = .reloadIgnoringLocalCacheData
        do {
            let (data, _) = try await URLSession.shared.data(for: request)
            if let object = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
               let ip = object["ip"] as? String {
                return ip
            }
            if let text = String(data: data, encoding: .utf8)?.trimmingCharacters(in: .whitespacesAndNewlines),
               !text.isEmpty {
                return text
            }
            return "查询失败"
        } catch {
            return "查询失败：\(error.localizedDescription)"
        }
    }

    /// TCP 建连耗时（同时用于端口探测）
    static func probe(host: String, port: Int, timeout: TimeInterval = 4) async -> PortProbeResult {
        let trimmed = host.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else {
            return PortProbeResult(open: false, elapsed: 0, message: "请输入主机地址")
        }
        guard let nwPort = NWEndpoint.Port(rawValue: UInt16(port)) else {
            return PortProbeResult(open: false, elapsed: 0, message: "端口范围应为 1-65535")
        }
        return await withCheckedContinuation { (continuation: CheckedContinuation<PortProbeResult, Never>) in
            let start = Date()
            let once = ResumeOnce()
            let connection = NWConnection(
                host: NWEndpoint.Host(trimmed),
                port: nwPort,
                using: .tcp
            )
            let queue = DispatchQueue(label: "com.defaultuesr.defaulttool.probe")
            connection.stateUpdateHandler = { state in
                switch state {
                case .ready:
                    let elapsed = Date().timeIntervalSince(start)
                    once.fire {
                        connection.cancel()
                        continuation.resume(returning: PortProbeResult(
                            open: true,
                            elapsed: elapsed,
                            message: "端口开放，建立连接耗时 \(String(format: "%.1f", elapsed * 1000)) ms"
                        ))
                    }
                case .failed(let error):
                    let elapsed = Date().timeIntervalSince(start)
                    once.fire {
                        connection.cancel()
                        continuation.resume(returning: PortProbeResult(
                            open: false,
                            elapsed: elapsed,
                            message: "连接失败：\(error.localizedDescription)"
                        ))
                    }
                case .waiting(let error):
                    // 端口关闭或无路由时通常进入 waiting，直接按失败结束
                    let elapsed = Date().timeIntervalSince(start)
                    once.fire {
                        connection.cancel()
                        continuation.resume(returning: PortProbeResult(
                            open: false,
                            elapsed: elapsed,
                            message: "无法连接：\(error.localizedDescription)"
                        ))
                    }
                default:
                    break
                }
            }
            connection.start(queue: queue)
            queue.asyncAfter(deadline: .now() + timeout) {
                let elapsed = Date().timeIntervalSince(start)
                once.fire {
                    connection.cancel()
                    continuation.resume(returning: PortProbeResult(
                        open: false,
                        elapsed: elapsed,
                        message: "连接超时（\(String(format: "%.0f", timeout)) 秒）"
                    ))
                }
            }
        }
    }

    /// DNS 解析：返回全部 IPv4 / IPv6 地址
    static func resolve(host: String) async -> [String] {
        let domain = host.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !domain.isEmpty else { return ["请输入域名"] }
        return await withCheckedContinuation { (continuation: CheckedContinuation<[String], Never>) in
            DispatchQueue.global(qos: .userInitiated).async {
                var hints = addrinfo()
                hints.ai_family = AF_UNSPEC
                hints.ai_socktype = SOCK_STREAM
                var result: UnsafeMutablePointer<addrinfo>?
                let status = getaddrinfo(domain, nil, &hints, &result)
                guard status == 0, let first = result else {
                    continuation.resume(returning: ["解析失败：无法解析 \(domain)"])
                    return
                }
                defer { freeaddrinfo(first) }
                var addresses: [String] = []
                var pointer: UnsafeMutablePointer<addrinfo>? = first
                while let current = pointer {
                    if let addr = current.pointee.ai_addr {
                        var buffer = [CChar](repeating: 0, count: Int(NI_MAXHOST))
                        if getnameinfo(
                            addr,
                            current.pointee.ai_addrlen,
                            &buffer,
                            socklen_t(buffer.count),
                            nil,
                            0,
                            NI_NUMERICHOST
                        ) == 0 {
                            let ip = String(cString: buffer)
                            if !addresses.contains(ip) { addresses.append(ip) }
                        }
                    }
                    pointer = current.pointee.ai_next
                }
                continuation.resume(returning: addresses.isEmpty ? ["未解析到地址"] : addresses)
            }
        }
    }
}

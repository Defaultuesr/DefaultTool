import Foundation
import UIKit

struct InfoRow: Identifiable, Hashable {
    let label: String
    let value: String
    var id: String { label }
}

struct SettingShortcut: Identifiable, Hashable {
    let title: String
    let summary: String
    let icon: String
    let url: String
    var id: String { title }
}

enum DeviceTools {

    static func machineIdentifier() -> String {
        var systemInfo = utsname()
        uname(&systemInfo)
        let mirror = Mirror(reflecting: systemInfo.machine)
        let identifier = mirror.children.reduce(into: "") { result, element in
            guard let value = element.value as? Int8, value != 0 else { return }
            result.append(String(UnicodeScalar(UInt8(bitPattern: value))))
        }
        return identifier
    }

    static func marketingName(_ identifier: String) -> String {
        let map: [String: String] = [
            "iPhone14,7": "iPhone 14",
            "iPhone14,8": "iPhone 14 Plus",
            "iPhone15,2": "iPhone 14 Pro",
            "iPhone15,3": "iPhone 14 Pro Max",
            "iPhone15,4": "iPhone 15",
            "iPhone15,5": "iPhone 15 Plus",
            "iPhone16,1": "iPhone 15 Pro",
            "iPhone16,2": "iPhone 15 Pro Max",
            "iPhone17,3": "iPhone 16",
            "iPhone17,4": "iPhone 16 Plus",
            "iPhone17,1": "iPhone 16 Pro",
            "iPhone17,2": "iPhone 16 Pro Max",
            "iPhone18,3": "iPhone 17",
            "iPhone18,4": "iPhone 17 Pro",
            "iPhone18,5": "iPhone 17 Pro Max",
            "iPhone18,2": "iPhone Air",
            "iPhone14,3": "iPhone 13 Pro Max",
            "iPhone14,2": "iPhone 13 Pro",
            "iPhone14,5": "iPhone 13",
            "iPhone14,4": "iPhone 13 mini",
            "iPod9,1": "iPod touch (7th)",
            "iPad13,18": "iPad (10th)",
            "iPad14,3": "iPad Pro 11 (4th)",
            "iPad14,5": "iPad Pro 12.9 (6th)",
            "iPad16,3": "iPad Pro 11 (M4)",
            "iPad16,4": "iPad Pro 13 (M4)"
        ]
        return map[identifier] ?? identifier
    }

    static func deviceInfo() -> [InfoRow] {
        let device = UIDevice.current
        let process = ProcessInfo.processInfo
        let screen = UIScreen.main
        let identifier = machineIdentifier()
        let bundle = Bundle.main
        let version = bundle.infoDictionary?["CFBundleShortVersionString"] as? String ?? "-"
        let build = bundle.infoDictionary?["CFBundleVersion"] as? String ?? "-"

        device.isBatteryMonitoringEnabled = true
        let batteryLevel = device.batteryLevel
        let batteryText: String = batteryLevel < 0
            ? L.t("未知")
            : "\(Int(batteryLevel * 100))%（\(batteryStateText(device.batteryState))）"

        var rows: [InfoRow] = [
            InfoRow(label: L.t("设备名称"), value: device.name),
            InfoRow(label: L.t("设备型号"), value: marketingName(identifier)),
            InfoRow(label: L.t("型号标识"), value: identifier),
            InfoRow(label: L.t("系统版本"), value: "\(device.systemName) \(device.systemVersion)"),
            InfoRow(label: L.t("设备类型"), value: device.model),
            InfoRow(label: L.t("CPU 核心数"), value: "\(process.processorCount)"),
            InfoRow(label: L.t("物理内存"), value: TextTools.formatBytes(Int64(process.physicalMemory))),
            InfoRow(label: L.t("运行时间"), value: formatUptime(process.systemUptime)),
            InfoRow(label: L.t("屏幕像素尺寸"), value: "\(Int(screen.bounds.width * screen.scale)) × \(Int(screen.bounds.height * screen.scale)) px"),
            InfoRow(label: L.t("屏幕逻辑尺寸"), value: "\(Int(screen.bounds.width)) × \(Int(screen.bounds.height)) pt（@\(Int(screen.scale))x）"),
            InfoRow(label: L.t("电池电量"), value: batteryText),
            InfoRow(label: L.t("低电量模式"), value: process.isLowPowerModeEnabled ? L.t("已开启") : L.t("未开启")),
            InfoRow(label: L.t("系统语言"), value: Locale.current.identifier),
            InfoRow(label: L.t("时区"), value: TimeZone.current.identifier),
            InfoRow(label: L.t("处理器架构"), value: cpuArchitecture()),
            InfoRow(label: L.t("应用版本"), value: "\(version) (\(build))")
        ]

        if let storage = storageInfo() {
            rows.append(InfoRow(label: L.t("存储总容量"), value: TextTools.formatBytes(storage.total)))
            rows.append(InfoRow(label: L.t("存储可用空间"), value: TextTools.formatBytes(storage.available)))
        }
        return rows
    }

    private static func batteryStateText(_ state: UIDevice.BatteryState) -> String {
        switch state {
        case .charging: return L.t("充电中")
        case .full: return L.t("已充满")
        case .unplugged: return L.t("使用中")
        default: return L.t("未知")
        }
    }

    private static func cpuArchitecture() -> String {
        #if arch(arm64)
        return "arm64"
        #elseif arch(x86_64)
        return "x86_64"
        #else
        return L.t("未知")
        #endif
    }

    static func formatUptime(_ interval: TimeInterval) -> String {
        let total = Int(interval)
        let days = total / 86400
        let hours = (total % 86400) / 3600
        let minutes = (total % 3600) / 60
        return L.f("%d 天 %d 小时 %d 分钟", days, hours, minutes)
    }

    static func storageInfo() -> (total: Int64, available: Int64)? {
        let url = URL(fileURLWithPath: NSHomeDirectory())
        guard let values = try? url.resourceValues(forKeys: [
            .volumeTotalCapacityKey,
            .volumeAvailableCapacityForImportantUsageKey
        ]) else { return nil }
        let total = Int64(values.volumeTotalCapacity ?? 0)
        let available = values.volumeAvailableCapacityForImportantUsage ?? 0
        return (total, available)
    }

    static var shortcuts: [SettingShortcut] {
        [
            SettingShortcut(title: L.t("本应用设置"), summary: L.t("通知、蜂窝网络、定位等权限"), icon: "gearshape", url: UIApplication.openSettingsURLString),
            SettingShortcut(title: L.t("通知设置"), summary: L.t("管理 DefaultTool 的通知"), icon: "bell", url: UIApplication.openNotificationSettingsURLString),
            SettingShortcut(title: L.t("无线局域网"), summary: L.t("打开系统 WLAN 设置"), icon: "wifi", url: "App-Prefs:root=WIFI"),
            SettingShortcut(title: L.t("蓝牙"), summary: L.t("打开系统蓝牙设置"), icon: "dot.radiowaves.left.and.right", url: "App-Prefs:root=Bluetooth"),
            SettingShortcut(title: L.t("蜂窝网络"), summary: L.t("移动数据与 SIM 卡"), icon: "antenna.radiowaves.left.and.right", url: "App-Prefs:root=MOBILE_DATA_SETTINGS_ID"),
            SettingShortcut(title: L.t("通用"), summary: L.t("关于本机、软件更新"), icon: "gearshape.2", url: "App-Prefs:root=General"),
            SettingShortcut(title: L.t("显示与亮度"), summary: L.t("亮度、外观与自动锁定"), icon: "sun.max", url: "App-Prefs:root=DISPLAY"),
            SettingShortcut(title: L.t("声音与触感"), summary: L.t("铃声、音量与振动"), icon: "speaker.wave.2", url: "App-Prefs:root=Sounds"),
            SettingShortcut(title: L.t("电池"), summary: L.t("电池健康与低电量模式"), icon: "battery.75", url: "App-Prefs:root=BATTERY_USAGE"),
            SettingShortcut(title: L.t("隐私与安全性"), summary: L.t("权限与追踪"), icon: "hand.raised", url: "App-Prefs:root=Privacy")
        ]
    }

    /// 打开系统设置；App-Prefs 私有入口失败时回退到本应用设置
    static func openShortcut(_ shortcut: SettingShortcut, completion: @escaping (Bool) -> Void) {
        guard let url = URL(string: shortcut.url) else {
            completion(false)
            return
        }
        UIApplication.shared.open(url, options: [:]) { success in
            if success {
                completion(true)
            } else if let fallback = URL(string: UIApplication.openSettingsURLString) {
                UIApplication.shared.open(fallback, options: [:]) { _ in completion(false) }
            } else {
                completion(false)
            }
        }
    }
}

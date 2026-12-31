import Foundation
import SwiftUI

enum ToolCategory: String, CaseIterable, Identifiable {
    case calc = "计算"
    case text = "文本"
    case image = "图像"
    case network = "网络"
    case device = "设备"
    case file = "文件"
    case other = "其它"

    var id: String { rawValue }

    var icon: String {
        switch self {
        case .calc: return "plus.forwardslash.minus"
        case .text: return "text.alignleft"
        case .image: return "photo"
        case .network: return "wifi"
        case .device: return "iphone"
        case .file: return "folder"
        case .other: return "square.grid.2x2"
        }
    }
}

enum ToolRoute: String, CaseIterable, Identifiable, Hashable {
    case calculator
    case base64
    case url
    case hash
    case aes
    case json
    case timestamp
    case password
    case uuid
    case unit
    case life
    case qr
    case compress
    case grid
    case palette
    case solid
    case ip
    case latency
    case port
    case dns
    case device
    case shortcuts
    case filehash
    case notes

    var id: String { rawValue }

    var title: String {
        switch self {
        case .calculator: return "科学计算器"
        case .base64: return "Base64 编解码"
        case .url: return "URL 编解码"
        case .hash: return "哈希摘要"
        case .aes: return "AES 加解密"
        case .json: return "JSON 格式化"
        case .timestamp: return "时间戳转换"
        case .password: return "随机密码"
        case .uuid: return "UUID 生成"
        case .unit: return "单位换算"
        case .life: return "我活了多久"
        case .qr: return "二维码生成"
        case .compress: return "图片压缩"
        case .grid: return "九宫格切图"
        case .palette: return "主色提取"
        case .solid: return "纯色图片"
        case .ip: return "网络信息"
        case .latency: return "连接延迟"
        case .port: return "端口探测"
        case .dns: return "DNS 解析"
        case .device: return "设备信息"
        case .shortcuts: return "系统设置入口"
        case .filehash: return "文件校验"
        case .notes: return "便签"
        }
    }

    var subtitle: String {
        switch self {
        case .calculator: return "支持括号、幂与常用函数"
        case .base64: return "文本与 Base64 互转"
        case .url: return "百分号编码与还原"
        case .hash: return "MD5 / SHA-1 / SHA-256 / SHA-512"
        case .aes: return "AES-128-CBC 加解密"
        case .json: return "格式化、压缩与校验"
        case .timestamp: return "秒 / 毫秒与日期互转"
        case .password: return "自定义字符集与长度"
        case .uuid: return "v4 随机标识符"
        case .unit: return "长度、质量、数据、面积、时间"
        case .life: return "出生至今的天数与秒数"
        case .qr: return "文本生成二维码并保存"
        case .compress: return "调整尺寸与 JPEG 质量"
        case .grid: return "九宫格 / N×N 切分并保存"
        case .palette: return "计算图片平均主色"
        case .solid: return "生成任意尺寸纯色图片"
        case .ip: return "本机局域网 IP 与公网 IP"
        case .latency: return "TCP 建连耗时测试"
        case .port: return "检测主机端口是否开放"
        case .dns: return "解析域名全部 A / AAAA 记录"
        case .device: return "系统、屏幕、电池与存储"
        case .shortcuts: return "快速跳转系统设置页面"
        case .filehash: return "本地文件 MD5 / SHA-256"
        case .notes: return "本地离线便签"
        }
    }

    var icon: String {
        switch self {
        case .calculator: return "plus.forwardslash.minus"
        case .base64: return "chevron.left.forwardslash.chevron.right"
        case .url: return "link"
        case .hash: return "number"
        case .aes: return "lock.fill"
        case .json: return "curlybraces"
        case .timestamp: return "clock"
        case .password: return "key.fill"
        case .uuid: return "number.circle"
        case .unit: return "ruler"
        case .life: return "hourglass"
        case .qr: return "qrcode"
        case .compress: return "photo.on.rectangle.angled"
        case .grid: return "square.grid.3x3"
        case .palette: return "paintpalette"
        case .solid: return "square.fill"
        case .ip: return "wifi"
        case .latency: return "speedometer"
        case .port: return "network"
        case .dns: return "antenna.radiowaves.left.and.right"
        case .device: return "iphone"
        case .shortcuts: return "gearshape"
        case .filehash: return "doc.text"
        case .notes: return "note.text"
        }
    }

    var category: ToolCategory {
        switch self {
        case .calculator, .unit, .life: return .calc
        case .base64, .url, .hash, .aes, .json, .timestamp, .password, .uuid: return .text
        case .qr, .compress, .grid, .palette, .solid: return .image
        case .ip, .latency, .port, .dns: return .network
        case .device, .shortcuts: return .device
        case .filehash: return .file
        case .notes: return .other
        }
    }

    static func tools(in category: ToolCategory) -> [ToolRoute] {
        allCases.filter { $0.category == category }
    }
}

extension View {
    /// 轻量卡片容器样式
    func cardStyle(accent: Color = .accentColor) -> some View {
        self
            .padding(16)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(
                RoundedRectangle(cornerRadius: 20, style: .continuous)
                    .fill(Color(.secondarySystemGroupedBackground))
            )
    }
}

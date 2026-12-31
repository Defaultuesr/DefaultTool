import Foundation
import CryptoKit
import CommonCrypto

/// 文本与计算类离线工具，与 Android 端 DefaultTool 的 TextTools 功能一一对应。
enum TextTools {

    // MARK: - Base64 / URL

    static func base64Encode(_ input: String) -> String {
        Data(input.utf8).base64EncodedString()
    }

    static func base64Decode(_ input: String) -> String {
        let trimmed = input.trimmingCharacters(in: .whitespacesAndNewlines)
            .replacingOccurrences(of: "\n", with: "")
            .replacingOccurrences(of: "\r", with: "")
        guard let data = Data(base64Encoded: trimmed, options: [.ignoreUnknownCharacters]) else {
            return "Base64 解码失败：格式不正确"
        }
        return String(data: data, encoding: .utf8) ?? "Base64 解码失败：不是有效的 UTF-8 文本"
    }

    static func urlEncode(_ input: String) -> String {
        input.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? input
    }

    static func urlDecode(_ input: String) -> String {
        input.removingPercentEncoding ?? "URL 解码失败：格式不正确"
    }

    // MARK: - 哈希

    static let hashAlgorithms = ["MD5", "SHA-1", "SHA-256", "SHA-512"]

    static func hash(_ input: String, algorithm: String) -> String {
        let data = Data(input.utf8)
        let digest: [UInt8]
        switch algorithm {
        case "MD5":
            digest = Array(Insecure.MD5.hash(data: data))
        case "SHA-1":
            digest = Array(Insecure.SHA1.hash(data: data))
        case "SHA-256":
            digest = Array(SHA256.hash(data: data))
        case "SHA-512":
            digest = Array(SHA512.hash(data: data))
        default:
            return "不支持的算法：\(algorithm)"
        }
        return digest.map { String(format: "%02x", $0) }.joined()
    }

    // MARK: - AES-CBC（密钥 = SHA-256(secret)，密文格式 <IV Base64>:<Cipher Base64>）

    private static func aesKey(_ secret: String) -> [UInt8] {
        Array(SHA256.hash(data: Data(secret.utf8)))
    }

    static func aesEncrypt(_ plain: String, secret: String) -> String {
        let key = aesKey(secret)
        guard !secret.isEmpty else { return "AES 加密失败：密钥不能为空" }
        var iv = [UInt8](repeating: 0, count: kCCBlockSizeAES128)
        var rng = SystemRandomNumberGenerator()
        for i in iv.indices { iv[i] = UInt8.random(in: 0...255, using: &rng) }

        let input = Array(plain.utf8)
        var output = [UInt8](repeating: 0, count: input.count + kCCBlockSizeAES128)
        var outputLength = 0
        let status = CCCrypt(
            CCOperation(kCCEncrypt),
            CCAlgorithm(kCCAlgorithmAES),
            CCOptions(kCCOptionPKCS7Padding),
            key, key.count,
            iv,
            input, input.count,
            &output, output.count,
            &outputLength
        )
        guard status == kCCSuccess else { return "AES 加密失败：错误码 \(status)" }
        let cipher = Data(output.prefix(outputLength))
        return Data(iv).base64EncodedString() + ":" + cipher.base64EncodedString()
    }

    static func aesDecrypt(_ cipherText: String, secret: String) -> String {
        let parts = cipherText.trimmingCharacters(in: .whitespacesAndNewlines).split(separator: ":")
        guard parts.count == 2 else { return "AES 解密失败：密文格式应为 <IV>:<密文>" }
        guard let ivData = Data(base64Encoded: String(parts[0])),
              let cipherData = Data(base64Encoded: String(parts[1])),
              ivData.count == kCCBlockSizeAES128 else {
            return "AES 解密失败：Base64 数据无效"
        }
        let key = aesKey(secret)
        var output = [UInt8](repeating: 0, count: cipherData.count + kCCBlockSizeAES128)
        var outputLength = 0
        let status = cipherData.withUnsafeBytes { (cipherPtr: UnsafeRawBufferPointer) -> CCCryptorStatus in
            CCCrypt(
                CCOperation(kCCDecrypt),
                CCAlgorithm(kCCAlgorithmAES),
                CCOptions(kCCOptionPKCS7Padding),
                key, key.count,
                Array(ivData),
                cipherPtr.baseAddress, cipherData.count,
                &output, output.count,
                &outputLength
            )
        }
        guard status == kCCSuccess else { return "AES 解密失败：密钥错误或数据已损坏" }
        return String(bytes: output.prefix(outputLength), encoding: .utf8) ?? "AES 解密失败：明文不是有效的 UTF-8 文本"
    }

    // MARK: - JSON

    static func formatJSON(_ input: String, compact: Bool = false) -> String {
        let trimmed = input.trimmingCharacters(in: .whitespacesAndNewlines)
        guard trimmed.hasPrefix("{") || trimmed.hasPrefix("[") else { return "不是合法的 JSON 对象或数组" }
        guard let data = trimmed.data(using: .utf8) else { return "JSON 解析失败：编码错误" }
        do {
            let object = try JSONSerialization.jsonObject(with: data, options: [.fragmentsAllowed])
            var options: JSONSerialization.WritingOptions = [.sortedKeys, .withoutEscapingSlashes]
            if !compact { options.insert(.prettyPrinted) }
            if compact { options.remove(.prettyPrinted) }
            let out = try JSONSerialization.data(withJSONObject: object, options: options)
            return String(data: out, encoding: .utf8) ?? "JSON 解析失败"
        } catch {
            return "JSON 解析失败：\(error.localizedDescription)"
        }
    }

    // MARK: - 时间戳

    private static func dateFormatter() -> DateFormatter {
        let f = DateFormatter()
        f.locale = Locale(identifier: "zh_CN")
        f.dateFormat = "yyyy-MM-dd HH:mm:ss"
        return f
    }

    static func timestampToDate(_ value: String, millis: Bool) -> String {
        let trimmed = value.trimmingCharacters(in: .whitespacesAndNewlines)
        guard let number = Double(trimmed) else { return "请输入数字时间戳" }
        let seconds = millis ? number / 1000 : number
        guard seconds > -62_135_596_800, seconds < 253_402_300_799 else { return "时间戳超出范围" }
        return dateFormatter().string(from: Date(timeIntervalSince1970: seconds))
    }

    static func dateToTimestamp(_ text: String) -> String {
        let trimmed = text.trimmingCharacters(in: .whitespacesAndNewlines)
        guard let date = dateFormatter().date(from: trimmed) else { return "日期格式：yyyy-MM-dd HH:mm:ss" }
        let ms = Int64(date.timeIntervalSince1970 * 1000)
        return "\(ms) (毫秒) / \(ms / 1000) (秒)"
    }

    static func nowTimestamp(millis: Bool) -> String {
        let now = Date()
        return millis ? String(Int64(now.timeIntervalSince1970 * 1000)) : String(Int64(now.timeIntervalSince1970))
    }

    // MARK: - 随机

    static func uuid() -> String {
        UUID().uuidString.lowercased()
    }

    static func randomPassword(length: Int, upper: Bool, lower: Bool, digits: Bool, symbols: Bool) -> String {
        var pool = ""
        if upper { pool += "ABCDEFGHJKLMNPQRSTUVWXYZ" }
        if lower { pool += "abcdefghijkmnopqrstuvwxyz" }
        if digits { pool += "23456789" }
        if symbols { pool += "!@#$%^&*-_+=?" }
        guard !pool.isEmpty else { return "请至少选择一种字符类型" }
        let chars = Array(pool)
        let count = min(max(length, 4), 128)
        return (0..<count).map { _ in String(chars[Int.random(in: 0..<chars.count)]) }.joined()
    }

    // MARK: - 我活了多久

    static func livedDays(birthday: Date, now: Date = Date()) -> String {
        if birthday > now { return "出生日期不能晚于当前时间" }
        let diff = Int64(now.timeIntervalSince(birthday))
        let days = diff / 86_400
        let years = days / 365
        let months = Int(Double(days) / 30.4375)
        let hours = (diff / 3_600) % 24
        return "已存活 \(days) 天 · 约 \(years) 年 \(months % 12) 个月 · 当天第 \(hours) 小时，共约 \(diff) 秒"
    }

    // MARK: - 字节格式化

    static func formatBytes(_ bytes: Int64) -> String {
        let value = Double(bytes)
        if bytes < 1024 { return "\(bytes) B" }
        if bytes < 1024 * 1024 { return String(format: "%.2f KB", value / 1024) }
        if bytes < 1024 * 1024 * 1024 { return String(format: "%.2f MB", value / 1024 / 1024) }
        return String(format: "%.2f GB", value / 1024 / 1024 / 1024)
    }
}

// MARK: - 科学计算器（递归下降解析，与 Android 端同一套语法）

enum Calculator {
    static func evaluate(_ expression: String) -> String {
        let cleaned = expression.lowercased().replacingOccurrences(of: " ", with: "")
        if cleaned.isEmpty { return "" }
        do {
            let parser = ExpressionParser(Array(cleaned))
            let result = try parser.parseExpression()
            guard parser.isAtEnd else {
                throw ParserError(message: "存在多余字符 '\(parser.restDescription)'")
            }
            if result.isNaN || result.isInfinite || abs(result) > 1e15 { return "结果超出范围" }
            if result == result.rounded(), abs(result) < 9e15 {
                return String(Int64(result))
            }
            return String(format: "%.10g", result)
        } catch let error as ParserError {
            return "表达式错误：\(error.message)"
        } catch {
            return "表达式错误：\(error.localizedDescription)"
        }
    }

    struct ParserError: Error {
        let message: String
    }
}

final class ExpressionParser {
    private let chars: [Character]
    private var pos = 0

    init(_ chars: [Character]) { self.chars = chars }

    var isAtEnd: Bool { pos >= chars.count }
    var restDescription: String { String(chars[min(pos, chars.count)...]) }

    private func peek() -> Character? { pos < chars.count ? chars[pos] : nil }

    func parseExpression() throws -> Double {
        var value = try parseTerm()
        while let c = peek(), c == "+" || c == "-" {
            pos += 1
            let right = try parseTerm()
            value = c == "+" ? value + right : value - right
        }
        return value
    }

    private func parseTerm() throws -> Double {
        var value = try parsePower()
        while let c = peek(), c == "*" || c == "/" || c == "%" {
            pos += 1
            let right = try parsePower()
            switch c {
            case "*": value *= right
            case "/": value /= right
            default: value = value.truncatingRemainder(dividingBy: right)
            }
        }
        return value
    }

    private func parsePower() throws -> Double {
        let base = try parseUnary()
        if peek() == "^" {
            pos += 1
            return pow(base, try parsePower())
        }
        return base
    }

    private func parseUnary() throws -> Double {
        guard let c = peek() else { throw Calculator.ParserError(message: "缺少操作数") }
        if c == "+" { pos += 1; return try parseUnary() }
        if c == "-" { pos += 1; return -(try parseUnary()) }
        return try parsePrimary()
    }

    private func parsePrimary() throws -> Double {
        guard let c = peek() else { throw Calculator.ParserError(message: "表达式不完整") }
        if c == "(" {
            pos += 1
            let value = try parseExpression()
            guard peek() == ")" else { throw Calculator.ParserError(message: "括号不匹配") }
            pos += 1
            return value
        }
        if c.isLetter {
            let start = pos
            while let ch = peek(), ch.isLetter { pos += 1 }
            let name = String(chars[start..<pos])
            if name == "pi" { return Double.pi }
            if name == "e" { return 2.718281828459045 }
            if name == "ans" { return 0 }
            guard peek() == "(" else { throw Calculator.ParserError(message: "未知标识 \(name)") }
            pos += 1
            let arg = try parseExpression()
            guard peek() == ")" else { throw Calculator.ParserError(message: "函数括号不匹配") }
            pos += 1
            switch name {
            case "sqrt": return sqrt(arg)
            case "sin": return sin(arg)
            case "cos": return cos(arg)
            case "tan": return tan(arg)
            case "ln": return log(arg)
            case "log": return log10(arg)
            case "abs": return abs(arg)
            case "exp": return exp(arg)
            default: throw Calculator.ParserError(message: "未知函数 \(name)")
            }
        }
        let start = pos
        while let ch = peek(), ch.isNumber || ch == "." { pos += 1 }
        if pos == start { throw Calculator.ParserError(message: "非法字符 '\(c)'") }
        guard let value = Double(String(chars[start..<pos])) else {
            throw Calculator.ParserError(message: "数字格式错误")
        }
        return value
    }
}

// MARK: - 单位换算

struct UnitDef: Identifiable, Hashable {
    let name: String
    let factor: Double
    var id: String { name }
}

struct UnitCategory: Identifiable, Hashable {
    let name: String
    let units: [UnitDef]
    var id: String { name }

    static let all: [UnitCategory] = [
        UnitCategory(name: "长度", units: [
            UnitDef(name: "米", factor: 1),
            UnitDef(name: "千米", factor: 1000),
            UnitDef(name: "厘米", factor: 0.01),
            UnitDef(name: "毫米", factor: 0.001),
            UnitDef(name: "英里", factor: 1609.344),
            UnitDef(name: "英尺", factor: 0.3048),
            UnitDef(name: "英寸", factor: 0.0254),
            UnitDef(name: "市里", factor: 500)
        ]),
        UnitCategory(name: "质量", units: [
            UnitDef(name: "千克", factor: 1),
            UnitDef(name: "克", factor: 0.001),
            UnitDef(name: "毫克", factor: 0.000001),
            UnitDef(name: "吨", factor: 1000),
            UnitDef(name: "斤", factor: 0.5),
            UnitDef(name: "两", factor: 0.05),
            UnitDef(name: "磅", factor: 0.45359237),
            UnitDef(name: "盎司", factor: 0.028349523)
        ]),
        UnitCategory(name: "数据", units: [
            UnitDef(name: "B", factor: 1),
            UnitDef(name: "KB", factor: 1024),
            UnitDef(name: "MB", factor: 1_048_576),
            UnitDef(name: "GB", factor: 1_073_741_824),
            UnitDef(name: "TB", factor: 1_099_511_627_776),
            UnitDef(name: "KiB", factor: 1024),
            UnitDef(name: "MiB", factor: 1_048_576)
        ]),
        UnitCategory(name: "面积", units: [
            UnitDef(name: "平方米", factor: 1),
            UnitDef(name: "平方千米", factor: 1_000_000),
            UnitDef(name: "公顷", factor: 10_000),
            UnitDef(name: "亩", factor: 666.6666667),
            UnitDef(name: "平方英尺", factor: 0.09290304)
        ]),
        UnitCategory(name: "时间", units: [
            UnitDef(name: "秒", factor: 1),
            UnitDef(name: "分钟", factor: 60),
            UnitDef(name: "小时", factor: 3600),
            UnitDef(name: "天", factor: 86400),
            UnitDef(name: "周", factor: 604800)
        ])
    ]
}

enum UnitConverter {
    static func convert(_ value: Double, category: UnitCategory, from: UnitDef, to: UnitDef) -> Double? {
        guard from.factor > 0, to.factor > 0 else { return nil }
        return value * from.factor / to.factor
    }
}

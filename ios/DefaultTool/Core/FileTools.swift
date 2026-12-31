import Foundation
import CryptoKit

struct FileEntry: Identifiable, Hashable {
    let url: URL
    let name: String
    let isDirectory: Bool
    let size: Int64
    let modified: Date

    var id: String { url.path }
}

enum FileTools {

    static var documents: URL {
        FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
    }

    static func list(_ directory: URL) -> [FileEntry] {
        let keys: [URLResourceKey] = [.isDirectoryKey, .fileSizeKey, .contentModificationDateKey, .isRegularFileKey]
        guard let urls = try? FileManager.default.contentsOfDirectory(
            at: directory,
            includingPropertiesForKeys: keys,
            options: [.skipsHiddenFiles]
        ) else { return [] }
        let entries: [FileEntry] = urls.compactMap { url in
            let values = try? url.resourceValues(forKeys: Set(keys))
            let isDirectory = values?.isDirectory ?? false
            let size = isDirectory ? 0 : Int64(values?.fileSize ?? 0)
            let modified = values?.contentModificationDate ?? Date.distantPast
            return FileEntry(url: url, name: url.lastPathComponent, isDirectory: isDirectory, size: size, modified: modified)
        }
        return entries.sorted { lhs, rhs in
            if lhs.isDirectory != rhs.isDirectory { return lhs.isDirectory }
            return lhs.name.localizedStandardCompare(rhs.name) == .orderedAscending
        }
    }

    private static func readChunks(_ url: URL, _ body: (Data) -> Void) -> Bool {
        guard let handle = try? FileHandle(forReadingFrom: url) else { return false }
        defer { try? handle.close() }
        while true {
            let chunk = (try? handle.read(upToCount: 1_048_576)) ?? Data()
            if chunk.isEmpty { break }
            body(chunk)
        }
        return true
    }

    static let hashAlgorithms = ["MD5", "SHA-1", "SHA-256", "SHA-512"]

    /// 流式读取文件计算摘要，支持大文件
    static func hashFile(_ url: URL, algorithm: String) -> String {
        switch algorithm {
        case "MD5":
            var hasher = Insecure.MD5()
            guard readChunks(url, { hasher.update(data: $0) }) else { return L.t("无法读取文件") }
            return hasher.finalize().map { String(format: "%02x", $0) }.joined()
        case "SHA-1":
            var hasher = Insecure.SHA1()
            guard readChunks(url, { hasher.update(data: $0) }) else { return L.t("无法读取文件") }
            return hasher.finalize().map { String(format: "%02x", $0) }.joined()
        case "SHA-256":
            var hasher = SHA256()
            guard readChunks(url, { hasher.update(data: $0) }) else { return L.t("无法读取文件") }
            return hasher.finalize().map { String(format: "%02x", $0) }.joined()
        default:
            var hasher = SHA512()
            guard readChunks(url, { hasher.update(data: $0) }) else { return L.t("无法读取文件") }
            return hasher.finalize().map { String(format: "%02x", $0) }.joined()
        }
    }

    @discardableResult
    static func createFolder(in parent: URL, name: String) -> URL? {
        let trimmed = name.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return nil }
        let target = parent.appendingPathComponent(trimmed, isDirectory: true)
        do {
            try FileManager.default.createDirectory(at: target, withIntermediateDirectories: true)
            return target
        } catch {
            return nil
        }
    }

    @discardableResult
    static func delete(_ url: URL) -> Bool {
        do {
            try FileManager.default.removeItem(at: url)
            return true
        } catch {
            return false
        }
    }

    static func relativePath(for url: URL) -> String {
        let root = documents.path
        let path = url.path
        if path == root { return L.t("内部存储") }
        if path.hasPrefix(root) {
            let relative = String(path.dropFirst(root.count))
            return L.t("内部存储") + relative
        }
        return url.lastPathComponent
    }
}

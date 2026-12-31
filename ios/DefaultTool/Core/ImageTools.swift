import UIKit
import CoreImage
import CoreImage.CIFilterBuiltins

enum ImageTools {

    static var outputDirectory: URL {
        let base = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
        let dir = base.appendingPathComponent(L.t("DefaultTool输出"), isDirectory: true)
        if !FileManager.default.fileExists(atPath: dir.path) {
            try? FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true)
        }
        return dir
    }

    /// 二维码生成
    static func qrCode(from text: String) -> UIImage? {
        guard !text.isEmpty else { return nil }
        let filter = CIFilter.qrCodeGenerator()
        filter.message = Data(text.utf8)
        filter.correctionLevel = "M"
        guard let output = filter.outputImage else { return nil }
        let scaled = output.transformed(by: CGAffineTransform(scaleX: 12, y: 12))
        let context = CIContext()
        guard let cgImage = context.createCGImage(scaled, from: scaled.extent) else { return nil }
        return UIImage(cgImage: cgImage)
    }

    /// 纯色图片
    static func solidImage(size: CGSize, color: UIColor) -> UIImage {
        let format = UIGraphicsImageRendererFormat.default()
        format.scale = 1
        format.opaque = true
        return UIGraphicsImageRenderer(size: size, format: format).image { context in
            color.setFill()
            context.fill(CGRect(origin: .zero, size: size))
        }
    }

    /// 修正方向
    static func normalize(_ image: UIImage) -> UIImage {
        if image.imageOrientation == .up { return image }
        let format = UIGraphicsImageRendererFormat.default()
        format.scale = image.scale
        format.opaque = false
        return UIGraphicsImageRenderer(size: image.size, format: format).image { _ in
            image.draw(in: CGRect(origin: .zero, size: image.size))
        }
    }

    /// 压缩：限制最长边并选择 JPEG 质量
    static func compress(_ image: UIImage, maxEdge: CGFloat, quality: CGFloat) -> (data: Data, size: CGSize)? {
        let source = normalize(image)
        let width = source.size.width
        let height = source.size.height
        guard width > 0, height > 0 else { return nil }
        let ratio = min(1, maxEdge / max(width, height))
        let target = CGSize(width: max(1, floor(width * ratio)), height: max(1, floor(height * ratio)))
        let format = UIGraphicsImageRendererFormat.default()
        format.scale = 1
        format.opaque = true
        let resized = UIGraphicsImageRenderer(size: target, format: format).image { context in
            UIColor.white.setFill()
            context.fill(CGRect(origin: .zero, size: target))
            source.draw(in: CGRect(origin: .zero, size: target))
        }
        guard let data = resized.jpegData(compressionQuality: quality) else { return nil }
        return (data, target)
    }

    /// N×N 切图
    static func gridSlices(_ image: UIImage, columns: Int) -> [UIImage] {
        let source = normalize(image)
        guard let cgImage = source.cgImage, columns >= 2 else { return [] }
        let width = cgImage.width
        let height = cgImage.height
        let cellWidth = width / columns
        let cellHeight = height / columns
        guard cellWidth > 0, cellHeight > 0 else { return [] }
        var slices: [UIImage] = []
        for row in 0..<columns {
            for col in 0..<columns {
                let rect = CGRect(x: col * cellWidth, y: row * cellHeight, width: cellWidth, height: cellHeight)
                if let cropped = cgImage.cropping(to: rect) {
                    slices.append(UIImage(cgImage: cropped))
                }
            }
        }
        return slices
    }

    /// 平均主色
    static func dominantColor(_ image: UIImage) -> UIColor {
        let source = normalize(image)
        guard let cgImage = source.cgImage else { return .systemPurple }
        var pixel = [UInt8](repeating: 0, count: 4)
        let colorSpace = CGColorSpaceCreateDeviceRGB()
        let bitmapInfo = CGImageAlphaInfo.noneSkipLast.rawValue | CGBitmapInfo.byteOrder32Big.rawValue
        guard let context = CGContext(
            data: &pixel,
            width: 1,
            height: 1,
            bitsPerComponent: 8,
            bytesPerRow: 4,
            space: colorSpace,
            bitmapInfo: bitmapInfo
        ) else { return .systemPurple }
        context.interpolationQuality = .medium
        context.draw(cgImage, in: CGRect(x: 0, y: 0, width: 1, height: 1))
        return UIColor(
            red: CGFloat(pixel[0]) / 255,
            green: CGFloat(pixel[1]) / 255,
            blue: CGFloat(pixel[2]) / 255,
            alpha: 1
        )
    }

    /// 量化调色板：返回占比最高的若干颜色
    static func palette(_ image: UIImage, limit: Int = 6) -> [(color: UIColor, ratio: Double)] {
        let source = normalize(image)
        guard let cgImage = source.cgImage else { return [] }
        let side = 48
        var buffer = [UInt8](repeating: 0, count: side * side * 4)
        let colorSpace = CGColorSpaceCreateDeviceRGB()
        let bitmapInfo = CGImageAlphaInfo.noneSkipLast.rawValue | CGBitmapInfo.byteOrder32Big.rawValue
        guard let context = CGContext(
            data: &buffer,
            width: side,
            height: side,
            bitsPerComponent: 8,
            bytesPerRow: side * 4,
            space: colorSpace,
            bitmapInfo: bitmapInfo
        ) else { return [] }
        context.interpolationQuality = .low
        context.draw(cgImage, in: CGRect(x: 0, y: 0, width: side, height: side))

        var buckets: [Int: (r: Int, g: Int, b: Int, count: Int)] = [:]
        for index in stride(from: 0, to: buffer.count, by: 4) {
            let r = Int(buffer[index])
            let g = Int(buffer[index + 1])
            let b = Int(buffer[index + 2])
            let key = ((r >> 5) << 6) | ((g >> 5) << 3) | (b >> 5)
            var bucket = buckets[key] ?? (0, 0, 0, 0)
            bucket.r += r
            bucket.g += g
            bucket.b += b
            bucket.count += 1
            buckets[key] = bucket
        }
        let total = side * side
        let top = buckets.values.sorted { $0.count > $1.count }.prefix(limit)
        return top.map { item in
            let count = max(item.count, 1)
            let color = UIColor(
                red: CGFloat(item.r / count) / 255,
                green: CGFloat(item.g / count) / 255,
                blue: CGFloat(item.b / count) / 255,
                alpha: 1
            )
            return (color, Double(item.count) / Double(total))
        }
    }

    @discardableResult
    static func save(_ data: Data, name: String) -> URL? {
        let url = outputDirectory.appendingPathComponent(name)
        do {
            try data.write(to: url, options: .atomic)
            return url
        } catch {
            return nil
        }
    }

    @discardableResult
    static func saveImage(_ image: UIImage, name: String, asPNG: Bool = false) -> URL? {
        let data = asPNG ? image.pngData() : image.jpegData(compressionQuality: 0.92)
        guard let data else { return nil }
        return save(data, name: name)
    }
}

extension UIColor {
    var hexString: String {
        var r: CGFloat = 0, g: CGFloat = 0, b: CGFloat = 0, a: CGFloat = 0
        getRed(&r, green: &g, blue: &b, alpha: &a)
        return String(format: "#%02X%02X%02X", Int(round(r * 255)), Int(round(g * 255)), Int(round(b * 255)))
    }

    var rgbString: String {
        var r: CGFloat = 0, g: CGFloat = 0, b: CGFloat = 0, a: CGFloat = 0
        getRed(&r, green: &g, blue: &b, alpha: &a)
        return "rgb(\(Int(round(r * 255))), \(Int(round(g * 255))), \(Int(round(b * 255))))"
    }

    var hslString: String {
        var r: CGFloat = 0, g: CGFloat = 0, b: CGFloat = 0, a: CGFloat = 0
        getRed(&r, green: &g, blue: &b, alpha: &a)
        let maxValue = max(r, g, b)
        let minValue = min(r, g, b)
        let delta = maxValue - minValue
        var hue: CGFloat = 0
        if delta > 0 {
            if maxValue == r {
                hue = ((g - b) / delta).truncatingRemainder(dividingBy: 6)
            } else if maxValue == g {
                hue = (b - r) / delta + 2
            } else {
                hue = (r - g) / delta + 4
            }
            hue *= 60
            if hue < 0 { hue += 360 }
        }
        let lightness = (maxValue + minValue) / 2
        let saturation = delta == 0 ? 0 : delta / (1 - abs(2 * lightness - 1))
        return String(format: "hsl(%.0f, %.0f%%, %.0f%%)", hue, saturation * 100, lightness * 100)
    }
}

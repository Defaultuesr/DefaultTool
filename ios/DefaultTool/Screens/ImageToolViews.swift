import SwiftUI
import PhotosUI
import UIKit

// MARK: - 相册选择卡片

struct PhotoInputCard: View {
    let title: String
    let hint: String
    @Binding var image: UIImage?
    @State private var pickerItem: PhotosPickerItem?

    var body: some View {
        SectionCard(title: title, icon: "photo.on.rectangle") {
            PhotosPicker(selection: $pickerItem, matching: .images) {
                HStack {
                    Image(systemName: "photo.badge.plus")
                        .foregroundStyle(.tint)
                    Text(image == nil ? L.t("从相册选择图片") : L.t("重新选择图片"))
                    Spacer()
                    if image != nil {
                        Image(systemName: "checkmark.circle.fill")
                            .foregroundStyle(.green)
                    }
                }
                .padding(12)
                .background(
                    RoundedRectangle(cornerRadius: 12, style: .continuous)
                        .fill(Color(.tertiarySystemFill))
                )
            }
            .onChange(of: pickerItem) { newItem in
                guard let newItem else { return }
                Task {
                    if let data = try? await newItem.loadTransferable(type: Data.self),
                       let loaded = UIImage(data: data) {
                        await MainActor.run {
                            image = loaded
                        }
                    }
                }
            }

            if let image {
                Image(uiImage: image)
                    .resizable()
                    .scaledToFit()
                    .frame(maxHeight: 190)
                    .frame(maxWidth: .infinity)
                    .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                Text(L.f("原图 %d × %d · %s", Int(image.size.width), Int(image.size.height), TextTools.formatBytes(Int64(image.jpegData(compressionQuality: 1)?.count ?? 0))))
                    .font(.caption)
                    .foregroundStyle(.secondary)
            } else {
                Text(hint)
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
        }
    }
}

// MARK: - 二维码生成

struct QRCodeView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var text = ""
    @State private var image: UIImage?
    @State private var toast: String?

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("二维码内容")) {
                MultiLineInput(placeholder: L.t("输入网址、文本或任意内容"), text: $text, minHeight: 80, monospaced: false)
                HStack(spacing: 10) {
                    AccentButton(title: L.t("生成二维码"), icon: "qrcode", disabled: text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty) {
                        image = ImageTools.qrCode(from: text)
                        if image == nil { toast = L.t("生成失败") }
                    }
                    SecondaryButton(title: L.t("清空"), icon: "trash") {
                        text = ""
                        image = nil
                    }
                    .frame(width: 96)
                }
            }
            if let image {
                SectionCard(title: L.t("预览"), icon: "qrcode.viewfinder") {
                    Image(uiImage: image)
                        .interpolation(.none)
                        .resizable()
                        .scaledToFit()
                        .frame(maxWidth: 260)
                        .padding(12)
                        .background(RoundedRectangle(cornerRadius: 16).fill(Color.white))
                        .frame(maxWidth: .infinity)
                    AccentButton(title: L.t("保存到文件"), icon: "square.and.arrow.down") {
                        if let url = ImageTools.saveImage(image, name: "qr_\(Int(Date().timeIntervalSince1970)).png", asPNG: true) {
                            toast = L.f("已保存：%s", url.lastPathComponent)
                        } else {
                            toast = L.t("保存失败")
                        }
                    }
                }
            }
        }
        .toast($toast)
    }
}

// MARK: - 图片压缩

struct CompressView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var image: UIImage?
    @State private var maxEdge: Double = 1600
    @State private var quality: Double = 0.75
    @State private var resultData: Data?
    @State private var resultSize = CGSize.zero
    @State private var preview: UIImage?
    @State private var toast: String?

    var body: some View {
        ToolPage {
            PhotoInputCard(title: L.t("选择图片"), hint: L.t("支持 JPG / PNG / HEIC 等系统可解码格式，压缩全部在本机完成。"), image: $image)

            SectionCard(title: L.t("压缩参数")) {
                HStack {
                    Text(L.t("最长边"))
                    Spacer()
                    Text("\(Int(maxEdge)) px")
                        .font(.system(.subheadline, design: .monospaced).weight(.semibold))
                        .foregroundStyle(store.accentColor)
                }
                Slider(value: $maxEdge, in: 400...4096, step: 50).tint(store.accentColor)
                HStack {
                    Text(L.t("JPEG 质量"))
                    Spacer()
                    Text(String(format: "%.2f", quality))
                        .font(.system(.subheadline, design: .monospaced).weight(.semibold))
                        .foregroundStyle(store.accentColor)
                }
                Slider(value: $quality, in: 0.1...1.0, step: 0.05).tint(store.accentColor)
                AccentButton(title: L.t("开始压缩"), icon: "arrow.down.doc.fill", disabled: image == nil) {
                    guard let image, let output = ImageTools.compress(image, maxEdge: CGFloat(maxEdge), quality: CGFloat(quality)) else {
                        toast = L.t("压缩失败")
                        return
                    }
                    resultData = output.data
                    resultSize = output.size
                    preview = UIImage(data: output.data)
                    toast = L.t("压缩完成")
                }
            }

            if let resultData, let preview {
                SectionCard(title: L.t("压缩结果"), icon: "checkmark.seal") {
                    Image(uiImage: preview)
                        .resizable()
                        .scaledToFit()
                        .frame(maxHeight: 200)
                        .frame(maxWidth: .infinity)
                        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                    ResultBox(title: L.t("输出信息"), text: L.f("尺寸：%d × %d px\n体积：%s", Int(resultSize.width), Int(resultSize.height), TextTools.formatBytes(Int64(resultData.count))), copyable: false)
                    AccentButton(title: L.t("保存到文件"), icon: "square.and.arrow.down") {
                        if let url = ImageTools.save(resultData, name: "compressed_\(Int(Date().timeIntervalSince1970)).jpg") {
                            toast = L.f("已保存：%s", url.lastPathComponent)
                        } else {
                            toast = L.t("保存失败")
                        }
                    }
                }
            }
        }
        .toast($toast)
    }
}

// MARK: - 九宫格切图

struct GridSliceView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var image: UIImage?
    @State private var columns = 3
    @State private var slices: [UIImage] = []
    @State private var toast: String?

    var body: some View {
        ToolPage {
            PhotoInputCard(title: L.t("选择图片"), hint: L.t("按正方形网格切分，适合九宫格朋友圈、拼图封面等场景。"), image: $image)

            SectionCard(title: L.t("切分设置")) {
                Picker(L.t("网格"), selection: $columns) {
                    Text("2 × 2").tag(2)
                    Text("3 × 3").tag(3)
                    Text("4 × 4").tag(4)
                }
                .pickerStyle(.segmented)
                AccentButton(title: L.t("切分图片"), icon: "square.grid.3x3", disabled: image == nil) {
                    guard let image else { return }
                    slices = ImageTools.gridSlices(image, columns: columns)
                    toast = slices.isEmpty ? L.t("切分失败") : L.f("已切成 %d 张", slices.count)
                }
                if !slices.isEmpty {
                    AccentButton(title: L.t("全部保存到文件"), icon: "square.and.arrow.down") {
                        let stamp = Int(Date().timeIntervalSince1970)
                        var saved = 0
                        for (index, slice) in slices.enumerated() {
                            if ImageTools.saveImage(slice, name: "grid_\(stamp)_\(index + 1).png", asPNG: true) != nil {
                                saved += 1
                            }
                        }
                        toast = L.f("已保存 %d 张到「%s」", saved, L.t("DefaultTool输出"))
                    }
                }
            }

            if !slices.isEmpty {
                SectionCard(title: L.f("切分结果 · %d 张", slices.count), icon: "square.grid.3x3.fill") {
                    LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 8), count: columns), spacing: 8) {
                        ForEach(slices.indices, id: \.self) { index in
                            Image(uiImage: slices[index])
                                .resizable()
                                .scaledToFit()
                                .clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
                                .overlay(alignment: .bottomTrailing) {
                                    Text("\(index + 1)")
                                        .font(.caption2.weight(.bold))
                                        .padding(4)
                                        .background(Circle().fill(Color.black.opacity(0.55)))
                                        .foregroundStyle(.white)
                                        .padding(4)
                                }
                        }
                    }
                }
            }
        }
        .toast($toast)
    }
}

// MARK: - 主色提取

struct PaletteView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var image: UIImage?
    @State private var dominant: UIColor?
    @State private var palette: [(color: UIColor, ratio: Double)] = []
    @State private var toast: String?

    var body: some View {
        ToolPage {
            PhotoInputCard(title: L.t("选择图片"), hint: L.t("提取图片平均主色与占比最高的配色，用于配色参考或主题色。"), image: $image)

            SectionCard(title: L.t("提取")) {
                AccentButton(title: L.t("分析主色与配色"), icon: "paintpalette", disabled: image == nil) {
                    guard let image else { return }
                    dominant = ImageTools.dominantColor(image)
                    palette = ImageTools.palette(image)
                    toast = L.t("分析完成")
                }
            }

            if let dominant {
                SectionCard(title: L.t("平均主色"), icon: "eyedropper") {
                    HStack(spacing: 14) {
                        RoundedRectangle(cornerRadius: 16, style: .continuous)
                            .fill(Color(dominant))
                            .frame(width: 72, height: 72)
                            .overlay(RoundedRectangle(cornerRadius: 16).stroke(Color.primary.opacity(0.08)))
                        VStack(alignment: .leading, spacing: 4) {
                            Text(dominant.hexString)
                                .font(.system(.headline, design: .monospaced))
                            Text(dominant.rgbString)
                                .font(.caption)
                                .foregroundStyle(.secondary)
                            Text(dominant.hslString)
                                .font(.caption)
                                .foregroundStyle(.secondary)
                        }
                        Spacer()
                        Button {
                            UIPasteboard.general.string = dominant.hexString
                            toast = L.f("已复制 %s", dominant.hexString)
                        } label: {
                            Image(systemName: "doc.on.doc")
                        }
                        .buttonStyle(.bordered)
                        .controlSize(.small)
                    }
                }
            }

            if !palette.isEmpty {
                SectionCard(title: L.t("主要配色"), icon: "swatchpalette") {
                    ForEach(palette.indices, id: \.self) { index in
                        let item = palette[index]
                        HStack(spacing: 12) {
                            RoundedRectangle(cornerRadius: 8, style: .continuous)
                                .fill(Color(item.color))
                                .frame(width: 36, height: 36)
                                .overlay(RoundedRectangle(cornerRadius: 8).stroke(Color.primary.opacity(0.08)))
                            VStack(alignment: .leading, spacing: 2) {
                                Text(item.color.hexString)
                                    .font(.system(.subheadline, design: .monospaced))
                                Text(item.color.rgbString)
                                    .font(.caption2)
                                    .foregroundStyle(.secondary)
                            }
                            Spacer()
                            Text(String(format: "%.1f%%", item.ratio * 100))
                                .font(.footnote)
                                .foregroundStyle(.secondary)
                            Button {
                                UIPasteboard.general.string = item.color.hexString
                                toast = L.f("已复制 %s", item.color.hexString)
                            } label: {
                                Image(systemName: "doc.on.doc")
                            }
                            .buttonStyle(.bordered)
                            .controlSize(.small)
                        }
                        if index < palette.count - 1 { Divider() }
                    }
                }
            }
        }
        .toast($toast)
    }
}

// MARK: - 纯色图片

struct SolidColorView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var color = Color(hex: "#6B5CE7")
    @State private var widthText = "1080"
    @State private var heightText = "1920"
    @State private var preview: UIImage?
    @State private var toast: String?

    private var size: CGSize? {
        guard let width = Int(widthText), let height = Int(heightText),
              width > 0, height > 0, width <= 8192, height <= 8192 else { return nil }
        return CGSize(width: width, height: height)
    }

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("颜色与尺寸")) {
                ColorPicker(L.t("选择颜色"), selection: $color, supportsOpacity: false)
                HStack(spacing: 10) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(L.t("宽度 (px)")).font(.caption).foregroundStyle(.secondary)
                        TextField("1080", text: $widthText)
                            .keyboardType(.numberPad)
                            .inputBox()
                    }
                    VStack(alignment: .leading, spacing: 4) {
                        Text(L.t("高度 (px)")).font(.caption).foregroundStyle(.secondary)
                        TextField("1920", text: $heightText)
                            .keyboardType(.numberPad)
                            .inputBox()
                    }
                }
                AccentButton(title: L.t("生成纯色图片"), icon: "square.fill", disabled: size == nil) {
                    guard let size else {
                        toast = L.t("尺寸范围 1-8192 px")
                        return
                    }
                    preview = ImageTools.solidImage(size: size, color: UIColor(color))
                    toast = L.f("已生成 %d × %d", Int(size.width), Int(size.height))
                }
            }

            if let preview {
                SectionCard(title: L.t("预览"), icon: "photo") {
                    Image(uiImage: preview)
                        .resizable()
                        .scaledToFit()
                        .frame(maxHeight: 220)
                        .frame(maxWidth: .infinity)
                        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                    AccentButton(title: L.t("保存 PNG 到文件"), icon: "square.and.arrow.down") {
                        if let url = ImageTools.saveImage(preview, name: "solid_\(UUID().uuidString.prefix(6)).png", asPNG: true) {
                            toast = L.f("已保存：%s", url.lastPathComponent)
                        } else {
                            toast = L.t("保存失败")
                        }
                    }
                }
            }
        }
        .toast($toast)
    }
}

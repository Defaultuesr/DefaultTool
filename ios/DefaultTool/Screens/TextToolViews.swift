import SwiftUI

// MARK: - Base64

struct Base64View: View {
    @EnvironmentObject private var store: ToolStore
    @State private var input = ""
    @State private var output = ""
    @State private var mode = 0
    @State private var toast: String?

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("输入")) {
                Picker(L.t("模式"), selection: $mode) {
                    Text(L.t("编码")).tag(0)
                    Text(L.t("解码")).tag(1)
                }
                .pickerStyle(.segmented)
                MultiLineInput(placeholder: mode == 0 ? L.t("输入要编码的文本") : L.t("输入 Base64 字符串"), text: $input)
                HStack(spacing: 10) {
                    AccentButton(title: mode == 0 ? L.t("编码为 Base64") : L.t("解码为文本"), icon: "arrow.right.circle.fill", disabled: input.isEmpty) {
                        let result = mode == 0 ? TextTools.base64Encode(input) : TextTools.base64Decode(input)
                        output = result
                        if store.autoCopy && !result.isEmpty {
                            UIPasteboard.general.string = result
                            toast = L.t("结果已复制")
                        }
                    }
                    SecondaryButton(title: L.t("清空"), icon: "trash") {
                        input = ""
                        output = ""
                    }
                    .frame(width: 96)
                }
            }
            if !output.isEmpty {
                ResultBox(title: L.t("结果"), text: output)
            }
        }
        .toast($toast)
    }
}

// MARK: - URL 编解码

struct URLCodecView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var input = ""
    @State private var output = ""
    @State private var mode = 0
    @State private var toast: String?

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("输入")) {
                Picker(L.t("模式"), selection: $mode) {
                    Text(L.t("URL 编码")).tag(0)
                    Text(L.t("URL 解码")).tag(1)
                }
                .pickerStyle(.segmented)
                MultiLineInput(placeholder: mode == 0 ? L.t("输入要编码的文本，如 你好 world") : L.t("输入含 %XX 的字符串"), text: $input)
                HStack(spacing: 10) {
                    AccentButton(title: mode == 0 ? L.t("URL 编码") : L.t("URL 解码"), icon: "arrow.right.circle.fill", disabled: input.isEmpty) {
                        output = mode == 0 ? TextTools.urlEncode(input) : TextTools.urlDecode(input)
                        if store.autoCopy && !output.isEmpty {
                            UIPasteboard.general.string = output
                            toast = L.t("结果已复制")
                        }
                    }
                    SecondaryButton(title: L.t("清空"), icon: "trash") {
                        input = ""
                        output = ""
                    }
                    .frame(width: 96)
                }
            }
            if !output.isEmpty {
                ResultBox(title: L.t("结果"), text: output)
            }
        }
        .toast($toast)
    }
}

// MARK: - 哈希摘要

struct HashView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var input = ""
    @State private var results: [String: String] = [:]
    @State private var toast: String?

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("输入文本")) {
                MultiLineInput(placeholder: L.t("输入要计算摘要的文本"), text: $input)
                HStack(spacing: 10) {
                    AccentButton(title: L.t("计算全部摘要"), icon: "number", disabled: input.isEmpty) {
                        var computed: [String: String] = [:]
                        for algorithm in TextTools.hashAlgorithms {
                            computed[algorithm] = TextTools.hash(input, algorithm: algorithm)
                        }
                        results = computed
                    }
                    SecondaryButton(title: L.t("清空"), icon: "trash") {
                        input = ""
                        results = [:]
                    }
                    .frame(width: 96)
                }
                Text(L.t("摘要实时计算，全部在本地完成，不会上传输入内容。"))
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
            if !results.isEmpty {
                ForEach(TextTools.hashAlgorithms, id: \.self) { algorithm in
                    ResultBox(title: algorithm, text: results[algorithm] ?? "")
                }
            }
        }
        .toast($toast)
    }
}

// MARK: - AES 加解密

struct AESView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var input = ""
    @State private var secret = ""
    @State private var output = ""
    @State private var mode = 0
    @State private var toast: String?

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("参数")) {
                Picker(L.t("模式"), selection: $mode) {
                    Text(L.t("加密")).tag(0)
                    Text(L.t("解密")).tag(1)
                }
                .pickerStyle(.segmented)
                TextField(L.t("密钥（任意长度，内部做 SHA-256 派生）"), text: $secret)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .inputBox()
                MultiLineInput(placeholder: mode == 0 ? L.t("输入明文") : L.t("输入 <IV>:<密文> 格式的 Base64"), text: $input)
                HStack(spacing: 10) {
                    AccentButton(title: mode == 0 ? L.t("AES 加密") : L.t("AES 解密"), icon: "lock.fill", disabled: input.isEmpty || secret.isEmpty) {
                        output = mode == 0 ? TextTools.aesEncrypt(input, secret: secret) : TextTools.aesDecrypt(input, secret: secret)
                        if store.autoCopy && !output.isEmpty {
                            UIPasteboard.general.string = output
                            toast = L.t("结果已复制")
                        }
                    }
                    SecondaryButton(title: L.t("清空"), icon: "trash") {
                        input = ""
                        output = ""
                    }
                    .frame(width: 96)
                }
                Text(L.t("算法：AES-128-CBC / PKCS7Padding，随机 16 字节 IV，输出格式为 Base64(IV):Base64(密文)，与 Android 端互通。"))
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
            if !output.isEmpty {
                ResultBox(title: L.t("结果"), text: output)
            }
        }
        .toast($toast)
    }
}

// MARK: - JSON

struct JSONView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var input = ""
    @State private var output = ""
    @State private var toast: String?

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("输入 JSON")) {
                MultiLineInput(placeholder: "{\"name\":\"DefaultTool\",\"version\":\"1.0.0\"}", text: $input)
                HStack(spacing: 10) {
                    AccentButton(title: L.t("格式化"), icon: "curlybraces", disabled: input.isEmpty) {
                        output = TextTools.formatJSON(input)
                        if store.autoCopy { UIPasteboard.general.string = output; toast = L.t("结果已复制") }
                    }
                    SecondaryButton(title: L.t("压缩"), icon: "arrow.down.right.and.arrow.up.left") {
                        output = TextTools.formatJSON(input, compact: true)
                        if store.autoCopy { UIPasteboard.general.string = output; toast = L.t("结果已复制") }
                    }
                    SecondaryButton(title: L.t("清空"), icon: "trash") {
                        input = ""
                        output = ""
                    }
                }
            }
            if !output.isEmpty {
                ResultBox(title: L.t("结果"), text: output)
            }
        }
        .toast($toast)
    }
}

// MARK: - 时间戳

struct TimestampView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var tsInput = ""
    @State private var millis = false
    @State private var dateResult = ""
    @State private var dateInput = ""
    @State private var tsResult = ""
    @State private var toast: String?

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("时间戳 → 日期")) {
                TextField(L.t("输入 Unix 时间戳"), text: $tsInput)
                    .keyboardType(.numbersAndPunctuation)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .inputBox()
                    .onChange(of: tsInput) { newValue in
                        dateResult = newValue.isEmpty ? "" : TextTools.timestampToDate(newValue, millis: millis)
                    }
                Toggle(L.t("按毫秒解析"), isOn: $millis)
                    .tint(store.accentColor)
                    .onChange(of: millis) { _ in
                        dateResult = tsInput.isEmpty ? "" : TextTools.timestampToDate(tsInput, millis: millis)
                    }
                if !dateResult.isEmpty {
                    ResultBox(title: L.t("转换结果"), text: dateResult)
                }
                HStack(spacing: 10) {
                    SecondaryButton(title: L.t("填入当前秒"), icon: "clock") {
                        tsInput = TextTools.nowTimestamp(millis: false)
                        millis = false
                    }
                    SecondaryButton(title: L.t("填入当前毫秒"), icon: "clock.badge") {
                        tsInput = TextTools.nowTimestamp(millis: true)
                        millis = true
                    }
                }
            }
            SectionCard(title: L.t("日期 → 时间戳")) {
                TextField("yyyy-MM-dd HH:mm:ss", text: $dateInput)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .inputBox()
                    .onChange(of: dateInput) { newValue in
                        tsResult = newValue.isEmpty ? "" : TextTools.dateToTimestamp(newValue)
                    }
                if !tsResult.isEmpty {
                    ResultBox(title: L.t("转换结果"), text: tsResult)
                }
            }
        }
        .toast($toast)
    }
}

// MARK: - 随机密码

struct PasswordView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var length: Double = 16
    @State private var useUpper = true
    @State private var useLower = true
    @State private var useDigits = true
    @State private var useSymbols = true
    @State private var passwords: [String] = []
    @State private var toast: String?

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("生成规则")) {
                HStack {
                    Text(L.t("长度"))
                    Spacer()
                    Text("\(Int(length))")
                        .font(.system(.subheadline, design: .monospaced).weight(.semibold))
                        .foregroundStyle(store.accentColor)
                }
                Slider(value: $length, in: 4...64, step: 1)
                    .tint(store.accentColor)
                Toggle(L.t("大写字母 A-Z"), isOn: $useUpper).tint(store.accentColor)
                Toggle(L.t("小写字母 a-z"), isOn: $useLower).tint(store.accentColor)
                Toggle(L.t("数字 2-9"), isOn: $useDigits).tint(store.accentColor)
                Toggle(L.t("符号 !@#$…"), isOn: $useSymbols).tint(store.accentColor)
                AccentButton(title: L.t("生成 8 组密码"), icon: "key.fill") {
                    let generated = (0..<8).map { _ in
                        TextTools.randomPassword(length: Int(length), upper: useUpper, lower: useLower, digits: useDigits, symbols: useSymbols)
                    }
                    passwords = generated
                }
            }
            if !passwords.isEmpty {
                SectionCard(title: L.t("生成结果"), icon: "key") {
                    ForEach(passwords.indices, id: \.self) { index in
                        let password = passwords[index]
                        HStack {
                            Text("\(index + 1).")
                                .font(.caption)
                                .foregroundStyle(.secondary)
                                .frame(width: 22, alignment: .leading)
                            Text(password)
                                .font(.system(.callout, design: .monospaced))
                                .textSelection(.enabled)
                            Spacer(minLength: 8)
                            Button {
                                UIPasteboard.general.string = password
                                toast = L.f("已复制第 %d 组", index + 1)
                            } label: {
                                Image(systemName: "doc.on.doc")
                            }
                            .buttonStyle(.bordered)
                            .controlSize(.small)
                        }
                        if index < passwords.count - 1 { Divider() }
                    }
                }
            }
        }
        .toast($toast)
    }
}

// MARK: - UUID

struct UUIDView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var uuids: [String] = []
    @State private var count: Double = 5
    @State private var toast: String?

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("生成设置")) {
                HStack {
                    Text(L.t("数量"))
                    Spacer()
                    Text(L.f("%d 个", Int(count)))
                        .font(.system(.subheadline, design: .monospaced).weight(.semibold))
                        .foregroundStyle(store.accentColor)
                }
                Slider(value: $count, in: 1...20, step: 1)
                    .tint(store.accentColor)
                AccentButton(title: L.t("生成 UUID v4"), icon: "number.circle") {
                    uuids = (0..<Int(count)).map { _ in TextTools.uuid() }
                }
            }
            if !uuids.isEmpty {
                SectionCard(title: L.t("生成结果"), icon: "list.number") {
                    ForEach(uuids, id: \.self) { uuid in
                        HStack {
                            Text(uuid)
                                .font(.system(.callout, design: .monospaced))
                                .textSelection(.enabled)
                            Spacer(minLength: 8)
                            Button {
                                UIPasteboard.general.string = uuid
                                toast = L.t("已复制")
                            } label: {
                                Image(systemName: "doc.on.doc")
                            }
                            .buttonStyle(.bordered)
                            .controlSize(.small)
                        }
                    }
                    Divider()
                    SecondaryButton(title: L.t("复制全部"), icon: "doc.on.doc.fill") {
                        UIPasteboard.general.string = uuids.joined(separator: "\n")
                        toast = L.t("已复制全部 UUID")
                    }
                }
            }
        }
        .toast($toast)
    }
}

// MARK: - 单位换算

struct UnitView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var categoryIndex = 0
    @State private var fromIndex = 0
    @State private var toIndex = 1
    @State private var input = "1"
    @State private var toast: String?

    private var category: UnitCategory { UnitCategory.all[categoryIndex] }

    private var resultText: String {
        guard let value = Double(input.replacingOccurrences(of: ",", with: ".")),
              let from = category.units[safe: fromIndex],
              let to = category.units[safe: toIndex],
              let converted = UnitConverter.convert(value, category: category, from: from, to: to) else {
            return L.t("请输入有效数字")
        }
        return String(format: "%.10g %@", converted, to.name)
    }

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("类别")) {
                Picker(L.t("类别"), selection: $categoryIndex) {
                    ForEach(UnitCategory.all.indices, id: \.self) { index in
                        Text(UnitCategory.all[index].name).tag(index)
                    }
                }
                .pickerStyle(.segmented)
                .onChange(of: categoryIndex) { _ in
                    fromIndex = 0
                    toIndex = min(1, category.units.count - 1)
                }
            }
            SectionCard(title: L.t("换算")) {
                TextField(L.t("输入数值"), text: $input)
                    .keyboardType(.decimalPad)
                    .inputBox()
                HStack {
                    Text(L.t("原单位"))
                        .font(.footnote)
                        .foregroundStyle(.secondary)
                    Spacer()
                    Text(category.units[safe: fromIndex]?.name ?? "-")
                        .font(.subheadline.weight(.medium))
                }
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        ForEach(category.units.indices, id: \.self) { index in
                            let unit = category.units[index]
                            Button(unit.name) { fromIndex = index }
                                .font(.footnote.weight(.medium))
                                .buttonStyle(.bordered)
                                .tint(fromIndex == index ? store.accentColor : .gray)
                        }
                    }
                    .padding(.horizontal, 2)
                }
                HStack {
                    Text(L.t("目标单位"))
                        .font(.footnote)
                        .foregroundStyle(.secondary)
                    Spacer()
                    Text(category.units[safe: toIndex]?.name ?? "-")
                        .font(.subheadline.weight(.medium))
                }
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        ForEach(category.units.indices, id: \.self) { index in
                            let unit = category.units[index]
                            Button(unit.name) { toIndex = index }
                                .font(.footnote.weight(.medium))
                                .buttonStyle(.bordered)
                                .tint(toIndex == index ? store.accentColor : .gray)
                        }
                    }
                    .padding(.horizontal, 2)
                }
            }
            ResultBox(title: L.t("换算结果"), text: resultText)
        }
        .toast($toast)
    }
}

// MARK: - 我活了多久

struct LifeView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var birthday = Calendar.current.date(byAdding: .year, value: -25, to: Date()) ?? Date()
    @State private var toast: String?

    private var summary: String {
        TextTools.livedDays(birthday: birthday)
    }

    private var nextBirthdayDays: Int {
        let calendar = Calendar.current
        let now = Date()
        var components = calendar.dateComponents([.month, .day], from: birthday)
        components.year = calendar.component(.year, from: now)
        guard let thisYear = calendar.date(from: components) else { return 0 }
        let start = calendar.startOfDay(for: now)
        if thisYear < start {
            guard let nextYear = calendar.date(byAdding: .year, value: 1, to: thisYear) else { return 0 }
            return calendar.dateComponents([.day], from: start, to: nextYear).day ?? 0
        }
        return calendar.dateComponents([.day], from: start, to: thisYear).day ?? 0
    }

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("出生日期")) {
                DatePicker(L.t("选择日期"), selection: $birthday, in: ...Date(), displayedComponents: .date)
                    .datePickerStyle(.compact)
                    .environment(\.locale, Locale(identifier: "zh_CN"))
            }
            ResultBox(title: L.t("已存活"), text: summary)
            SectionCard(title: L.t("生日倒计时"), icon: "gift") {
                Text(nextBirthdayDays == 0 ? L.t("今天就是你的生日，生日快乐！") : L.f("距离下一个生日还有 %d 天", nextBirthdayDays))
                    .font(.subheadline)
                    .foregroundStyle(.primary)
            }
        }
        .toast($toast)
    }
}

extension Array {
    subscript(safe index: Int) -> Element? {
        indices.contains(index) ? self[index] : nil
    }
}

// MARK: - 进制转换
struct RadixView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var input = "2026"
    @State private var fromBase = 10
    @State private var results: [(Int, String)] = []
    @State private var toast: String?

    private let baseNames: [(Int, String)] = [(2, L.t("二进制")), (8, L.t("八进制")), (10, L.t("十进制")), (16, L.t("十六进制"))]

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("进制转换"), icon: "number.square") {
                VStack(alignment: .leading, spacing: 12) {
                    TextField(L.t("输入数字（支持负号）"), text: $input)
                        .textFieldStyle(.roundedBorder)
                    Picker(L.t("源进制"), selection: $fromBase) {
                        ForEach(baseNames, id: \.0) { base in
                            Text(base.1).tag(base.0)
                        }
                    }
                    .pickerStyle(.segmented)
                    Button(L.t("换算")) {
                        let trimmed = input.trimmingCharacters(in: .whitespaces)
                        let negative = trimmed.hasPrefix("-")
                        let digits = negative ? String(trimmed.dropFirst()) : trimmed
                        if let n = Int(digits, radix: fromBase) {
                            let sign = negative ? "-" : ""
                            results = baseNames.map { base in
                                let v = n
                                let out = base.0 == 16 ? sign + String(v, radix: 16).uppercased()
                                    : base.0 == 2 ? sign + String(v, radix: 2)
                                    : base.0 == 8 ? sign + String(v, radix: 8)
                                    : sign + String(v)
                                return (base.0, out)
                            }
                            toast = nil
                        } else {
                            results = []
                            toast = L.t("无法识别的数字或进制不匹配")
                        }
                    }
                    .buttonStyle(.borderedProminent)
                    .tint(store.accentColor)
                    if let toast {
                        Text(toast).font(.caption).foregroundStyle(.red)
                    }
                    ForEach(results, id: \.0) { base, out in
                        HStack {
                            Text((baseNames.first { $0.0 == base }?.1 ?? "") + ":")
                                .font(.callout)
                                .foregroundStyle(.secondary)
                                .frame(width: 76, alignment: .leading)
                            Text(out).font(.callout.monospaced()).textSelection(.enabled)
                            Spacer()
                            Button {
                                UIPasteboard.general.string = out
                                toast = L.t("已复制")
                            } label: {
                                Image(systemName: "doc.on.doc")
                            }
                            .buttonStyle(.borderless)
                        }
                    }
                }
            }
        }
        .toast($toast)
    }
}

// MARK: - BMI 计算器
struct BmiView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var height = "170"
    @State private var weight = "65"
    @State private var result = ""

    var body: some View {
        ToolPage {
            SectionCard(title: L.t("BMI 计算器"), icon: "figure.arms.open") {
                VStack(alignment: .leading, spacing: 12) {
                    TextField(L.t("身高 (cm)"), text: $height)
                        .keyboardType(.decimalPad)
                        .textFieldStyle(.roundedBorder)
                    TextField(L.t("体重 (kg)"), text: $weight)
                        .keyboardType(.decimalPad)
                        .textFieldStyle(.roundedBorder)
                    Button(L.t("计算 BMI")) {
                        let h = Double(height) ?? 0
                        let w = Double(weight) ?? 0
                        guard h > 0, w > 0 else {
                            result = L.t("请输入有效数值")
                            return
                        }
                        let m = h / 100
                        let bmi = w / (m * m)
                        let category: String
                        switch bmi {
                        case ..<18.5: category = L.t("偏瘦")
                        case ..<24: category = L.t("正常")
                        case ..<28: category = L.t("偏胖")
                        default: category = L.t("肥胖")
                        }
                        result = L.f("BMI：%s · %s", String(format: "%.1f", bmi), category)
                    }
                    .buttonStyle(.borderedProminent)
                    .tint(store.accentColor)
                    if !result.isEmpty {
                        Text(result).font(.callout)
                    }
                }
            }
        }
    }
}

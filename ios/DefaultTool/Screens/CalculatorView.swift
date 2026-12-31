import SwiftUI

struct CalculatorView: View {
    @EnvironmentObject private var store: ToolStore
    @State private var expression = ""
    @State private var result = ""

    private let keys: [CalcKey] = [
        CalcKey(label: "(", insert: "(", kind: .function),
        CalcKey(label: ")", insert: ")", kind: .function),
        CalcKey(label: "%", insert: "%", kind: .function),
        CalcKey(label: "⌫", insert: "__backspace__", kind: .action),
        CalcKey(label: "7", insert: "7", kind: .digit),
        CalcKey(label: "8", insert: "8", kind: .digit),
        CalcKey(label: "9", insert: "9", kind: .digit),
        CalcKey(label: "÷", insert: "/", kind: .op),
        CalcKey(label: "4", insert: "4", kind: .digit),
        CalcKey(label: "5", insert: "5", kind: .digit),
        CalcKey(label: "6", insert: "6", kind: .digit),
        CalcKey(label: "×", insert: "*", kind: .op),
        CalcKey(label: "1", insert: "1", kind: .digit),
        CalcKey(label: "2", insert: "2", kind: .digit),
        CalcKey(label: "3", insert: "3", kind: .digit),
        CalcKey(label: "−", insert: "-", kind: .op),
        CalcKey(label: "0", insert: "0", kind: .digit),
        CalcKey(label: ".", insert: ".", kind: .digit),
        CalcKey(label: "+", insert: "+", kind: .op),
        CalcKey(label: "=", insert: "__equals__", kind: .equals)
    ]

    private let functions: [FunctionChip] = [
        FunctionChip(label: "√", insert: "sqrt("),
        FunctionChip(label: "sin", insert: "sin("),
        FunctionChip(label: "cos", insert: "cos("),
        FunctionChip(label: "tan", insert: "tan("),
        FunctionChip(label: "ln", insert: "ln("),
        FunctionChip(label: "lg", insert: "log("),
        FunctionChip(label: "abs", insert: "abs("),
        FunctionChip(label: "exp", insert: "exp("),
        FunctionChip(label: "π", insert: "pi"),
        FunctionChip(label: "e", insert: "e"),
        FunctionChip(label: "^", insert: "^")
    ]

    struct FunctionChip: Identifiable {
        let label: String
        let insert: String
        var id: String { label }
    }

    struct CalcKey: Identifiable {
        let label: String
        let insert: String
        let kind: Kind
        enum Kind { case digit, op, function, action, equals }
        var id: String { label }
    }

    var body: some View {
        ToolPage {
            SectionCard {
                VStack(alignment: .leading, spacing: 10) {
                    HStack {
                        Text(L.t("表达式"))
                            .font(.footnote)
                            .foregroundStyle(.secondary)
                        Spacer()
                        Button("AC") {
                            expression = ""
                            result = ""
                        }
                        .font(.footnote.weight(.semibold))
                        .buttonStyle(.bordered)
                        .controlSize(.mini)
                    }
                    TextField(L.t("例如 sqrt(2)*pi^2+3"), text: $expression)
                        .font(.system(size: 26, weight: .medium, design: .rounded))
                        .keyboardType(.asciiCapable)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                        .multilineTextAlignment(.trailing)
                        .onChange(of: expression) { newValue in
                            result = Calculator.evaluate(newValue)
                        }
                    Divider()
                    HStack(alignment: .firstTextBaseline) {
                        Text(L.t("结果"))
                            .font(.footnote)
                            .foregroundStyle(.secondary)
                        Spacer()
                        Text(result.isEmpty ? "—" : result)
                            .font(.system(size: 30, weight: .bold, design: .rounded))
                            .foregroundStyle(store.accentColor)
                            .lineLimit(1)
                            .minimumScaleFactor(0.5)
                            .textSelection(.enabled)
                    }
                }
            }

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    ForEach(functions) { item in
                        Button(item.label) {
                            expression += item.insert
                        }
                        .font(.subheadline.weight(.medium))
                        .buttonStyle(.bordered)
                        .tint(store.accentColor)
                    }
                }
                .padding(.horizontal, 2)
            }

            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 10), count: 4), spacing: 10) {
                ForEach(keys) { key in
                    Button {
                        handle(key)
                    } label: {
                        Text(key.label)
                            .font(.system(size: 22, weight: .medium, design: .rounded))
                            .frame(maxWidth: .infinity, minHeight: 56)
                            .background(
                                RoundedRectangle(cornerRadius: 16, style: .continuous)
                                    .fill(background(for: key.kind))
                            )
                            .foregroundStyle(foreground(for: key.kind))
                    }
                    .buttonStyle(.plain)
                }
            }
        }
    }

    private func handle(_ key: CalcKey) {
        switch key.insert {
        case "__backspace__":
            if !expression.isEmpty { expression.removeLast() }
        case "__equals__":
            let value = Calculator.evaluate(expression)
            if !value.isEmpty && !value.hasPrefix(L.t("表达式错误")) && !value.hasPrefix(L.t("结果超出范围")) {
                expression = value
                result = value
            }
        default:
            expression += key.insert
        }
    }

    private func background(for kind: CalcKey.Kind) -> Color {
        switch kind {
        case .digit: return Color(.secondarySystemGroupedBackground)
        case .op: return store.accentColor.opacity(0.14)
        case .function: return Color(.secondarySystemGroupedBackground)
        case .action: return Color(.tertiarySystemFill)
        case .equals: return store.accentColor
        }
    }

    private func foreground(for kind: CalcKey.Kind) -> Color {
        switch kind {
        case .equals: return .white
        case .op: return store.accentColor
        default: return .primary
        }
    }
}

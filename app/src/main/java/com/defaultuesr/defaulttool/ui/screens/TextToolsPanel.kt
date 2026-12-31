package com.defaultuesr.defaulttool.ui.screens


import com.defaultuesr.defaulttool.i18n.Loc
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.defaultuesr.defaulttool.data.TextTools
import com.defaultuesr.defaulttool.data.ToolStore
import com.defaultuesr.defaulttool.ui.AppIcons
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.NumberPicker
import top.yukonga.miuix.kmp.basic.RadioButton
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val SECTIONS = listOf(Loc.t("编码"), Loc.t("哈希 / AES"), "JSON", Loc.t("时间"), Loc.t("密码"), Loc.t("计算器"), Loc.t("单位"), Loc.t("生命"), Loc.t("进制"), Loc.t("BMI 计算器"))

@Composable
fun TextToolsPanel(store: ToolStore, showMessage: (String) -> Unit) {
    var section by remember { mutableIntStateOf(0) }
    Column(modifier = Modifier.fillMaxWidth()) {
        TabRow(
            tabs = SECTIONS,
            selectedTabIndex = section,
            onTabSelected = { section = it },
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp)
        )
        HorizontalDivider()
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (section) {
                0 -> EncodeSection(store, showMessage)
                1 -> HashSection(store, showMessage)
                2 -> JsonSection(store, showMessage)
                3 -> TimeSection(store, showMessage)
                4 -> PasswordSection(store, showMessage)
                5 -> CalculatorSection(store, showMessage)
                6 -> UnitsSection(showMessage)
                7 -> LifeSection(showMessage)
                8 -> RadixSection(store, showMessage)
                9 -> BmiSection(store, showMessage)
            }
            Spacer(Modifier.height(48.dp))
        }
    }
}

@Composable
private fun ResultCard(title: String, value: String, store: ToolStore, showMessage: (String) -> Unit) {
    val clipboard = LocalClipboardManager.current
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MiuixTheme.textStyles.subtitle, modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    clipboard.setText(AnnotatedString(value))
                    store.addClipboard(value)
                    showMessage(Loc.t("已复制结果"))
                }) {
                    Icon(AppIcons.Copy, contentDescription = Loc.t("复制"))
                }
            }
            Text(value, style = MiuixTheme.textStyles.body2)
        }
    }
}

@Composable
private fun EncodeSection(store: ToolStore, showMessage: (String) -> Unit) {
    var input by remember { mutableStateOf(Loc.t("DefaultTool · HyperOS 工具箱")) }
    var result by remember { mutableStateOf("") }
    SmallTitle(Loc.t("Base64 / URL 编解码"))
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(value = input, onValueChange = { input = it }, label = Loc.t("输入文本"), modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { result = TextTools.base64Encode(input) }) { Text(Loc.t("Base64 编码")) }
                TextButton(text = Loc.t("Base64 解码"), onClick = { result = TextTools.base64Decode(input) })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(text = Loc.t("URL 编码"), onClick = { result = TextTools.urlEncode(input) })
                TextButton(text = Loc.t("URL 解码"), onClick = { result = TextTools.urlDecode(input) })
            }
        }
    }
    if (result.isNotBlank()) ResultCard(Loc.t("输出结果"), result, store, showMessage)
}

@Composable
private fun HashSection(store: ToolStore, showMessage: (String) -> Unit) {
    var input by remember { mutableStateOf("DefaultTool") }
    var secret by remember { mutableStateOf("defaulttool-key") }
    var result by remember { mutableStateOf("") }
    var algo by remember { mutableIntStateOf(0) }
    val algos = listOf("MD5", "SHA-1", "SHA-256", "SHA-512")
    SmallTitle(Loc.t("消息摘要与 AES 加解密"))
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(value = input, onValueChange = { input = it }, label = Loc.t("待处理文本"), modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                algos.forEachIndexed { i, name ->
                    RadioButton(selected = algo == i, onClick = { algo = i })
                    Spacer(Modifier.width(4.dp))
                    Text(name, style = MiuixTheme.textStyles.footnote2)
                    Spacer(Modifier.width(10.dp))
                }
            }
            Button(onClick = { result = TextTools.hash(input, algos[algo]) }) { Text(Loc.f("计算 %s", algos[algo])) }
            HorizontalDivider()
            TextField(value = secret, onValueChange = { secret = it }, label = Loc.t("AES 密钥"), modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(text = Loc.t("AES 加密"), onClick = { result = TextTools.aesEncrypt(input, secret) })
                TextButton(text = Loc.t("AES 解密"), onClick = { result = TextTools.aesDecrypt(input, secret) })
            }
        }
    }
    if (result.isNotBlank()) ResultCard(Loc.t("处理结果"), result, store, showMessage)
}

@Composable
private fun JsonSection(store: ToolStore, showMessage: (String) -> Unit) {
    var input by remember { mutableStateOf("{\"app\":\"DefaultTool\",\"features\":[\"MIUIX\",\"Android\"],\"free\":true}") }
    var result by remember { mutableStateOf("") }
    var indent by remember { mutableFloatStateOf(2f) }
    SmallTitle(Loc.t("JSON 格式化 / 压缩"))
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(value = input, onValueChange = { input = it }, label = Loc.t("JSON 文本"), modifier = Modifier.fillMaxWidth().height(130.dp))
            Text(Loc.f("缩进空格：%d", indent.toInt()), style = MiuixTheme.textStyles.body2)
            Slider(value = (indent - 1) / 7f, onValueChange = { indent = 1 + it * 7 })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { result = TextTools.formatJson(input, indent.toInt()) }) { Text(Loc.t("格式化")) }
                TextButton(text = Loc.t("压缩"), onClick = { result = TextTools.compactJson(input) })
            }
        }
    }
    if (result.isNotBlank()) ResultCard(Loc.t("格式化结果"), result, store, showMessage)
}

@Composable
private fun TimeSection(store: ToolStore, showMessage: (String) -> Unit) {
    var millis by remember { mutableStateOf(false) }
    var ts by remember { mutableStateOf(System.currentTimeMillis() / 1000) }
    var date by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    SmallTitle(Loc.t("时间戳 ↔ 日期"))
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(Loc.t("毫秒时间戳"), style = MiuixTheme.textStyles.body2)
                Spacer(Modifier.weight(1f))
                Switch(checked = millis, onCheckedChange = { millis = it })
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$ts", style = MiuixTheme.textStyles.subtitle, modifier = Modifier.weight(1f))
                NumberPicker(value = (ts % 1000).toInt(), onValueChange = { ts = ts - ts % 1000 + it }, range = 0..999, modifier = Modifier.height(100.dp))
            }
            TextButton(text = Loc.t("当前时间"), onClick = { ts = System.currentTimeMillis().let { if (millis) it else it / 1000 } })
            Button(onClick = { result = TextTools.timestampToDate(ts, millis) }) { Text(Loc.t("时间戳转日期")) }
            HorizontalDivider()
            TextField(value = date, onValueChange = { date = it }, label = Loc.t("日期 yyyy-MM-dd HH:mm:ss"), modifier = Modifier.fillMaxWidth())
            TextButton(text = Loc.t("日期转时间戳"), onClick = { result = TextTools.dateToTimestamp(date) })
        }
    }
    if (result.isNotBlank()) ResultCard(Loc.t("转换结果"), result, store, showMessage)
}

@Composable
private fun PasswordSection(store: ToolStore, showMessage: (String) -> Unit) {
    var length by remember { mutableFloatStateOf(16f) }
    var upper by remember { mutableStateOf(true) }
    var lower by remember { mutableStateOf(true) }
    var digit by remember { mutableStateOf(true) }
    var symbol by remember { mutableStateOf(true) }
    var output by remember { mutableStateOf("") }
    SmallTitle(Loc.t("随机密码与 UUID"))
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(Loc.f("密码长度：%d", length.toInt()), style = MiuixTheme.textStyles.body2)
            Slider(value = (length - 4) / 124f, onValueChange = { length = 4 + it * 124 })
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = upper, onCheckedChange = { upper = it }); Text(Loc.t("大写"), style = MiuixTheme.textStyles.body2)
                Spacer(Modifier.width(8.dp))
                Checkbox(checked = lower, onCheckedChange = { lower = it }); Text(Loc.t("小写"), style = MiuixTheme.textStyles.body2)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = digit, onCheckedChange = { digit = it }); Text(Loc.t("数字"), style = MiuixTheme.textStyles.body2)
                Spacer(Modifier.width(8.dp))
                Checkbox(checked = symbol, onCheckedChange = { symbol = it }); Text(Loc.t("符号"), style = MiuixTheme.textStyles.body2)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { output = TextTools.randomPassword(length.toInt(), upper, lower, digit, symbol) }) { Text(Loc.t("生成密码")) }
                TextButton(text = Loc.t("生成 UUID"), onClick = { output = TextTools.uuid() })
            }
        }
    }
    if (output.isNotBlank()) ResultCard(Loc.t("生成结果"), output, store, showMessage)
}

@Composable
private fun CalculatorSection(store: ToolStore, showMessage: (String) -> Unit) {
    var expr by remember { mutableStateOf("sqrt(144)+2^3*sin(0)") }
    var result by remember { mutableStateOf("") }
    val keys = listOf("7", "8", "9", "/", "sqrt(", "4", "5", "6", "*", "sin(", "1", "2", "3", "-", "cos(", "0", ".", "(", ")", "+", "^", "pi", "e", "ln(", "C", "⌫", "%", "abs(", "=")
    SmallTitle(Loc.t("科学计算器"))
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(value = expr, onValueChange = { expr = it }, label = Loc.t("表达式"), modifier = Modifier.fillMaxWidth())
            TextButton(text = Loc.t("计算结果"), onClick = { result = TextTools.calculate(expr) })
            keys.chunked(5).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    row.forEach { key ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                when (key) {
                                    "C" -> expr = ""
                                    "⌫" -> expr = expr.dropLast(1)
                                    "=" -> result = TextTools.calculate(expr)
                                    else -> expr += key
                                }
                            },
                            color = MiuixTheme.colorScheme.secondaryContainer
                        ) {
                            Text(key, style = MiuixTheme.textStyles.body2, modifier = Modifier.padding(vertical = 12.dp), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
    if (result.isNotBlank()) ResultCard(Loc.t("计算结果"), result, store, showMessage)
}

@Composable
private fun UnitsSection(showMessage: (String) -> Unit) {
    val categories = TextTools.Units.Category.entries
    var catIndex by remember { mutableIntStateOf(0) }
    val cat = categories[catIndex]
    var from by remember { mutableIntStateOf(0) }
    var to by remember { mutableIntStateOf(1) }
    var value by remember { mutableStateOf("1") }
    var result by remember { mutableStateOf("") }
    SmallTitle(Loc.t("单位换算"))
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TabRow(tabs = categories.map { it.label }, selectedTabIndex = catIndex, onTabSelected = {
                catIndex = it; from = 0; to = 1.coerceAtMost(categories[it].units.lastIndex)
            }, modifier = Modifier.fillMaxWidth())
            TextField(value = value, onValueChange = { value = it }, label = Loc.t("数值"), modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(Loc.t("从"), style = MiuixTheme.textStyles.body2)
                Spacer(Modifier.width(8.dp))
                NumberPicker(value = from, onValueChange = { from = it }, range = 0..cat.units.lastIndex, modifier = Modifier.height(110.dp))
                Spacer(Modifier.width(12.dp))
                Text(cat.units[from].first, style = MiuixTheme.textStyles.subtitle)
                Spacer(Modifier.weight(1f))
                Text(Loc.t("到"), style = MiuixTheme.textStyles.body2)
                Spacer(Modifier.width(8.dp))
                NumberPicker(value = to, onValueChange = { to = it }, range = 0..cat.units.lastIndex, modifier = Modifier.height(110.dp))
                Spacer(Modifier.width(12.dp))
                Text(cat.units[to].first, style = MiuixTheme.textStyles.subtitle)
            }
            TooltipBox(text = Loc.t("换算基于标准国际单位"), state = rememberTooltipState()) {
                Button(onClick = {
                    val num = value.toDoubleOrNull()
                    result = if (num == null) Loc.t("请输入有效数值") else {
                        val v = TextTools.Units.convert(num, cat, cat.units[from].first, cat.units[to].first)
                        if (v == null) Loc.t("换算失败") else "%.8g".format(v)
                    }
                }) { Text(Loc.t("换算")) }
            }
            if (result.isNotBlank()) {
                Text(Loc.f("结果：%s %s", result, cat.units[to].first), style = MiuixTheme.textStyles.subtitle)
                TextButton(text = Loc.t("复制结果"), onClick = { showMessage(Loc.f("结果已准备：%s", result)) })
            }
        }
    }
}

@Composable
private fun LifeSection(showMessage: (String) -> Unit) {
    var birth by remember { mutableLongStateOf(System.currentTimeMillis() - 10_000L * 86_400_000) }
    var result by remember { mutableStateOf(TextTools.livedDays(birth)) }
    SmallTitle(Loc.t("我活了多久"))
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(Loc.f("出生时间：%s", TextTools.timestampToDate(birth / 1000)), style = MiuixTheme.textStyles.body2)
            Slider(value = ((birth - 946_684_800_000L) / (1_400_000_000_000L)).toFloat().coerceIn(0f, 1f),
                onValueChange = { birth = 946_684_800_000L + (it * 1_400_000_000_000L).toLong() })
            Button(onClick = { result = TextTools.livedDays(birth); showMessage(Loc.t("已更新生命计时")) }) { Text(Loc.t("重新计算")) }
            Text(result, style = MiuixTheme.textStyles.body1)
        }
    }
}

@Composable
private fun RadixSection(store: ToolStore, showMessage: (String) -> Unit) {
    val clipboard = LocalClipboardManager.current
    var value by remember { mutableStateOf("2026") }
    var fromBase by remember { mutableIntStateOf(10) }
    var results by remember { mutableStateOf<Map<Int, String>?>(null) }
    var error by remember { mutableStateOf("") }
    SmallTitle(Loc.t("进制转换"))
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(value = value, onValueChange = { value = it }, label = Loc.t("输入数字（支持负号）"), modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(Loc.t("源进制"), style = MiuixTheme.textStyles.body2)
                TextTools.Radix.baseNames.keys.sorted().forEach { base ->
                    RadioButton(selected = fromBase == base, onClick = { fromBase = base; results = null })
                    Text(TextTools.Radix.baseNames[base] ?: "", style = MiuixTheme.textStyles.body2)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(text = Loc.t("换算"), onClick = {
                    val r = TextTools.Radix.convert(value, fromBase)
                    if (r == null) { error = Loc.t("无法识别的数字或进制不匹配"); results = null }
                    else { error = ""; results = r }
                })
                TextButton(text = Loc.t("复制全部"), onClick = {
                    val r = results ?: return@TextButton
                    val text = r.entries.joinToString("\n") { "${TextTools.Radix.baseNames[it.key]}: ${it.value}" }
                    clipboard.setText(AnnotatedString(text))
                    showMessage(Loc.t("已复制到剪贴板"))
                })
            }
            if (error.isNotBlank()) Text(error, style = MiuixTheme.textStyles.footnote2, color = Color(0xFFE5574F))
            results?.forEach { (base, out) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${TextTools.Radix.baseNames[base]}:", style = MiuixTheme.textStyles.body2, modifier = Modifier.weight(0.32f))
                    Text(out, style = MiuixTheme.textStyles.body2, modifier = Modifier.weight(0.68f))
                }
            }
        }
    }
}

@Composable
private fun BmiSection(store: ToolStore, showMessage: (String) -> Unit) {
    var height by remember { mutableStateOf("170") }
    var weight by remember { mutableStateOf("65") }
    var result by remember { mutableStateOf("") }
    SmallTitle(Loc.t("BMI 计算器"))
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(value = height, onValueChange = { height = it }, label = Loc.t("身高 (cm)"), modifier = Modifier.fillMaxWidth())
            TextField(value = weight, onValueChange = { weight = it }, label = Loc.t("体重 (kg)"), modifier = Modifier.fillMaxWidth())
            TextButton(text = Loc.t("计算 BMI"), onClick = {
                val h = height.toDoubleOrNull()
                val w = weight.toDoubleOrNull()
                val r = if (h == null || w == null) null else TextTools.bmi(w, h)
                result = r?.let { Loc.f("BMI：%s · %s", it.first, it.second) } ?: Loc.t("请输入有效数值")
            })
            if (result.isNotBlank()) Text(result, style = MiuixTheme.textStyles.body2)
        }
    }
    if (result.isNotBlank() && !result.startsWith(Loc.t("请输入有效数值"))) ResultCard(Loc.t("BMI 计算器"), result, store, showMessage)
}

package com.defaultuesr.defaulttool.ui.screens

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

private val SECTIONS = listOf("编码", "哈希 / AES", "JSON", "时间", "密码", "计算器", "单位", "生命")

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
                    showMessage("已复制结果")
                }) {
                    Icon(AppIcons.Copy, contentDescription = "复制")
                }
            }
            Text(value, style = MiuixTheme.textStyles.body2)
        }
    }
}

@Composable
private fun EncodeSection(store: ToolStore, showMessage: (String) -> Unit) {
    var input by remember { mutableStateOf("DefaultTool · HyperOS 工具箱") }
    var result by remember { mutableStateOf("") }
    SmallTitle("Base64 / URL 编解码")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(value = input, onValueChange = { input = it }, label = "输入文本", modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { result = TextTools.base64Encode(input) }) { Text("Base64 编码") }
                TextButton(text = "Base64 解码", onClick = { result = TextTools.base64Decode(input) })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(text = "URL 编码", onClick = { result = TextTools.urlEncode(input) })
                TextButton(text = "URL 解码", onClick = { result = TextTools.urlDecode(input) })
            }
        }
    }
    if (result.isNotBlank()) ResultCard("输出结果", result, store, showMessage)
}

@Composable
private fun HashSection(store: ToolStore, showMessage: (String) -> Unit) {
    var input by remember { mutableStateOf("DefaultTool") }
    var secret by remember { mutableStateOf("defaulttool-key") }
    var result by remember { mutableStateOf("") }
    var algo by remember { mutableIntStateOf(0) }
    val algos = listOf("MD5", "SHA-1", "SHA-256", "SHA-512")
    SmallTitle("消息摘要与 AES 加解密")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(value = input, onValueChange = { input = it }, label = "待处理文本", modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                algos.forEachIndexed { i, name ->
                    RadioButton(selected = algo == i, onClick = { algo = i })
                    Spacer(Modifier.width(4.dp))
                    Text(name, style = MiuixTheme.textStyles.footnote2)
                    Spacer(Modifier.width(10.dp))
                }
            }
            Button(onClick = { result = TextTools.hash(input, algos[algo]) }) { Text("计算 ${algos[algo]}") }
            HorizontalDivider()
            TextField(value = secret, onValueChange = { secret = it }, label = "AES 密钥", modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(text = "AES 加密", onClick = { result = TextTools.aesEncrypt(input, secret) })
                TextButton(text = "AES 解密", onClick = { result = TextTools.aesDecrypt(input, secret) })
            }
        }
    }
    if (result.isNotBlank()) ResultCard("处理结果", result, store, showMessage)
}

@Composable
private fun JsonSection(store: ToolStore, showMessage: (String) -> Unit) {
    var input by remember { mutableStateOf("{\"app\":\"DefaultTool\",\"features\":[\"MIUIX\",\"Android\"],\"free\":true}") }
    var result by remember { mutableStateOf("") }
    var indent by remember { mutableFloatStateOf(2f) }
    SmallTitle("JSON 格式化 / 压缩")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(value = input, onValueChange = { input = it }, label = "JSON 文本", modifier = Modifier.fillMaxWidth().height(130.dp))
            Text("缩进空格：${indent.toInt()}", style = MiuixTheme.textStyles.body2)
            Slider(value = (indent - 1) / 7f, onValueChange = { indent = 1 + it * 7 })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { result = TextTools.formatJson(input, indent.toInt()) }) { Text("格式化") }
                TextButton(text = "压缩", onClick = { result = TextTools.compactJson(input) })
            }
        }
    }
    if (result.isNotBlank()) ResultCard("格式化结果", result, store, showMessage)
}

@Composable
private fun TimeSection(store: ToolStore, showMessage: (String) -> Unit) {
    var millis by remember { mutableStateOf(false) }
    var ts by remember { mutableStateOf(System.currentTimeMillis() / 1000) }
    var date by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    SmallTitle("时间戳 ↔ 日期")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("毫秒时间戳", style = MiuixTheme.textStyles.body2)
                Spacer(Modifier.weight(1f))
                Switch(checked = millis, onCheckedChange = { millis = it })
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$ts", style = MiuixTheme.textStyles.subtitle, modifier = Modifier.weight(1f))
                NumberPicker(value = (ts % 1000).toInt(), onValueChange = { ts = ts - ts % 1000 + it }, range = 0..999, modifier = Modifier.height(100.dp))
            }
            TextButton(text = "当前时间", onClick = { ts = System.currentTimeMillis().let { if (millis) it else it / 1000 } })
            Button(onClick = { result = TextTools.timestampToDate(ts, millis) }) { Text("时间戳转日期") }
            HorizontalDivider()
            TextField(value = date, onValueChange = { date = it }, label = "日期 yyyy-MM-dd HH:mm:ss", modifier = Modifier.fillMaxWidth())
            TextButton(text = "日期转时间戳", onClick = { result = TextTools.dateToTimestamp(date) })
        }
    }
    if (result.isNotBlank()) ResultCard("转换结果", result, store, showMessage)
}

@Composable
private fun PasswordSection(store: ToolStore, showMessage: (String) -> Unit) {
    var length by remember { mutableFloatStateOf(16f) }
    var upper by remember { mutableStateOf(true) }
    var lower by remember { mutableStateOf(true) }
    var digit by remember { mutableStateOf(true) }
    var symbol by remember { mutableStateOf(true) }
    var output by remember { mutableStateOf("") }
    SmallTitle("随机密码与 UUID")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("密码长度：${length.toInt()}", style = MiuixTheme.textStyles.body2)
            Slider(value = (length - 4) / 124f, onValueChange = { length = 4 + it * 124 })
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = upper, onCheckedChange = { upper = it }); Text("大写", style = MiuixTheme.textStyles.body2)
                Spacer(Modifier.width(8.dp))
                Checkbox(checked = lower, onCheckedChange = { lower = it }); Text("小写", style = MiuixTheme.textStyles.body2)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = digit, onCheckedChange = { digit = it }); Text("数字", style = MiuixTheme.textStyles.body2)
                Spacer(Modifier.width(8.dp))
                Checkbox(checked = symbol, onCheckedChange = { symbol = it }); Text("符号", style = MiuixTheme.textStyles.body2)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { output = TextTools.randomPassword(length.toInt(), upper, lower, digit, symbol) }) { Text("生成密码") }
                TextButton(text = "生成 UUID", onClick = { output = TextTools.uuid() })
            }
        }
    }
    if (output.isNotBlank()) ResultCard("生成结果", output, store, showMessage)
}

@Composable
private fun CalculatorSection(store: ToolStore, showMessage: (String) -> Unit) {
    var expr by remember { mutableStateOf("sqrt(144)+2^3*sin(0)") }
    var result by remember { mutableStateOf("") }
    val keys = listOf("7", "8", "9", "/", "sqrt(", "4", "5", "6", "*", "sin(", "1", "2", "3", "-", "cos(", "0", ".", "(", ")", "+", "^", "pi", "e", "ln(", "C", "⌫", "%", "abs(", "=")
    SmallTitle("科学计算器")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(value = expr, onValueChange = { expr = it }, label = "表达式", modifier = Modifier.fillMaxWidth())
            TextButton(text = "计算结果", onClick = { result = TextTools.calculate(expr) })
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
    if (result.isNotBlank()) ResultCard("计算结果", result, store, showMessage)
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
    SmallTitle("单位换算")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TabRow(tabs = categories.map { it.label }, selectedTabIndex = catIndex, onTabSelected = {
                catIndex = it; from = 0; to = 1.coerceAtMost(categories[it].units.lastIndex)
            }, modifier = Modifier.fillMaxWidth())
            TextField(value = value, onValueChange = { value = it }, label = "数值", modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("从", style = MiuixTheme.textStyles.body2)
                Spacer(Modifier.width(8.dp))
                NumberPicker(value = from, onValueChange = { from = it }, range = 0..cat.units.lastIndex, modifier = Modifier.height(110.dp))
                Spacer(Modifier.width(12.dp))
                Text(cat.units[from].first, style = MiuixTheme.textStyles.subtitle)
                Spacer(Modifier.weight(1f))
                Text("到", style = MiuixTheme.textStyles.body2)
                Spacer(Modifier.width(8.dp))
                NumberPicker(value = to, onValueChange = { to = it }, range = 0..cat.units.lastIndex, modifier = Modifier.height(110.dp))
                Spacer(Modifier.width(12.dp))
                Text(cat.units[to].first, style = MiuixTheme.textStyles.subtitle)
            }
            TooltipBox(text = "换算基于标准国际单位", state = rememberTooltipState()) {
                Button(onClick = {
                    val num = value.toDoubleOrNull()
                    result = if (num == null) "请输入有效数值" else {
                        val v = TextTools.Units.convert(num, cat, cat.units[from].first, cat.units[to].first)
                        if (v == null) "换算失败" else "%.8g".format(v)
                    }
                }) { Text("换算") }
            }
            if (result.isNotBlank()) {
                Text("结果：$result ${cat.units[to].first}", style = MiuixTheme.textStyles.subtitle)
                TextButton(text = "复制结果", onClick = { showMessage("结果已准备：$result") })
            }
        }
    }
}

@Composable
private fun LifeSection(showMessage: (String) -> Unit) {
    var birth by remember { mutableLongStateOf(System.currentTimeMillis() - 10_000L * 86_400_000) }
    var result by remember { mutableStateOf(TextTools.livedDays(birth)) }
    SmallTitle("我活了多久")
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("出生时间：${TextTools.timestampToDate(birth / 1000)}", style = MiuixTheme.textStyles.body2)
            Slider(value = ((birth - 946_684_800_000L) / (1_400_000_000_000L)).toFloat().coerceIn(0f, 1f),
                onValueChange = { birth = 946_684_800_000L + (it * 1_400_000_000_000L).toLong() })
            Button(onClick = { result = TextTools.livedDays(birth); showMessage("已更新生命计时") }) { Text("重新计算") }
            Text(result, style = MiuixTheme.textStyles.body1)
        }
    }
}

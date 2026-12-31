package com.defaultuesr.defaulttool.ui.screens


import com.defaultuesr.defaulttool.i18n.Loc
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.defaultuesr.defaulttool.data.InfoRow
import com.defaultuesr.defaulttool.data.NetworkTools
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.NumberPicker
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun NetworkToolsPanel(showMessage: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var host by remember { mutableStateOf("223.5.5.5") }
    var port by remember { mutableIntStateOf(443) }
    var busy by remember { mutableStateOf(false) }
    var output by remember { mutableStateOf("") }
    val summary = remember { NetworkTools.networkSummary(context) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SmallTitle(Loc.t("当前网络状态"))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                summary.forEach { InfoLine(it.label, it.value); HorizontalDivider() }
            }
        }

        SmallTitle(Loc.t("Ping / DNS / 端口探测"))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextField(value = host, onValueChange = { host = it }, label = Loc.t("主机域名或 IP"), modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Loc.f("端口：%d", port), style = MiuixTheme.textStyles.body2, modifier = Modifier.weight(1f))
                    NumberPicker(value = port, onValueChange = { port = it }, range = 1..65535, modifier = Modifier.height(110.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = {
                        busy = true
                        scope.launch(Dispatchers.IO) {
                            val r = NetworkTools.ping(host)
                            withContext(Dispatchers.Main) {
                                output = Loc.f("%s · %s\n%s", r.host, if (r.ok) Loc.f("连通 %s ms", (r.ms ?: "-").toString()) else Loc.t("不可达"), r.output)
                                busy = false
                            }
                        }
                    }) { Text("Ping") }
                    TextButton(text = "DNS", onClick = {
                        busy = true
                        scope.launch(Dispatchers.IO) {
                            val ips = NetworkTools.dnsLookup(host)
                            withContext(Dispatchers.Main) {
                                output = Loc.f("%s 解析结果：\n", host) + ips.joinToString("\n").ifBlank { Loc.t("解析失败或无记录") }
                                busy = false
                            }
                        }
                    })
                    TextButton(text = Loc.t("端口"), onClick = {
                        busy = true
                        scope.launch(Dispatchers.IO) {
                            val res = NetworkTools.checkPort(host, port)
                            withContext(Dispatchers.Main) { output = res; busy = false }
                        }
                    })
                    if (busy) InfiniteProgressIndicator(modifier = Modifier.size(20.dp))
                }
                TextButton(text = Loc.t("查询公网 IP"), onClick = {
                    busy = true
                    scope.launch(Dispatchers.IO) {
                        val ip = NetworkTools.publicIp()
                        withContext(Dispatchers.Main) { output = Loc.f("公网 IP：%s", ip); busy = false }
                    }
                })
                if (output.isNotBlank()) {
                    HorizontalDivider()
                    Text(output, style = MiuixTheme.textStyles.footnote2)
                }
            }
        }

        SmallTitle(Loc.t("常用端口"))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                NetworkTools.commonPorts.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach {
                            Text(it, style = MiuixTheme.textStyles.body2, modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
        Spacer(Modifier.height(48.dp))
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MiuixTheme.textStyles.body2, modifier = Modifier.weight(1f))
        Text(value, style = MiuixTheme.textStyles.footnote2)
    }
}

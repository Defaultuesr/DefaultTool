package com.defaultuesr.defaulttool.ui.screens


import com.defaultuesr.defaulttool.i18n.Loc
import android.app.ActivityManager
import android.content.Context
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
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
import com.defaultuesr.defaulttool.data.TextTools
import com.defaultuesr.defaulttool.data.ToolStore
import com.defaultuesr.defaulttool.ui.AppIcons
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.BadgedBox
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.SearchBar
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassSearchOverlay
import top.yukonga.miuix.kmp.theme.MiuixTheme

data class ToolCardItem(
    val id: String,
    val title: String,
    val summary: String,
    val category: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val targetTab: Int = 1,
    val targetSub: Int = 0
)

val TOOL_CARDS = listOf(
    ToolCardItem("calc", Loc.t("科学计算器"), Loc.t("表达式 · 三角函数 · 幂运算"), Loc.t("效率"), AppIcons.Calculator, 1, 0),
    ToolCardItem("encode", Loc.t("编码与加密"), "Base64 · URL · MD5 · SHA · AES", Loc.t("效率"), AppIcons.Lock, 1, 0),
    ToolCardItem("json", Loc.t("JSON 格式化"), Loc.t("校验 · 美化 · 压缩"), Loc.t("效率"), AppIcons.Text, 1, 0),
    ToolCardItem("password", Loc.t("随机密码 / UUID"), Loc.t("自定义字符集与长度"), Loc.t("效率"), AppIcons.Check, 1, 0),
    ToolCardItem("unit", Loc.t("单位换算"), Loc.t("长度 · 质量 · 数据 · 面积 · 时间"), Loc.t("效率"), AppIcons.Grid, 1, 0),
    ToolCardItem("lived", Loc.t("我活了多久"), Loc.t("精确到秒的生命计时"), Loc.t("效率"), AppIcons.Timer, 1, 0),
    ToolCardItem("qr", Loc.t("二维码生成"), Loc.t("文本 / 链接一键转二维码"), Loc.t("图像"), AppIcons.Qr, 1, 1),
    ToolCardItem("compress", Loc.t("图片压缩 / 九宫格"), Loc.t("质量调节 · 切图 · 主色提取"), Loc.t("图像"), AppIcons.Image, 1, 1),
    ToolCardItem("color", Loc.t("取色与调色"), Loc.t("HEX · RGB · HSL · 色卡"), Loc.t("图像"), AppIcons.Palette, 1, 1),
    ToolCardItem("notes", Loc.t("便签与剪贴板"), Loc.t("本地保存 · 历史记录"), Loc.t("效率"), AppIcons.Notes, 1, 3),
    ToolCardItem("ping", Loc.t("网络诊断"), Loc.t("Ping · DNS · 端口 · 公网 IP"), Loc.t("网络"), AppIcons.Network, 1, 2),
    ToolCardItem("device", Loc.t("设备信息"), Loc.t("硬件 · 屏幕 · 电池 · 传感器"), Loc.t("设备"), AppIcons.Device, 2, 0),
    ToolCardItem("apps", Loc.t("应用管理"), Loc.t("已装应用 · 版本 · 快速启动"), Loc.t("设备"), AppIcons.App, 2, 1),
    ToolCardItem("shortcuts", Loc.t("系统快捷入口"), Loc.t("开发者选项 / WLAN / 显示"), Loc.t("设备"), AppIcons.Settings, 2, 2),
    ToolCardItem("files", Loc.t("文件与校验"), Loc.t("存储浏览 · MD5 · 大文件扫描"), Loc.t("设备"), AppIcons.Files, 3, 0)
)

@Composable
fun HomeScreen(
    store: ToolStore,
    showMessage: (String) -> Unit,
    onOpenTools: (Int) -> Unit,
    onOpenGallery: () -> Unit
) {
    val context = LocalContext.current
    val categories = listOf(Loc.t("全部"), Loc.t("效率"), Loc.t("图像"), Loc.t("网络"), Loc.t("设备"))
    var categoryIndex by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var refreshing by remember { mutableStateOf(false) }
    var showOverlaySearch by remember { mutableStateOf(false) }
    val pullState = rememberPullToRefreshState()
    val tooltip = rememberTooltipState()
    val battery = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    val level = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    val mem = ActivityManager.MemoryInfo().also {
        (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(it)
    }
    val stat = StatFs(Environment.getDataDirectory().path)
    val usedPercent = ((stat.totalBytes - stat.availableBytes).toFloat() / stat.totalBytes * 100).toInt()
    val memPercent = ((mem.totalMem - mem.availMem).toFloat() / mem.totalMem * 100).toInt()

    val filtered = TOOL_CARDS.filter { item ->
        (categoryIndex == 0 || item.category == categories[categoryIndex]) &&
            (!store.showFavoritesOnly || item.id in store.favorites) &&
            (query.isBlank() || item.title.contains(query, true) || item.summary.contains(query, true))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SearchBar(
            inputField = {
                TextField(value = query, onValueChange = { query = it }, label = Loc.t("搜索功能"), modifier = Modifier.fillMaxWidth())
            },
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.fillMaxWidth(),
            content = {
                filtered.take(6).forEach { item ->
                    BasicComponent(title = item.title, summary = item.summary, onClick = {
                        query = item.title; expanded = false
                        onOpenTools(item.targetSub)
                    })
                }
            }
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            TooltipBox(text = Loc.t("下拉可刷新状态"), state = tooltip) {
                TextButton(text = Loc.t("组件展厅"), onClick = onOpenGallery)
            }
            Spacer(Modifier.width(8.dp))
            BadgedBox(badge = { Badge { Text("${TOOL_CARDS.size}") } }) {
                Icon(AppIcons.Grid, contentDescription = Loc.t("功能总数"))
            }
            Spacer(Modifier.weight(1f))
            Text(Loc.t("仅收藏"), style = MiuixTheme.textStyles.body2)
            Spacer(Modifier.width(6.dp))
            Switch(checked = store.showFavoritesOnly, onCheckedChange = { store.updateFavoritesOnly(it) })
        }

        PullToRefresh(
            isRefreshing = refreshing,
            onRefresh = { refreshing = true; refreshing = false; showMessage(Loc.t("状态已刷新")) },
            pullToRefreshState = pullState,
            modifier = Modifier.fillMaxWidth().height(150.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcons.Battery, contentDescription = Loc.t("电池"), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(Loc.f("电量 %d%%", level), style = MiuixTheme.textStyles.subtitle, modifier = Modifier.weight(1f))
                        Icon(AppIcons.Storage, contentDescription = Loc.t("存储"), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(Loc.f("存储已用 %d%%", usedPercent), style = MiuixTheme.textStyles.body2)
                    }
                    LinearProgressIndicator(progress = level / 100f, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(Loc.f("内存占用 %d%% · %s 可用", memPercent, TextTools.formatBytes(mem.availMem)), style = MiuixTheme.textStyles.body2)
                    }
                    LinearProgressIndicator(progress = memPercent / 100f, modifier = Modifier.fillMaxWidth())
                    Text(Loc.f("可用存储 %s / %s", TextTools.formatBytes(stat.availableBytes), TextTools.formatBytes(stat.totalBytes)),
                        style = MiuixTheme.textStyles.footnote2)
                }
            }
        }

        SmallTitle(text = Loc.t("功能分类"))
        TabRow(
            tabs = categories,
            selectedTabIndex = categoryIndex,
            onTabSelected = { categoryIndex = it },
            modifier = Modifier.fillMaxWidth()
        )

        SmallTitle(text = Loc.f("全部工具（%d）", filtered.size))
        if (filtered.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(Loc.t("没有匹配的工具"), style = MiuixTheme.textStyles.body1)
                    Spacer(Modifier.height(8.dp))
                    TextButton(text = Loc.t("显示全部"), onClick = { query = ""; store.updateFavoritesOnly(false) })
                }
            }
        } else {
            filtered.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { item ->
                        Card(
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenTools(item.targetSub) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(item.icon, contentDescription = item.title, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.weight(1f))
                                    IconButton(onClick = { store.toggleFavorite(item.id); showMessage(Loc.t("已更新收藏")) }) {
                                        Icon(
                                            if (item.id in store.favorites) AppIcons.Star else AppIcons.StarBorder,
                                            contentDescription = Loc.t("收藏")
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(item.title, style = MiuixTheme.textStyles.subtitle)
                                Text(item.summary, style = MiuixTheme.textStyles.footnote2, maxLines = 2)
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        SmallTitle(text = Loc.t("快捷操作"))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column {
                BasicComponent(
                    title = Loc.t("MIUIX 组件展厅"),
                    summary = Loc.t("体验全部基础 / 扩展 / Overlay / Window / Glass 组件"),
                    onClick = onOpenGallery
                )
                HorizontalDivider()
                BasicComponent(
                    title = Loc.t("玻璃搜索浮层"),
                    summary = Loc.t("GlassSearchOverlay 渐进模糊全屏搜索"),
                    onClick = { showOverlaySearch = true }
                )
                HorizontalDivider()
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { onOpenTools(0) }) { Text(Loc.t("文本工具")) }
                    Spacer(Modifier.width(8.dp))
                    TextButton(text = Loc.t("网络诊断"), onClick = { onOpenTools(2) })
                }
            }
        }
        Spacer(Modifier.height(60.dp))
    }

    GlassSearchOverlay(
        expanded = showOverlaySearch,
        onDismissRequest = { showOverlaySearch = false },
        label = Loc.t("搜索 DefaultTool 功能")
    ) { keyword ->
        Column {
            TOOL_CARDS.filter { keyword.isBlank() || it.title.contains(keyword, true) || it.summary.contains(keyword, true) }
                .forEach { item ->
                    BasicComponent(title = item.title, summary = item.summary, onClick = {
                        showOverlaySearch = false
                        onOpenTools(item.targetSub)
                    })
                    HorizontalDivider()
                }
        }
    }
}

/** 供设置页复用的一行说明 */
@Composable
fun SettingHint(text: String) {
    Surface(modifier = Modifier.fillMaxWidth()) {
        Text(text, style = MiuixTheme.textStyles.footnote2, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
    }
}

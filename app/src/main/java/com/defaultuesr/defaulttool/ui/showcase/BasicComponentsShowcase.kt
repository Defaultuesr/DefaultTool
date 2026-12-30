package com.defaultuesr.defaulttool.ui.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.defaultuesr.defaulttool.ui.AppIcons
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.BadgedBox
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BreadcrumbBar
import top.yukonga.miuix.kmp.basic.BreadcrumbItem
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.ColorPalette
import top.yukonga.miuix.kmp.basic.ColorPicker
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem
import top.yukonga.miuix.kmp.basic.FloatingToolbar
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.HorizontalScrollBar
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.NavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailItem
import top.yukonga.miuix.kmp.basic.NumberPicker
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.RadioButton
import top.yukonga.miuix.kmp.basic.RichTooltipBox
import top.yukonga.miuix.kmp.basic.SearchBar
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.basic.VerticalDivider
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.VerticalSlider
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Ai
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.symbol.Symbol
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun BasicComponentsShowcase(showMessage: (String) -> Unit) {
    var sw by remember { mutableStateOf(true) }
    var check by remember { mutableStateOf(true) }
    var radio by remember { mutableIntStateOf(0) }
    var slider by remember { mutableFloatStateOf(0.6f) }
    var vSlider by remember { mutableFloatStateOf(0.4f) }
    var picker by remember { mutableIntStateOf(5) }
    var text by remember { mutableStateOf("Miuix Compose") }
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var color by remember { mutableStateOf(Color(0xFF6B5CE7)) }
    var tab by remember { mutableIntStateOf(0) }
    var contourTab by remember { mutableIntStateOf(0) }
    var crumb by remember { mutableIntStateOf(2) }
    var railIndex by remember { mutableIntStateOf(0) }
    var navIndex by remember { mutableIntStateOf(0) }
    var refreshing by remember { mutableStateOf(false) }
    val richState = rememberTooltipState(isPersistent = true)
    val scope = rememberCoroutineScope()
    val pullState = rememberPullToRefreshState()

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SmallTitle("① 容器 · Scaffold / Surface / Card / BasicComponent / Divider")
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.secondaryContainer)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Surface(modifier = Modifier.fillMaxWidth(), color = MiuixTheme.colorScheme.background) {
                    Text("Surface 基础容器", style = MiuixTheme.textStyles.body1, modifier = Modifier.padding(10.dp))
                }
                Spacer(Modifier.height(6.dp))
                BasicComponent(title = "BasicComponent", summary = "通用基础行，支持标题、摘要与点击",
                    onClick = { showMessage("点击 BasicComponent") })
                HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("VerticalDivider", style = MiuixTheme.textStyles.body2)
                    VerticalDivider(modifier = Modifier.height(24.dp).padding(horizontal = 8.dp))
                    Text("分隔线示例", style = MiuixTheme.textStyles.body2)
                }
            }
        }

        SmallTitle("② 导航 · TopAppBar / NavigationBar / NavigationRail / TabRow / BreadcrumbBar")
        Row(modifier = Modifier.fillMaxWidth().height(160.dp)) {
            NavigationRail(modifier = Modifier.width(84.dp)) {
                listOf("首页", "工具", "设置").forEachIndexed { idx, label ->
                    NavigationRailItem(
                        selected = railIndex == idx,
                        onClick = { railIndex = idx; showMessage("NavigationRail: $label") },
                        icon = listOf(AppIcons.Home, AppIcons.Tools, AppIcons.Settings)[idx],
                        label = label
                    )
                }
            }
            Card(modifier = Modifier.weight(1f).fillMaxWidth().padding(start = 8.dp)) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("Scaffold + SmallTopAppBar 与 TopAppBar 为全局容器", style = MiuixTheme.textStyles.footnote2)
                    FloatingNavigationBar {
                        listOf("首页", "文件").forEachIndexed { idx, label ->
                            FloatingNavigationBarItem(
                                selected = navIndex == idx,
                                icon = if (idx == 0) AppIcons.Home else AppIcons.Files,
                                label = label,
                                onClick = { navIndex = idx }
                            )
                        }
                    }
                }
            }
        }
        TabRow(tabs = listOf("基础", "交互", "反馈"), selectedTabIndex = tab, onTabSelected = { tab = it }, modifier = Modifier.fillMaxWidth())
        TabRowWithContour(tabs = listOf("全部", "免费", "自定义"), selectedTabIndex = contourTab, onTabSelected = { contourTab = it }, modifier = Modifier.fillMaxWidth())
        BreadcrumbBar(
            items = listOf(BreadcrumbItem("", "内部存储"), BreadcrumbItem("Download", "Download"), BreadcrumbItem("Docs", "Docs"), BreadcrumbItem("readme.txt", "readme.txt")),
            highlightIndex = crumb,
            onItemClick = { crumb = it },
            modifier = Modifier.fillMaxWidth()
        )

        SmallTitle("③ 按钮与输入 · Button / TextButton / IconButton / TextField / Tooltip / Badge")
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showMessage("Button 点击") }, colors = ButtonDefaults.buttonColorsPrimary()) {
                Text("主按钮")
            }
            TextButton(text = "TextButton", onClick = { showMessage("TextButton 点击") })
            TooltipBox(text = "TooltipBox 提示") {
                IconButton(onClick = { showMessage("IconButton 点击") }) { Icon(AppIcons.Info, contentDescription = "提示") }
            }
            BadgedBox(badge = { Badge { Text("9") } }) {
                Icon(AppIcons.Gallery, contentDescription = "Badge")
            }
        }
        RichTooltipBox(
            title = "RichTooltipBox",
            text = "支持标题、说明与操作按钮的富提示。",
            actionText = "知道了",
            onActionClick = { showMessage("RichTooltip 操作") },
            state = richState
        ) {
            TextButton(text = "打开富提示", onClick = { scope.launch { richState.show() } })
        }
        TextField(value = text, onValueChange = { text = it }, label = "TextField", modifier = Modifier.fillMaxWidth())
        SearchBar(
            inputField = { TextField(value = query, onValueChange = { query = it }, label = "SearchBar", modifier = Modifier.fillMaxWidth()) },
            expanded = expanded, onExpandedChange = { expanded = it }, modifier = Modifier.fillMaxWidth(),
            content = { Text("搜索结果：$query", style = MiuixTheme.textStyles.body2, modifier = Modifier.padding(12.dp)) }
        )

        SmallTitle("④ 选择控件 · Switch / Checkbox / RadioButton / Slider / VerticalSlider / NumberPicker")
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Switch(checked = sw, onCheckedChange = { sw = it }); Text("Switch", style = MiuixTheme.textStyles.body2)
            Checkbox(checked = check, onCheckedChange = { check = it }); Text("Checkbox", style = MiuixTheme.textStyles.body2)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            listOf("选项 A", "选项 B", "选项 C").forEachIndexed { idx, label ->
                RadioButton(selected = radio == idx, onClick = { radio = idx })
                Spacer(Modifier.width(4.dp))
                Text(label, style = MiuixTheme.textStyles.body2)
                Spacer(Modifier.width(12.dp))
            }
        }
        Slider(value = slider, onValueChange = { slider = it }, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically) {
            VerticalSlider(value = vSlider, onValueChange = { vSlider = it }, modifier = Modifier.height(100.dp))
            Spacer(Modifier.width(16.dp))
            NumberPicker(value = picker, onValueChange = { picker = it }, range = 0..20, modifier = Modifier.height(110.dp))
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                val hs = rememberScrollState()
                Text("HorizontalScrollBar", style = MiuixTheme.textStyles.body2)
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(hs)) {
                    Text("MIUIX 组件库 ".repeat(5), style = MiuixTheme.textStyles.footnote2)
                }
                HorizontalScrollBar(adapter = rememberScrollBarAdapter(hs), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                val vs = rememberScrollState()
                Row {
                    Box(modifier = Modifier.size(90.dp, 56.dp).verticalScroll(vs)) {
                        Column { repeat(10) { Text("Line $it", style = MiuixTheme.textStyles.footnote2) } }
                    }
                    VerticalScrollBar(adapter = rememberScrollBarAdapter(vs), modifier = Modifier.height(56.dp))
                }
            }
        }

        SmallTitle("⑤ 进度与悬浮 · ProgressIndicator / FAB / FloatingToolbar / PullToRefresh")
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LinearProgressIndicator(progress = slider, modifier = Modifier.weight(1f))
            CircularProgressIndicator(progress = { slider }, modifier = Modifier.size(28.dp))
            InfiniteProgressIndicator(modifier = Modifier.size(28.dp))
            FloatingActionButton(onClick = { showMessage("FloatingActionButton") }) { Icon(AppIcons.Add, contentDescription = "添加") }
        }
        FloatingToolbar {
            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                IconButton(onClick = { showMessage("FloatingToolbar 1") }) { Icon(AppIcons.Home, contentDescription = "首页") }
                IconButton(onClick = { showMessage("FloatingToolbar 2") }) { Icon(AppIcons.Share, contentDescription = "分享") }
            }
        }
        PullToRefresh(
            isRefreshing = refreshing,
            onRefresh = { refreshing = true; refreshing = false; showMessage("PullToRefresh 已刷新") },
            pullToRefreshState = pullState,
            modifier = Modifier.fillMaxWidth().height(80.dp)
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("下拉体验 PullToRefresh", style = MiuixTheme.textStyles.body2)
            }
        }

        SmallTitle("⑥ 颜色与扩展模块 · ColorPicker / ColorPalette / Symbol / Squircle / GlassShape")
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.secondaryContainer)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("当前颜色：${com.defaultuesr.defaulttool.data.ImageTools.argbToHex(com.defaultuesr.defaulttool.data.ImageTools.composeColorToArgb(color))}",
                    style = MiuixTheme.textStyles.body2)
                ColorPicker(color = color, onColorChanged = { color = it }, modifier = Modifier.fillMaxWidth().height(130.dp))
                ColorPalette(color = color, onColorChanged = { color = it }, modifier = Modifier.fillMaxWidth().height(80.dp))
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Symbol(MiuixIcons.Symbol.Ai, contentDescription = "MIUIX Symbol", modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("miuix-icons-symbol 可变字重图标", style = MiuixTheme.textStyles.body2)
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(40.dp)
                        .squircleBackground(color, 12.dp)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text("miuix-squircle 连续圆角背景", style = MiuixTheme.textStyles.footnote2, color = Color.White)
                }
            }
        }
        Spacer(Modifier.height(48.dp))
    }
}

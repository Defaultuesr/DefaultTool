package com.defaultuesr.defaulttool.ui.screens


import com.defaultuesr.defaulttool.i18n.Loc
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.defaultuesr.defaulttool.data.AppEntry
import com.defaultuesr.defaulttool.data.DeviceTools
import com.defaultuesr.defaulttool.data.TextTools
import com.defaultuesr.defaulttool.ui.AppIcons
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.SearchBar
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val DEVICE_TABS = listOf(Loc.t("设备信息"), Loc.t("应用管理"), Loc.t("系统入口"))

@Composable
fun DeviceScreen(showMessage: (String) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(modifier = Modifier.fillMaxWidth()) {
        TabRow(tabs = DEVICE_TABS, selectedTabIndex = tab, onTabSelected = { tab = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp))
        HorizontalDivider()
        when (tab) {
            0 -> DeviceInfoTab(showMessage)
            1 -> AppManagerTab(showMessage)
            2 -> ShortcutsTab(showMessage)
        }
    }
}

@Composable
private fun DeviceInfoTab(showMessage: (String) -> Unit) {
    val context = LocalContext.current
    var rows by remember { mutableStateOf(DeviceTools.deviceInfo(context)) }
    var refreshing by remember { mutableStateOf(false) }
    val pullState = rememberPullToRefreshState()
    PullToRefresh(
        isRefreshing = refreshing,
        onRefresh = { refreshing = true; rows = DeviceTools.deviceInfo(context); refreshing = false; showMessage(Loc.t("设备信息已刷新")) },
        pullToRefreshState = pullState,
        modifier = Modifier.fillMaxWidth().height(140.dp)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcons.Device, contentDescription = Loc.t("设备信息"))
                    Spacer(Modifier.width(8.dp))
                    Text(Loc.t("硬件与系统概览"), style = MiuixTheme.textStyles.subtitle)
                }
                Spacer(Modifier.height(8.dp))
                rows.forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                        Text(row.label, style = MiuixTheme.textStyles.body2, modifier = Modifier.weight(1f))
                        Text(row.value, style = MiuixTheme.textStyles.footnote2, modifier = Modifier.weight(1.4f))
                    }
                    HorizontalDivider()
                }
            }
        }
    }
    Spacer(Modifier.height(60.dp))
}

@Composable
private fun AppManagerTab(showMessage: (String) -> Unit) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var includeSystem by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(includeSystem) {
        loading = true
        val result = withContext(Dispatchers.IO) { DeviceTools.installedApps(context, includeSystem) }
        apps = result
        loading = false
    }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SearchBar(
            inputField = { TextField(value = query, onValueChange = { query = it }, label = Loc.t("搜索应用名称或包名"), modifier = Modifier.fillMaxWidth()) },
            expanded = expanded, onExpandedChange = { expanded = it }, modifier = Modifier.fillMaxWidth(),
            content = { Text(Loc.f("共 %d 个应用", apps.size), style = MiuixTheme.textStyles.body2, modifier = Modifier.padding(12.dp)) }
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(Loc.t("显示系统应用"), style = MiuixTheme.textStyles.body2, modifier = Modifier.weight(1f))
            Switch(checked = includeSystem, onCheckedChange = { includeSystem = it })
        }
        if (loading) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(Loc.t("正在读取应用列表…"), style = MiuixTheme.textStyles.body2)
                }
            }
        } else {
            val filtered = apps.filter {
                query.isBlank() || it.label.contains(query, true) || it.packageName.contains(query, true)
            }
            SmallTitle(Loc.f("应用列表（%d）", filtered.size))
            LazyColumn(modifier = Modifier.fillMaxWidth().height(700.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(filtered, key = { it.packageName }) { app ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            app.icon?.let { drawable ->
                                val bmp = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
                                drawable.setBounds(0, 0, 96, 96)
                                drawable.draw(Canvas(bmp))
                                Image(bitmap = bmp.asImageBitmap(), contentDescription = app.label, modifier = Modifier.size(36.dp))
                            } ?: Icon(AppIcons.App, contentDescription = app.label, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.label, style = MiuixTheme.textStyles.body1, maxLines = 1)
                                Text("${app.packageName} · v${app.versionName} · ${"%.1f".format(DeviceTools.appSizeMB(app.apkPath))} MB",
                                    style = MiuixTheme.textStyles.footnote2, maxLines = 1)
                            }
                            TextButton(text = Loc.t("详情"), onClick = {
                                runCatching {
                                    context.startActivity(android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        android.net.Uri.parse("package:${app.packageName}")).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                                }.onFailure { showMessage(Loc.t("无法打开应用详情")) }
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortcutsTab(showMessage: (String) -> Unit) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SmallTitle(Loc.t("系统设置快捷入口"))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column {
                DeviceTools.systemShortcuts.forEach { shortcut ->
                    BasicComponent(title = shortcut.title, summary = shortcut.summary, onClick = {
                        runCatching { context.startActivity(DeviceTools.shortcutIntent(shortcut.action)) }
                            .onSuccess { showMessage(Loc.f("已打开 %s", shortcut.title)) }
                            .onFailure { showMessage(Loc.t("当前设备不支持该入口")) }
                    })
                    HorizontalDivider()
                }
            }
        }
        Spacer(Modifier.height(40.dp))
    }
}

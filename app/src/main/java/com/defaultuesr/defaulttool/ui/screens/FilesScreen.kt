package com.defaultuesr.defaulttool.ui.screens


import com.defaultuesr.defaulttool.i18n.Loc
import android.os.Environment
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.defaultuesr.defaulttool.data.FileTools
import com.defaultuesr.defaulttool.data.TextTools
import com.defaultuesr.defaulttool.ui.AppIcons
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BreadcrumbBar
import top.yukonga.miuix.kmp.basic.BreadcrumbItem
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.io.File

@Composable
fun FilesScreen(showMessage: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val root = Environment.getExternalStorageDirectory()
    var current by remember { mutableStateOf(root) }
    var entries by remember { mutableStateOf(FileTools.listDir(current.absolutePath)) }
    var refreshing by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableStateOf(-1f) }
    var largeFiles by remember { mutableStateOf<List<File>>(emptyList()) }
    var detailFile by remember { mutableStateOf<File?>(null) }
    var detailInfo by remember { mutableStateOf<List<com.defaultuesr.defaulttool.data.InfoRow>>(emptyList()) }
    val pullState = rememberPullToRefreshState()

    fun refresh(dir: File) {
        current = dir
        entries = FileTools.listDir(dir.absolutePath)
    }

    val crumbs = buildList {
        add(BreadcrumbItem("", Loc.t("内部存储")))
        val rel = current.absolutePath.removePrefix(root.absolutePath).trimStart('/')
        if (rel.isNotEmpty()) {
            var path = ""
            rel.split("/").forEach { part ->
                path = if (path.isEmpty()) part else "$path/$part"
                add(BreadcrumbItem(path, part))
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SmallTitle(Loc.t("存储浏览"))
        BreadcrumbBar(
            items = crumbs,
            highlightIndex = crumbs.lastIndex,
            onItemClick = { idx ->
                val target = crumbs.getOrNull(idx)?.path.orEmpty()
                refresh(if (target.isBlank()) root else File(root, target.removePrefix("/")))
            },
            modifier = Modifier.fillMaxWidth()
        )

        PullToRefresh(
            isRefreshing = refreshing,
            onRefresh = { refreshing = true; refresh(current); refreshing = false; showMessage(Loc.t("目录已刷新")) },
            pullToRefreshState = pullState,
            modifier = Modifier.fillMaxWidth().height(100.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(Loc.f("当前目录：%s", current.absolutePath), style = MiuixTheme.textStyles.footnote2)
                    Text(Loc.f("共 %d 项", entries.size), style = MiuixTheme.textStyles.body2)
                }
            }
        }

        if (entries.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(Loc.t("此目录为空或无权访问"), style = MiuixTheme.textStyles.body2, modifier = Modifier.padding(16.dp))
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxWidth().height(430.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(entries, key = { it.absolutePath }) { file ->
                    Surface(modifier = Modifier.fillMaxWidth(), onClick = {
                        if (file.isDirectory) refresh(file) else {
                            detailFile = file
                            detailInfo = FileTools.fileInfo(file)
                        }
                    }) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (file.isDirectory) AppIcons.Files else AppIcons.Text, contentDescription = file.name,
                                modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.name, style = MiuixTheme.textStyles.body1, maxLines = 1)
                                Text(if (file.isDirectory) Loc.t("文件夹") else TextTools.formatBytes(file.length()),
                                    style = MiuixTheme.textStyles.footnote2)
                            }
                        }
                    }
                    HorizontalDivider()
                }
            }
        }

        SmallTitle(Loc.t("大文件扫描（只读）"))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(Loc.t("扫描内部存储中体积最大的文件，仅本地统计，不会删除任何内容。"), style = MiuixTheme.textStyles.body2)
                Button(onClick = {
                    scanProgress = 0f
                    scope.launch(Dispatchers.IO) {
                        val result = FileTools.topLargeFiles(root, 15)
                        withContext(Dispatchers.Main) {
                            largeFiles = result
                            scanProgress = 1f
                            showMessage(Loc.f("扫描完成，找到 %d 个大文件", result.size))
                        }
                    }
                }) { Text(Loc.t("开始扫描")) }
                if (scanProgress >= 0f) LinearProgressIndicator(progress = scanProgress, modifier = Modifier.fillMaxWidth())
                largeFiles.forEach { file ->
                    BasicComponent(
                        title = file.name,
                        summary = "${TextTools.formatBytes(file.length())} · ${file.parent}",
                        onClick = { detailFile = file; detailInfo = FileTools.fileInfo(file) }
                    )
                }
            }
        }
        Spacer(Modifier.height(60.dp))
    }

    OverlayDialog(
        show = detailFile != null,
        title = detailFile?.name ?: Loc.t("文件信息"),
        summary = Loc.t("文件属性与哈希校验"),
        onDismissRequest = { detailFile = null }
    ) {
        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            detailInfo.forEach { row ->
                Text("${row.label}：", style = MiuixTheme.textStyles.body2)
                Text(row.value, style = MiuixTheme.textStyles.footnote2)
                Spacer(Modifier.height(6.dp))
            }
            Spacer(Modifier.height(8.dp))
            TextButton(text = Loc.t("关闭"), onClick = { detailFile = null }, modifier = Modifier.fillMaxWidth())
        }
    }
}

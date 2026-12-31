package com.defaultuesr.defaulttool.ui.screens


import com.defaultuesr.defaulttool.i18n.Loc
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.defaultuesr.defaulttool.data.ToolStore
import com.defaultuesr.defaulttool.ui.AppIcons
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun NotesPanel(store: ToolStore, showMessage: (String) -> Unit) {
    val clipboard = LocalClipboardManager.current
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    val clipText = runCatching { clipboard.getText()?.text?.toString() }.getOrNull().orEmpty()

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SmallTitle(Loc.t("新建本地便签"))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextField(value = title, onValueChange = { title = it }, label = Loc.t("标题"), modifier = Modifier.fillMaxWidth())
                TextField(value = content, onValueChange = { content = it }, label = Loc.t("内容"), modifier = Modifier.fillMaxWidth().height(120.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        if (content.isBlank()) showMessage(Loc.t("请输入便签内容"))
                        else {
                            store.addNote(title, content)
                            title = ""; content = ""
                            showMessage(Loc.t("便签已保存到本地"))
                        }
                    }) { Text(Loc.t("保存便签")) }
                    TextButton(text = Loc.t("粘贴剪贴板"), onClick = {
                        if (clipText.isNotBlank()) { content = content + if (content.isBlank()) "" else "\n" + clipText; showMessage(Loc.t("已粘贴")) }
                        else showMessage(Loc.t("剪贴板为空"))
                    })
                }
            }
        }

        SmallTitle(Loc.f("剪贴板历史（%d）", store.clipboardHistory.size))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column {
                if (store.clipboardHistory.isEmpty()) {
                    Text(Loc.t("暂无历史，复制文本后会自动记录"), style = MiuixTheme.textStyles.body2, modifier = Modifier.padding(14.dp))
                } else {
                    store.clipboardHistory.take(10).forEach { item ->
                        Surface(modifier = Modifier.fillMaxWidth(), onClick = {
                            clipboard.setText(AnnotatedString(item))
                            showMessage(Loc.t("已复制到剪贴板"))
                        }) {
                            Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(item.take(80), style = MiuixTheme.textStyles.body2, modifier = Modifier.weight(1f), maxLines = 2)
                                IconButton(onClick = { store.clipboardHistory.remove(item); store.clearClipboard(); showMessage(Loc.t("已清空历史")) }) {
                                    Icon(AppIcons.Delete, contentDescription = Loc.t("清空"))
                                }
                            }
                        }
                        HorizontalDivider()
                    }
                    TextButton(text = Loc.t("清空剪贴板历史"), onClick = { store.clearClipboard(); showMessage(Loc.t("历史已清空")) }, modifier = Modifier.padding(12.dp))
                }
            }
        }

        SmallTitle(Loc.f("我的便签（%d）", store.notes.size))
        if (store.notes.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(Loc.t("还没有便签"), style = MiuixTheme.textStyles.body2, modifier = Modifier.padding(16.dp))
            }
        } else {
            store.notes.forEach { note ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(note.title, style = MiuixTheme.textStyles.subtitle, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(note.content))
                                showMessage(Loc.t("已复制便签内容"))
                            }) { Icon(AppIcons.Copy, contentDescription = Loc.t("复制")) }
                            Spacer(Modifier.width(4.dp))
                            IconButton(onClick = { store.deleteNote(note.id); showMessage(Loc.t("便签已删除")) }) {
                                Icon(AppIcons.Delete, contentDescription = Loc.t("删除"))
                            }
                        }
                        Text(note.content, style = MiuixTheme.textStyles.body2)
                    }
                }
            }
            TextButton(text = Loc.t("清空全部便签"), onClick = { store.clearNotes(); showMessage(Loc.t("便签已清空")) })
        }
        Spacer(Modifier.height(48.dp))
    }
}

package com.defaultuesr.defaulttool.ui.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.overlay.OverlayCascadingListPopup
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.overlay.OverlayListPopup
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import top.yukonga.miuix.kmp.window.WindowCascadingListPopup
import top.yukonga.miuix.kmp.window.WindowDialog
import top.yukonga.miuix.kmp.window.WindowListPopup

@Composable
fun FloatingComponentsShowcase(showMessage: (String) -> Unit) {
    val items = listOf("MIUIX", "HyperOS", "DefaultTool", "Kotlin")
    var selected by remember { mutableIntStateOf(0) }
    var subIndex by remember { mutableIntStateOf(0) }
    var showOverlayList by remember { mutableStateOf(false) }
    var showOverlayCascading by remember { mutableStateOf(false) }
    var showOverlayDialog by remember { mutableStateOf(false) }
    var showOverlaySheet by remember { mutableStateOf(false) }
    var showWindowList by remember { mutableStateOf(false) }
    var showWindowCascading by remember { mutableStateOf(false) }
    var showWindowDialog by remember { mutableStateOf(false) }
    var showWindowSheet by remember { mutableStateOf(false) }

    val cascadeEntries = listOf(
        DropdownEntry(items = listOf(
            DropdownItem(text = "按名称", selected = selected == 0, onClick = { selected = 0 }),
            DropdownItem(text = "按分类", selected = selected == 1, onClick = { selected = 1 })
        )),
        DropdownEntry(items = listOf(
            DropdownItem(text = "查看模式", children = listOf("紧凑", "舒适", "卡片").mapIndexed { idx, label ->
                DropdownItem(text = label, selected = subIndex == idx, onClick = { subIndex = idx })
            })
        ))
    )

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SmallTitle("① Overlay 浮层（托管于 Scaffold · 4 个）")
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.secondaryContainer)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row {
                    Box {
                        TextButton(text = "OverlayListPopup", onClick = { showOverlayList = true })
                        OverlayListPopup(show = showOverlayList, onDismissRequest = { showOverlayList = false }) {
                            ListPopupColumn {
                                items.forEachIndexed { index, label ->
                                    DropdownImpl(
                                        text = label, optionSize = items.size, isSelected = selected == index, index = index,
                                        onSelectedIndexChange = { selected = it; showOverlayList = false }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    TextButton(text = "OverlayCascadingListPopup", onClick = { showOverlayCascading = true })
                }
                Row {
                    TextButton(text = "OverlayDialog", onClick = { showOverlayDialog = true })
                    Spacer(Modifier.width(8.dp))
                    TextButton(text = "OverlayBottomSheet", onClick = { showOverlaySheet = true })
                }
            }
        }

        SmallTitle("② Window 窗口级浮层（无需 Scaffold · 4 个）")
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.secondaryContainer)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row {
                    Box {
                        TextButton(text = "WindowListPopup", onClick = { showWindowList = true })
                        WindowListPopup(show = showWindowList, onDismissRequest = { showWindowList = false }) {
                            val dismiss = LocalDismissState.current
                            ListPopupColumn {
                                items.forEachIndexed { index, label ->
                                    DropdownImpl(
                                        text = label, optionSize = items.size, isSelected = selected == index, index = index,
                                        onSelectedIndexChange = { selected = it; dismiss?.invoke() }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    TextButton(text = "WindowCascadingListPopup", onClick = { showWindowCascading = true })
                }
                Row {
                    TextButton(text = "WindowDialog", onClick = { showWindowDialog = true })
                    Spacer(Modifier.width(8.dp))
                    TextButton(text = "WindowBottomSheet", onClick = { showWindowSheet = true })
                }
                Text("当前选择：${items.getOrNull(selected)} · 视图 ${listOf("紧凑", "舒适", "卡片").getOrNull(subIndex)}",
                    style = MiuixTheme.textStyles.body2)
            }
        }
        Spacer(Modifier.height(48.dp))
    }

    OverlayCascadingListPopup(show = showOverlayCascading, entries = cascadeEntries,
        onDismissRequest = { showOverlayCascading = false })
    WindowCascadingListPopup(show = showWindowCascading, entries = cascadeEntries,
        onDismissRequest = { showWindowCascading = false })

    OverlayDialog(show = showOverlayDialog, title = "OverlayDialog", summary = "基于 Scaffold 弹窗宿主的对话框",
        onDismissRequest = { showOverlayDialog = false }) {
        TextButton(text = "确定", onClick = { showOverlayDialog = false; showMessage("OverlayDialog 已确认") },
            modifier = Modifier.fillMaxWidth())
    }
    OverlayBottomSheet(show = showOverlaySheet, title = "OverlayBottomSheet",
        onDismissRequest = { showOverlaySheet = false }) {
        Text("支持拖拽关闭与嵌套滚动的底部抽屉。", style = MiuixTheme.textStyles.body1)
        Spacer(Modifier.height(12.dp))
        TextButton(text = "关闭", onClick = { showOverlaySheet = false }, modifier = Modifier.fillMaxWidth())
    }
    WindowDialog(show = showWindowDialog, title = "WindowDialog", summary = "独立窗口级对话框",
        onDismissRequest = { showWindowDialog = false }) {
        val dismiss = LocalDismissState.current
        TextButton(text = "关闭", onClick = { dismiss?.invoke() }, modifier = Modifier.fillMaxWidth())
    }
    WindowBottomSheet(show = showWindowSheet, title = "WindowBottomSheet",
        onDismissRequest = { showWindowSheet = false }) {
        val dismiss = LocalDismissState.current
        Text("窗口级底部抽屉，支持系统返回手势。")
        Spacer(Modifier.height(12.dp))
        TextButton(text = "关闭", onClick = { dismiss?.invoke() }, modifier = Modifier.fillMaxWidth())
    }
}

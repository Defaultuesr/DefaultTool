package com.defaultuesr.defaulttool.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.defaultuesr.defaulttool.data.ToolStore
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.TabRow

private val TOOL_TABS = listOf("文本与计算", "图像与二维码", "网络诊断", "便签剪贴板")

@Composable
fun ToolsScreen(
    store: ToolStore,
    initialSubTab: Int,
    showMessage: (String) -> Unit,
    onSubTabChange: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        TabRow(
            tabs = TOOL_TABS,
            selectedTabIndex = initialSubTab.coerceIn(0, TOOL_TABS.lastIndex),
            onTabSelected = onSubTabChange,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
        )
        HorizontalDivider()
        when (initialSubTab.coerceIn(0, TOOL_TABS.lastIndex)) {
            0 -> TextToolsPanel(store, showMessage)
            1 -> ImageToolsPanel(store, showMessage)
            2 -> NetworkToolsPanel(showMessage)
            3 -> NotesPanel(store, showMessage)
        }
    }
}

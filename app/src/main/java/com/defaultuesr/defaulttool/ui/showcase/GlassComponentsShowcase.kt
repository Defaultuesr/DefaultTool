package com.defaultuesr.defaulttool.ui.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.defaultuesr.defaulttool.ui.AppIcons
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassActionBar
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassDropdownPopup
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassFloatingToolbar
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRail
import top.yukonga.miuix.kmp.glass.GlassPopup
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassScrollableTabRow
import top.yukonga.miuix.kmp.glass.GlassSearchOverlay
import top.yukonga.miuix.kmp.glass.GlassSecondaryPopup
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.glass.GlassTransformPopup
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassNavigationRailState
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun BoxScope.GlassComponentsShowcase(backdrop: Backdrop, showMessage: (String) -> Unit) {
    var input by remember { mutableStateOf("") }
    var tab by remember { mutableIntStateOf(0) }
    var showDialog by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showPopup by remember { mutableStateOf(false) }
    var showSecondary by remember { mutableStateOf(false) }
    var showDropdown by remember { mutableStateOf(false) }
    var showTransform by remember { mutableStateOf(false) }
    var showIconMenu by remember { mutableStateOf(false) }
    var popupBounds by remember { mutableStateOf(Rect.Zero) }
    var dropdownBounds by remember { mutableStateOf(Rect.Zero) }
    val transformAnchor = rememberGlassPopupAnchor()
    val iconMenuAnchor = rememberGlassPopupAnchor()
    val railState = rememberGlassNavigationRailState(initialExpanded = false)
    val navItems = listOf(
        GlassNavigationItem(AppIcons.Home, "首页"),
        GlassNavigationItem(AppIcons.Tools, "工具"),
        GlassNavigationItem(AppIcons.Gallery, "展厅")
    )

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SmallTitle("① 玻璃容器 · GlassCard / glassPanel / GlassTextField")
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("GlassCard + glassPanel 背景采样", style = MiuixTheme.textStyles.subtitle)
                Spacer(Modifier.height(6.dp))
                Text("液态玻璃使用 layerBackdrop 采样页面内容，通过模糊、折射与边缘高光呈现 HyperOS 质感。",
                    style = MiuixTheme.textStyles.body2)
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(64.dp)
                        .glassPanel(backdrop = backdrop, shape = GlassShape(18.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text("自定义 glassPanel 玻璃面板", style = MiuixTheme.textStyles.body1)
                }
            }
        }
        GlassTextField(value = input, onValueChange = { input = it },
            label = "GlassTextField 玻璃输入框", modifier = Modifier.fillMaxWidth())

        SmallTitle("② 玻璃按钮 · GlassIconButton / GlassFloatingActionButton / GlassFloatingToolbar")
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassIconButton(onClick = { showMessage("GlassIconButton") }, backdrop = backdrop) {
                Icon(AppIcons.Info, contentDescription = "玻璃图标按钮")
            }
            GlassFloatingActionButton(onClick = { showMessage("GlassFloatingActionButton") }, backdrop = backdrop) {
                Icon(AppIcons.Add, contentDescription = "玻璃悬浮按钮", tint = MiuixTheme.colorScheme.onPrimary)
            }
            GlassFloatingToolbar(backdrop = backdrop) {
                GlassIconButton(onClick = { showMessage("玻璃工具栏 1") }, backdrop = backdrop) {
                    Icon(AppIcons.Home, contentDescription = "首页")
                }
                GlassIconButton(onClick = { showMessage("玻璃工具栏 2") }, backdrop = backdrop) {
                    Icon(AppIcons.Share, contentDescription = "分享")
                }
            }
        }

        SmallTitle("③ 玻璃标签与导航 · GlassTabRow / Scrollable / Segmented / ActionBar / NavigationRail")
        GlassTabRow(tabs = listOf("玻璃", "材质", "采样"), selectedIndex = tab, onSelect = { tab = it },
            backdrop = backdrop, modifier = Modifier.fillMaxWidth())
        GlassScrollableTabRow(tabs = listOf("全部", "首页", "工具", "文件", "扩展", "设置"),
            selectedIndex = tab, onSelect = { tab = it }, backdrop = backdrop, modifier = Modifier.fillMaxWidth())
        GlassSegmentedTabRow(tabs = listOf("默认", "清透", "高光"), selectedIndex = tab, onSelect = { tab = it },
            backdrop = backdrop, modifier = Modifier.fillMaxWidth())
        GlassActionBar(items = navItems, onAction = { showMessage("GlassActionBar: $it") }, backdrop = backdrop, visible = true)
        Row(modifier = Modifier.fillMaxWidth().height(130.dp)) {
            GlassNavigationRail(items = navItems, selectedIndex = tab % 3, onSelect = { tab = it },
                backdrop = backdrop, state = railState, showToggle = true)
            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                Text("GlassNavigationRail", style = MiuixTheme.textStyles.body1)
                Text("点击左上角开关可折叠/展开侧边玻璃面板。", style = MiuixTheme.textStyles.body2)
            }
        }

        SmallTitle("④ 玻璃浮层 · GlassDialog / GlassBottomSheet / GlassSearchOverlay")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(text = "GlassDialog", onClick = { showDialog = true })
            TextButton(text = "GlassBottomSheet", onClick = { showSheet = true })
            TextButton(text = "GlassSearchOverlay", onClick = { showSearch = true })
        }

        SmallTitle("⑤ 玻璃菜单 · GlassPopup / Secondary / Dropdown / Transform / IconDropdownMenu")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(text = "GlassPopup", onClick = { showPopup = true },
                modifier = Modifier.onGloballyPositioned { popupBounds = it.boundsInWindow() })
            TextButton(text = "GlassDropdownPopup", onClick = { showDropdown = true },
                modifier = Modifier.onGloballyPositioned { dropdownBounds = it.boundsInWindow() })
            GlassIconButton(onClick = { showTransform = true }, backdrop = backdrop,
                modifier = Modifier.glassPopupAnchor(transformAnchor, cornerRadius = 20.dp)) {
                Text("⋯", modifier = Modifier.glassPopupAnchorContent(transformAnchor))
            }
            this@GlassComponentsShowcase.GlassIconDropdownMenu(
                showIconMenu, { showIconMenu = false }, iconMenuAnchor,
                { Icon(AppIcons.More, contentDescription = "玻璃图标菜单") },
                DropdownEntry(items = listOf("分享", "收藏").map {
                    DropdownItem(text = it, onClick = { showIconMenu = false; showMessage("玻璃菜单：$it") })
                }),
                backdrop, Modifier, backdrop
            )
        }
        GlassDropdownPreference(
            onSelectedIndexChange = { showMessage("GlassDropdownPreference: $it") },
            items = listOf("液态玻璃", "清透玻璃", "磨砂玻璃"),
            selectedIndex = 0,
            title = "GlassDropdownPreference",
            backdrop = backdrop
        )
        Spacer(Modifier.height(60.dp))
    }

    GlassDialog(onDismissRequest = { showDialog = false }, show = showDialog, backdrop = backdrop,
        title = "GlassDialog", summary = "遮罩之上的玻璃对话框，支持折射与边缘高光。") {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassDialogButton(onClick = { showDialog = false }, modifier = Modifier.weight(1f)) {
                Text("取消", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(onClick = { showDialog = false; showMessage("GlassDialogButton 已确认") },
                modifier = Modifier.weight(1f), role = GlassDialogButtonRole.Primary) {
                Text("确认", style = MiuixTheme.textStyles.button)
            }
        }
    }
    GlassBottomSheet(onDismissRequest = { showSheet = false }, show = showSheet, backdrop = backdrop,
        title = "GlassBottomSheet") { _ ->
        Column(modifier = Modifier.padding(16.dp)) {
            Text("贴底玻璃抽屉，支持拖拽关闭与背景模糊采样。")
            Spacer(Modifier.height(12.dp))
            TextButton(text = "关闭", onClick = { showSheet = false }, modifier = Modifier.fillMaxWidth())
        }
    }
    GlassSearchOverlay(expanded = showSearch, onDismissRequest = { showSearch = false },
        label = "搜索 MIUIX 玻璃组件") { query ->
        Column {
            listOf("GlassCard", "GlassDialog", "GlassPopup", "GlassNavigationBar", "GlassDropdownPreference")
                .filter { query.isBlank() || it.contains(query, true) }
                .forEach {
                    top.yukonga.miuix.kmp.basic.BasicComponent(title = it, onClick = { showMessage(it); showSearch = false })
                    HorizontalDivider()
                }
        }
    }
    GlassPopup(show = showPopup, onDismissRequest = { showPopup = false },
        anchorBounds = popupBounds, backdrop = backdrop) {
        GlassPopupItem(text = "分享", icon = AppIcons.Share, onClick = { showPopup = false })
        GlassPopupItem(text = "收藏", selected = true, onClick = { showPopup = false })
        GlassPopupItem(text = "子菜单", showArrow = true, onClick = { showPopup = false; showSecondary = true })
        GlassPopupItem(text = "不可用", enabled = false, onClick = {})
    }
    GlassSecondaryPopup(show = showSecondary, onDismissRequest = { showSecondary = false },
        anchorBounds = popupBounds, backdrop = backdrop) {
        GlassPopupItem(text = "二级操作 A", onClick = { showSecondary = false })
        GlassPopupItem(text = "二级操作 B", onClick = { showSecondary = false })
    }
    GlassDropdownPopup(show = showDropdown, onDismissRequest = { showDropdown = false },
        anchorBounds = dropdownBounds, backdrop = backdrop) {
        GlassPopupItem(text = "清透", selected = true, onClick = { showDropdown = false })
        GlassPopupItem(text = "磨砂", onClick = { showDropdown = false })
    }
    GlassTransformPopup(show = showTransform, onDismissRequest = { showTransform = false },
        anchor = transformAnchor, backdrop = backdrop, anchorContent = { Text("⋯") }) {
        GlassPopupItem(text = "重命名", onClick = { showTransform = false })
        GlassPopupItem(text = "删除", onClick = { showTransform = false })
    }
}

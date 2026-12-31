package com.defaultuesr.defaulttool.ui


import com.defaultuesr.defaulttool.i18n.Loc
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.defaultuesr.defaulttool.data.ToolStore
import com.defaultuesr.defaulttool.ui.screens.DeviceScreen
import com.defaultuesr.defaulttool.ui.screens.FilesScreen
import com.defaultuesr.defaulttool.ui.screens.HomeScreen
import com.defaultuesr.defaulttool.ui.screens.SettingsScreen
import com.defaultuesr.defaulttool.ui.screens.ToolsScreen
import com.defaultuesr.defaulttool.ui.showcase.ShowcaseScreen
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.menu.OverlayIconDropdownMenu
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

val MAIN_TABS = listOf(Loc.t("首页"), Loc.t("工具"), Loc.t("设备"), Loc.t("文件"), Loc.t("设置"))

@Composable
fun DefaultToolTheme(
    store: ToolStore,
    content: @Composable () -> Unit
) {
    val mode = when (store.darkMode) {
        "light" -> ColorSchemeMode.Light
        "dark" -> ColorSchemeMode.Dark
        "monet" -> ColorSchemeMode.MonetSystem
        else -> ColorSchemeMode.System
    }
    val controller = remember(store.darkMode, store.accentColor) {
        if (mode == ColorSchemeMode.MonetSystem) {
            ThemeController(mode, keyColor = store.accentColor)
        } else {
            ThemeController(mode)
        }
    }
    MiuixTheme(controller = controller, content = content)
}

@Composable
fun DefaultToolApp(store: ToolStore, onFinish: () -> Unit) {
    val backdrop = rememberLayerBackdrop()
    var tab by remember { mutableIntStateOf(0) }
    var showGallery by remember { mutableStateOf(false) }
    var toolsSubTab by remember { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = { msg -> scope.launch { snackbar.showSnackbar(msg) } }
    val glass = store.glassEnabled

    val titles = if (showGallery) listOf(Loc.t("MIUIX 组件展厅")) else MAIN_TABS
    val currentTitle = titles.getOrNull(tab) ?: "DefaultTool"

    val moreEntries = listOf(
        DropdownEntry(
            listOf(
                DropdownItem(text = Loc.t("MIUIX 组件展厅"), onClick = { showGallery = true; showMessage(Loc.t("已打开组件展厅")) }),
                DropdownItem(text = Loc.t("文本与计算工具"), onClick = { showGallery = false; tab = 1; toolsSubTab = 0 }),
                DropdownItem(text = Loc.t("图像与二维码"), onClick = { showGallery = false; tab = 1; toolsSubTab = 1 }),
                DropdownItem(text = Loc.t("网络诊断"), onClick = { showGallery = false; tab = 1; toolsSubTab = 2 }),
                DropdownItem(text = Loc.t("便签与剪贴板"), onClick = { showGallery = false; tab = 1; toolsSubTab = 3 }),
                DropdownItem(text = Loc.t("退出"), onClick = onFinish)
            )
        )
    )

    DefaultToolTheme(store) {
        Scaffold(
            topBar = {
                if (glass) {
                    GlassTopAppBar(
                        title = currentTitle,
                        subtitle = Loc.t("DefaultTool · HyperOS 风格全能工具箱"),
                        isContentScrolled = false,
                        backdrop = backdrop,
                        navigationIcon = {
                            GlassIconButton(onClick = { showGallery = !showGallery }, backdrop = backdrop) {
                                Icon(AppIcons.Gallery, contentDescription = Loc.t("组件展厅"))
                            }
                        },
                        actions = {
                            GlassIconButton(onClick = { showMessage("DefaultTool v1.0.0") }, backdrop = backdrop) {
                                Icon(AppIcons.Info, contentDescription = Loc.t("关于"))
                            }
                        }
                    )
                } else {
                    SmallTopAppBar(
                        title = currentTitle,
                        navigationIcon = {
                            IconButton(onClick = { showGallery = !showGallery }) {
                                Icon(AppIcons.Gallery, contentDescription = Loc.t("组件展厅"))
                            }
                        },
                        actions = {
                            OverlayIconDropdownMenu(entry = moreEntries.first()) {
                                Icon(AppIcons.More, contentDescription = Loc.t("更多功能"))
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (glass) {
                    GlassNavigationBar(
                        items = listOf(
                            GlassNavigationItem(AppIcons.Home, Loc.t("首页")),
                            GlassNavigationItem(AppIcons.Tools, Loc.t("工具")),
                            GlassNavigationItem(AppIcons.Device, Loc.t("设备")),
                            GlassNavigationItem(AppIcons.Files, Loc.t("文件")),
                            GlassNavigationItem(AppIcons.Settings, Loc.t("设置"))
                        ),
                        selectedIndex = tab,
                        onSelect = { tab = it; showGallery = false },
                        backdrop = backdrop,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                } else {
                    NavigationBar {
                        val icons = listOf(AppIcons.Home, AppIcons.Tools, AppIcons.Device, AppIcons.Files, AppIcons.Settings)
                        MAIN_TABS.forEachIndexed { index, label ->
                            NavigationBarItem(
                                selected = !showGallery && tab == index,
                                onClick = { tab = index; showGallery = false },
                                icon = icons[index],
                                label = label
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (!showGallery && tab == 0) {
                    if (glass) {
                        GlassFloatingActionButton(
                            onClick = { showGallery = true; showMessage(Loc.t("浏览全部 MIUIX 组件")) },
                            backdrop = backdrop
                        ) {
                            Icon(AppIcons.Gallery, contentDescription = Loc.t("组件展厅"), tint = MiuixTheme.colorScheme.onPrimary)
                        }
                    } else {
                        FloatingActionButton(onClick = { showGallery = true; showMessage(Loc.t("浏览全部 MIUIX 组件")) }) {
                            Icon(AppIcons.Gallery, contentDescription = Loc.t("组件展厅"))
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(state = snackbar) }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .layerBackdrop(backdrop)
                    .background(MiuixTheme.colorScheme.background)
            ) {
                if (showGallery) {
                    ShowcaseScreen(backdrop = backdrop, showMessage = showMessage, onClose = { showGallery = false })
                } else {
                    when (tab) {
                        0 -> HomeScreen(store = store, showMessage = showMessage, onOpenTools = { sub ->
                            toolsSubTab = sub; tab = 1; showGallery = false
                        }, onOpenGallery = { showGallery = true })
                        1 -> ToolsScreen(store = store, initialSubTab = toolsSubTab, showMessage = showMessage, onSubTabChange = { toolsSubTab = it })
                        2 -> DeviceScreen(showMessage = showMessage)
                        3 -> FilesScreen(showMessage = showMessage)
                        4 -> SettingsScreen(store = store, showMessage = showMessage, onOpenGallery = { showGallery = true })
                    }
                }
            }
        }
    }
}

/** 轻量通用信息行，供各功能页复用 */
@Composable
fun InfoLine(label: String, value: String) {
    Surface(modifier = Modifier.fillMaxSize().padding(vertical = 2.dp)) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text(label, style = MiuixTheme.textStyles.body2, modifier = Modifier.weight(1f))
            Text(value, style = MiuixTheme.textStyles.body2)
        }
    }
}

package com.defaultuesr.defaulttool.ui.screens


import com.defaultuesr.defaulttool.i18n.Loc
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.defaultuesr.defaulttool.data.ToolStore
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.ColorPalette
import top.yukonga.miuix.kmp.basic.ColorPicker
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.OverlaySpinnerPreference
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import top.yukonga.miuix.kmp.preference.RangeSliderPreference
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.preference.TextFieldPreference
import top.yukonga.miuix.kmp.preference.WindowDropdownPreference
import top.yukonga.miuix.kmp.preference.WindowSpinnerPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun SettingsScreen(
    store: ToolStore,
    showMessage: (String) -> Unit,
    onOpenGallery: () -> Unit
) {
    val themes = listOf(Loc.t("跟随系统"), Loc.t("浅色"), Loc.t("深色"), Loc.t("Monet 动态取色"))
    val themeKeys = listOf("system", "light", "dark", "monet")
    var themeIndex by remember { mutableIntStateOf(themeKeys.indexOf(store.darkMode).coerceAtLeast(0)) }
    var dropdownIndex by remember { mutableIntStateOf(0) }
    var sliderValue by remember { mutableFloatStateOf(0.65f) }
    var rangeValue by remember { mutableStateOf(0.2f..0.8f) }
    var check by remember { mutableStateOf(true) }
    var radio by remember { mutableIntStateOf(0) }
    var confirmClear by remember { mutableStateOf(false) }
    val entries = listOf(
        DropdownEntry(listOf(
            DropdownItem(text = Loc.t("紧凑"), onClick = { showMessage(Loc.t("已选择紧凑布局")) }),
            DropdownItem(text = Loc.t("舒适"), onClick = { showMessage(Loc.t("已选择舒适布局")) }),
            DropdownItem(text = Loc.t("卡片"), onClick = { showMessage(Loc.t("已选择卡片布局")) })
        ))
    )

    val languageKeys = com.defaultuesr.defaulttool.i18n.Loc.LANGUAGE_CODES
    val languageOptions = languageKeys.map { com.defaultuesr.defaulttool.i18n.Loc.displayName(it) }
    var languageIndex by remember { mutableIntStateOf(languageKeys.indexOf(store.language).coerceAtLeast(0)) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SmallTitle(Loc.t("外观与主题"))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column {
                OverlayDropdownPreference(
                    title = com.defaultuesr.defaulttool.i18n.Loc.t("语言"),
                    summary = com.defaultuesr.defaulttool.i18n.Loc.t("支持 简体中文、繁體中文、English、日本語、한국어"),
                    items = languageOptions,
                    selectedIndex = languageIndex,
                    onSelectedIndexChange = {
                        languageIndex = it
                        store.updateLanguage(languageKeys[it])
                        showMessage(com.defaultuesr.defaulttool.i18n.Loc.f("语言已切换为 %s", com.defaultuesr.defaulttool.i18n.Loc.displayName(languageKeys[it])))
                    }
                )
                HorizontalDivider()
                OverlayDropdownPreference(
                    title = Loc.t("主题模式"),
                    summary = Loc.t("支持 Monet 壁纸动态取色"),
                    items = themes,
                    selectedIndex = themeIndex,
                    onSelectedIndexChange = {
                        themeIndex = it
                        store.updateDarkMode(themeKeys[it])
                        showMessage(Loc.f("主题已切换：%s", themes[it]))
                    }
                )
                HorizontalDivider()
                SwitchPreference(
                    title = Loc.t("液态玻璃界面"),
                    summary = Loc.t("启用 GlassTopAppBar 与 GlassNavigationBar（Android 13+）"),
                    checked = store.glassEnabled,
                    onCheckedChange = { store.updateGlassEnabled(it); showMessage(if (it) Loc.t("已开启液态玻璃") else Loc.t("已关闭液态玻璃")) }
                )
                HorizontalDivider()
                ArrowPreference(title = Loc.t("MIUIX 组件展厅"), summary = Loc.t("查看全部基础、扩展、浮层与玻璃组件"), onClick = onOpenGallery)
                HorizontalDivider()
                ColorPicker(
                    color = store.accentColor,
                    onColorChanged = { store.updateAccentColor(it) },
                    modifier = Modifier.fillMaxWidth().height(110.dp).padding(12.dp)
                )
                ColorPalette(
                    color = store.accentColor,
                    onColorChanged = { store.updateAccentColor(it) },
                    modifier = Modifier.fillMaxWidth().height(70.dp).padding(horizontal = 12.dp)
                )
                Text(Loc.f("当前主题种子色：%s", com.defaultuesr.defaulttool.data.ImageTools.argbToHex(com.defaultuesr.defaulttool.data.ImageTools.composeColorToArgb(store.accentColor))),
                    style = MiuixTheme.textStyles.footnote2, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }

        SmallTitle(Loc.t("行为偏好"))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column {
                SwitchPreference(title = Loc.t("自动记录剪贴板"), summary = Loc.t("仅在设备本地保存最近 20 条"),
                    checked = store.autoCopy, onCheckedChange = { store.updateAutoCopy(it) })
                HorizontalDivider()
                CheckboxPreference(title = Loc.t("首页默认仅显示收藏"), checked = store.showFavoritesOnly,
                    onCheckedChange = { store.updateFavoritesOnly(it) })
                HorizontalDivider()
                RadioButtonPreference(title = Loc.t("列表风格 A"), selected = radio == 0, onClick = { radio = 0 })
                RadioButtonPreference(title = Loc.t("列表风格 B"), selected = radio == 1, onClick = { radio = 1 })
                HorizontalDivider()
                SliderPreference(value = sliderValue, onValueChange = { sliderValue = it },
                    title = "SliderPreference", valueRange = 0f..1f, valueText = "%.2f".format(sliderValue))
                HorizontalDivider()
                RangeSliderPreference(value = rangeValue, onValueChange = { rangeValue = it },
                    title = "RangeSliderPreference", valueRange = 0f..1f,
                    valueText = "%.1f - %.1f".format(rangeValue.start, rangeValue.endInclusive))
                HorizontalDivider()
                TextFieldPreference(state = rememberTextFieldState(""), title = "TextFieldPreference", placeholder = Loc.t("输入自定义备注"))
                HorizontalDivider()
                OverlayDropdownPreference(title = "OverlayDropdownPreference", items = listOf(Loc.t("默认"), Loc.t("简洁"), Loc.t("丰富")),
                    selectedIndex = dropdownIndex, onSelectedIndexChange = { dropdownIndex = it })
                HorizontalDivider()
                OverlaySpinnerPreference(title = "OverlaySpinnerPreference",
                    items = listOf(Loc.t("默认"), Loc.t("简洁"), Loc.t("丰富")).map { DropdownItem(text = it) },
                    selectedIndex = dropdownIndex, onSelectedIndexChange = { dropdownIndex = it })
                HorizontalDivider()
                WindowDropdownPreference(title = "WindowDropdownPreference", items = listOf(Loc.t("默认"), Loc.t("简洁"), Loc.t("丰富")),
                    selectedIndex = dropdownIndex, onSelectedIndexChange = { dropdownIndex = it })
                HorizontalDivider()
                WindowSpinnerPreference(title = "WindowSpinnerPreference",
                    items = listOf(Loc.t("默认"), Loc.t("简洁"), Loc.t("丰富")).map { DropdownItem(text = it) },
                    selectedIndex = dropdownIndex, onSelectedIndexChange = { dropdownIndex = it })
                HorizontalDivider()
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = check, onCheckedChange = { check = it })
                    Spacer(Modifier.width(8.dp))
                    Text(Loc.t("启用浮动快捷按钮"), style = MiuixTheme.textStyles.body2)
                    Spacer(Modifier.weight(1f))
                    Switch(checked = check, onCheckedChange = { check = it })
                }
            }
        }

        SmallTitle(Loc.t("数据与关于"))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("DefaultTool v1.0.0", style = MiuixTheme.textStyles.subtitle)
                Text(Loc.t("基于 MIUIX Compose UI（0.9.5-rc08）打造的全能安卓工具箱，覆盖全部基础组件、扩展组件、Overlay/Window 浮层与 Glass 玻璃组件。所有数据仅保存在本地。"),
                    style = MiuixTheme.textStyles.body2)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { confirmClear = true }) { Text(Loc.t("清理本地便签与历史")) }
                    TextButton(text = Loc.t("组件展厅"), onClick = onOpenGallery)
                }
            }
        }
        Spacer(Modifier.height(60.dp))
    }

    OverlayDialog(
        show = confirmClear,
        title = Loc.t("确认清理"),
        summary = Loc.t("将删除本地便签与剪贴板历史，此操作不可恢复。"),
        onDismissRequest = { confirmClear = false }
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Button(onClick = {
                store.clearNotes(); store.clearClipboard(); confirmClear = false
                showMessage(Loc.t("本地数据已清理"))
            }, modifier = Modifier.fillMaxWidth()) { Text(Loc.t("确认清理")) }
            Spacer(Modifier.height(8.dp))
            TextButton(text = Loc.t("取消"), onClick = { confirmClear = false }, modifier = Modifier.fillMaxWidth())
        }
    }
}

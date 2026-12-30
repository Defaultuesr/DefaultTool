package com.defaultuesr.defaulttool.ui.showcase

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.defaultuesr.defaulttool.ui.AppIcons
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.menu.OverlayDropdownMenu
import top.yukonga.miuix.kmp.menu.OverlayIconCascadingDropdownMenu
import top.yukonga.miuix.kmp.menu.OverlayIconDropdownMenu
import top.yukonga.miuix.kmp.menu.WindowDropdownMenu
import top.yukonga.miuix.kmp.menu.WindowIconCascadingDropdownMenu
import top.yukonga.miuix.kmp.menu.WindowIconDropdownMenu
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
fun ExtendedComponentsShowcase(showMessage: (String) -> Unit) {
    var sw by remember { mutableStateOf(true) }
    var cb by remember { mutableStateOf(false) }
    var radio by remember { mutableIntStateOf(0) }
    var idx by remember { mutableIntStateOf(0) }
    var temp by remember { mutableFloatStateOf(0.7f) }
    var range by remember { mutableStateOf(0.2f..0.8f) }
    val options = listOf("默认", "简洁", "丰富")

    val menuEntry = DropdownEntry(items = listOf("编辑", "复制", "分享").map {
        DropdownItem(text = it, onClick = { showMessage("菜单动作：$it") })
    })
    val cascadingEntry = DropdownEntry(items = listOf(
        DropdownItem(text = "查看模式", children = listOf("列表", "网格").map {
            DropdownItem(text = it, onClick = { showMessage("子菜单：$it") })
        }),
        DropdownItem(text = "刷新", onClick = { showMessage("刷新") })
    ))

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SmallTitle("① miuix-preference · 设置项组件（11 个）")
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.secondaryContainer)) {
            Column {
                ArrowPreference(title = "ArrowPreference", summary = "带箭头的导航行", onClick = { showMessage("ArrowPreference") })
                HorizontalDivider()
                SwitchPreference(title = "SwitchPreference", summary = "双态开关设置项", checked = sw, onCheckedChange = { sw = it })
                HorizontalDivider()
                CheckboxPreference(title = "CheckboxPreference", summary = "多项选择", checked = cb, onCheckedChange = { cb = it })
                HorizontalDivider()
                RadioButtonPreference(title = "RadioButtonPreference A", selected = radio == 0, onClick = { radio = 0 })
                RadioButtonPreference(title = "RadioButtonPreference B", selected = radio == 1, onClick = { radio = 1 })
                HorizontalDivider()
                SliderPreference(value = temp, onValueChange = { temp = it }, title = "SliderPreference",
                    valueRange = 0f..2f, valueText = "%.2f".format(temp))
                HorizontalDivider()
                RangeSliderPreference(value = range, onValueChange = { range = it }, title = "RangeSliderPreference",
                    valueRange = 0f..1f, valueText = "%.1f - %.1f".format(range.start, range.endInclusive))
                HorizontalDivider()
                TextFieldPreference(state = rememberTextFieldState(""), title = "TextFieldPreference", placeholder = "输入内容")
                HorizontalDivider()
                OverlayDropdownPreference(title = "OverlayDropdownPreference", items = options,
                    selectedIndex = idx, onSelectedIndexChange = { idx = it })
                HorizontalDivider()
                OverlaySpinnerPreference(title = "OverlaySpinnerPreference",
                    items = options.map { DropdownItem(text = it) },
                    selectedIndex = idx, onSelectedIndexChange = { idx = it })
                HorizontalDivider()
                WindowDropdownPreference(title = "WindowDropdownPreference", items = options,
                    selectedIndex = idx, onSelectedIndexChange = { idx = it })
                HorizontalDivider()
                WindowSpinnerPreference(title = "WindowSpinnerPreference",
                    items = options.map { DropdownItem(text = it) },
                    selectedIndex = idx, onSelectedIndexChange = { idx = it })
            }
        }

        SmallTitle("② miuix-menu · Overlay 动作菜单（3 个）")
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.secondaryContainer)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OverlayDropdownMenu(title = "OverlayDropdownMenu", entry = menuEntry, modifier = Modifier.weight(1f))
                    OverlayIconDropdownMenu(entry = menuEntry) { Icon(AppIcons.Menu, contentDescription = "菜单") }
                    OverlayIconCascadingDropdownMenu(entry = cascadingEntry) { Icon(AppIcons.More, contentDescription = "级联") }
                }
                Text("当前选择：${options.getOrNull(idx)}", style = MiuixTheme.textStyles.body2)
            }
        }

        SmallTitle("③ miuix-menu · Window 窗口级动作菜单（3 个）")
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.secondaryContainer)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WindowDropdownMenu(title = "WindowDropdownMenu", entry = menuEntry, modifier = Modifier.weight(1f))
                    WindowIconDropdownMenu(entry = menuEntry) { Icon(AppIcons.Menu, contentDescription = "菜单") }
                    WindowIconCascadingDropdownMenu(entry = cascadingEntry) { Icon(AppIcons.More, contentDescription = "级联") }
                }
                Text("窗口级菜单不依赖 Scaffold 弹窗宿主。", style = MiuixTheme.textStyles.footnote2)
            }
        }
        Spacer(Modifier.height(48.dp))
    }
}

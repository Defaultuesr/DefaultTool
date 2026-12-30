package com.defaultuesr.defaulttool.ui.screens

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.defaultuesr.defaulttool.data.FileTools
import com.defaultuesr.defaulttool.data.ImageTools
import com.defaultuesr.defaulttool.data.TextTools
import com.defaultuesr.defaulttool.data.ToolStore
import com.defaultuesr.defaulttool.ui.AppIcons
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.ColorPalette
import top.yukonga.miuix.kmp.basic.ColorPicker
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.NumberPicker
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ImageToolsPanel(store: ToolStore, showMessage: (String) -> Unit) {
    val context = LocalContext.current
    var uri by remember { mutableStateOf<Uri?>(null) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var quality by remember { mutableFloatStateOf(0.8f) }
    var maxDim by remember { mutableFloatStateOf(0.7f) }
    var qrText by remember { mutableStateOf("https://github.com/Defaultuesr/DefaultTool") }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pickedColor by remember { mutableStateOf(Color(0xFF6B5CE7)) }
    var solidWidth by remember { mutableIntStateOf(512) }
    var solidHeight by remember { mutableIntStateOf(512) }
    var dominant by remember { mutableStateOf<List<Int>>(emptyList()) }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { result ->
        uri = result
        if (result != null) {
            bitmap = ImageTools.loadBitmap(context, result, 2048)
            dominant = bitmap?.let { ImageTools.dominantColors(it) } ?: emptyList()
            showMessage("图片已载入")
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SmallTitle("图片压缩 · 九宫格切图 · 主色提取")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { pickImage.launch("image/*") }) { Text("选择图片") }
                    Spacer(Modifier.width(8.dp))
                    bitmap?.let {
                        Text("${it.width}×${it.height} · ${TextTools.formatBytes(it.byteCount.toLong())}",
                            style = MiuixTheme.textStyles.body2)
                    } ?: Text("未选择图片", style = MiuixTheme.textStyles.body2)
                }
                bitmap?.let { bmp ->
                    Image(bitmap = bmp.asImageBitmap(), contentDescription = "预览",
                        modifier = Modifier.fillMaxWidth().height(180.dp), contentScale = ContentScale.Fit)
                    Text("压缩质量：${(quality * 100).toInt()}%", style = MiuixTheme.textStyles.body2)
                    Slider(value = quality, onValueChange = { quality = it })
                    Text("最大边长比例：${(maxDim * 100).toInt()}%（上限 2048px）", style = MiuixTheme.textStyles.body2)
                    Slider(value = maxDim, onValueChange = { maxDim = it })
                    val maxPx = (2048 * maxDim).toInt().coerceAtLeast(128)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            val out = ImageTools.compress(bmp, (quality * 100).toInt(), maxPx)
                            val saved = FileTools.saveBitmap(context, out, "dt_compressed_${System.currentTimeMillis()}.png")
                            if (saved != null) {
                                store.addClipboard("已保存压缩图到 Download/DefaultTool")
                                showMessage("压缩图已保存 · ${out.width}×${out.height}")
                            } else showMessage("保存失败，请检查存储权限")
                        }) { Text("压缩并保存") }
                        TextButton(text = "九宫格切图", onClick = {
                            val tiles = ImageTools.splitGrid(bmp, 3)
                            tiles.forEachIndexed { i, tile ->
                                FileTools.saveBitmap(context, tile, "dt_grid_${System.currentTimeMillis()}_$i.png")
                            }
                            showMessage("已生成并保存 ${tiles.size} 张切图")
                        })
                    }
                }
                if (dominant.isNotEmpty()) {
                    HorizontalDivider()
                    Text("MD3 主色提取", style = MiuixTheme.textStyles.subtitle)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        dominant.forEach { c ->
                            Surface(modifier = Modifier.size(42.dp), color = Color(c),
                                onClick = { pickedColor = Color(c); showMessage("已选色 ${ImageTools.argbToHex(c)}") }) {
                                Box(Modifier.size(42.dp))
                            }
                        }
                    }
                }
            }
        }

        SmallTitle("二维码生成")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextField(value = qrText, onValueChange = { qrText = it }, label = "二维码内容", modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        qrBitmap = ImageTools.qrBitmap(qrText, 512,
                            ImageTools.composeColorToArgb(pickedColor), AndroidColor.WHITE)
                    }) { Text("生成二维码") }
                    qrBitmap?.let { qr ->
                        TextButton(text = "保存 PNG", onClick = {
                            val saved = FileTools.saveBitmap(context, qr, "dt_qr_${System.currentTimeMillis()}.png")
                            if (saved != null) {
                                FileTools.shareFile(context, saved, "image/png")
                                showMessage("二维码已保存")
                            } else showMessage("二维码保存失败")
                        })
                    }
                }
                qrBitmap?.let {
                    Image(bitmap = it.asImageBitmap(), contentDescription = "二维码",
                        modifier = Modifier.size(180.dp))
                }
            }
        }

        SmallTitle("取色 · 纯色图片生成")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(modifier = Modifier.fillMaxWidth().height(52.dp), color = pickedColor) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(ImageTools.argbToHex(ImageTools.composeColorToArgb(pickedColor)), style = MiuixTheme.textStyles.subtitle)
                        Text(ImageTools.argbToRgb(ImageTools.composeColorToArgb(pickedColor)) + " · " +
                            ImageTools.argbToHsl(ImageTools.composeColorToArgb(pickedColor)), style = MiuixTheme.textStyles.footnote2)
                    }
                }
                ColorPicker(color = pickedColor, onColorChanged = { pickedColor = it }, modifier = Modifier.fillMaxWidth().height(120.dp))
                ColorPalette(color = pickedColor, onColorChanged = { pickedColor = it }, modifier = Modifier.fillMaxWidth().height(80.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("宽 ${solidWidth} · 高 ${solidHeight}", style = MiuixTheme.textStyles.body2, modifier = Modifier.weight(1f))
                    NumberPicker(value = solidWidth / 64, onValueChange = { solidWidth = it * 64 }, range = 1..32, modifier = Modifier.height(100.dp))
                    NumberPicker(value = solidHeight / 64, onValueChange = { solidHeight = it * 64 }, range = 1..32, modifier = Modifier.height(100.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val bmp = ImageTools.solidColor(solidWidth, solidHeight, ImageTools.composeColorToArgb(pickedColor))
                        val uri = FileTools.saveBitmap(context, bmp, "dt_solid_${System.currentTimeMillis()}.png")
                        if (uri != null) showMessage("纯色图片已保存") else showMessage("保存失败")
                    }) { Text("生成纯色图") }
                    IconButton(onClick = { store.updateAccentColor(pickedColor); showMessage("已设为主题种子色") }) {
                        Icon(AppIcons.Palette, contentDescription = "设为主题色")
                    }
                }
            }
        }
        Spacer(Modifier.height(48.dp))
    }
}

package com.defaultuesr.defaulttool.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.Display
import android.view.WindowManager
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppEntry(
    val label: String,
    val packageName: String,
    val versionName: String,
    val targetSdk: Int,
    val isSystem: Boolean,
    val firstInstallTime: Long,
    val apkPath: String,
    val icon: android.graphics.drawable.Drawable?
)

data class InfoRow(val label: String, val value: String)

object DeviceTools {

    fun deviceInfo(context: Context): List<InfoRow> {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mem = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
        val stat = StatFs(Environment.getDataDirectory().path)
        val display = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val metrics = context.resources.displayMetrics
        val battery = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val sensors = (context.getSystemService(Context.SENSOR_SERVICE) as SensorManager)
            .getSensorList(Sensor.TYPE_ALL)
        val abi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Build.SUPPORTED_ABIS.joinToString(", ")
        } else Build.CPU_ABI

        return listOf(
            InfoRow("设备名称", "${Build.MANUFACTURER} ${Build.MODEL}"),
            InfoRow("设备代号", Build.DEVICE),
            InfoRow("主板 / 平台", "${Build.BOARD} / ${Build.HARDWARE}"),
            InfoRow("Android 版本", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"),
            InfoRow("安全补丁", Build.VERSION.SECURITY_PATCH),
            InfoRow("Build ID", Build.DISPLAY),
            InfoRow("CPU 架构", abi),
            InfoRow("运行内存", "${TextTools.formatBytes(mem.totalMem)} · 可用 ${TextTools.formatBytes(mem.availMem)}"),
            InfoRow("存储空间", "${TextTools.formatBytes(stat.totalBytes)} · 可用 ${TextTools.formatBytes(stat.availableBytes)}"),
            InfoRow("屏幕分辨率", "${metrics.widthPixels} × ${metrics.heightPixels} @ ${metrics.densityDpi}dpi"),
            InfoRow("刷新率", if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val mode = display.defaultDisplay.mode
                "${mode.refreshRate} Hz"
            } else "未知"),
            InfoRow("电池", "$level% · ${if (battery.isCharging) "充电中" else "未充电"}"),
            InfoRow("传感器", "${sensors.size} 个（${sensors.take(6).joinToString("、") { it.name }}）"),
            InfoRow("运行时间", formatUptime(java.lang.System.currentTimeMillis() - android.os.SystemClock.elapsedRealtime())),
            InfoRow("测试密钥构建", Build.TAGS.contains("test-keys").toString()),
            InfoRow("Fingerprint", Build.FINGERPRINT)
        )
    }

    private fun formatUptime(bootTime: Long): String {
        val diff = System.currentTimeMillis() - bootTime
        val days = diff / 86_400_000
        val hours = (diff / 3_600_000) % 24
        val mins = (diff / 60_000) % 60
        return "$days 天 $hours 小时 $mins 分"
    }

    fun installedApps(context: Context, includeSystem: Boolean = false): List<AppEntry> {
        val pm = context.packageManager
        return pm.getInstalledPackages(PackageManager.GET_META_DATA or PackageManager.GET_PERMISSIONS)
            .asSequence()
            .filter { includeSystem || ((it.applicationInfo?.flags ?: 0) and ApplicationInfo.FLAG_SYSTEM) == 0 }
            .map { info ->
                val app = info.applicationInfo ?: return@map null
                AppEntry(
                    label = app.loadLabel(pm).toString(),
                    packageName = info.packageName,
                    versionName = info.versionName ?: "—",
                    targetSdk = app.targetSdkVersion,
                    isSystem = (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                    firstInstallTime = info.firstInstallTime,
                    apkPath = app.sourceDir ?: "",
                    icon = runCatching { app.loadIcon(pm) }.getOrNull()
                )
            }
            .filterNotNull()
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
            .toList()
    }

    fun appSizeMB(path: String): Double = runCatching {
        File(path).length() / (1024.0 * 1024.0)
    }.getOrDefault(0.0)

    fun formatInstallTime(ms: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(ms))

    data class Shortcut(val title: String, val action: String, val summary: String)

    val systemShortcuts = listOf(
        Shortcut("系统设置", Settings.ACTION_SETTINGS, "打开 Android 系统设置"),
        Shortcut("开发者选项", Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS, "USB 调试、动画缩放等"),
        Shortcut("WLAN 设置", Settings.ACTION_WIFI_SETTINGS, "查看与管理 Wi-Fi"),
        Shortcut("显示设置", Settings.ACTION_DISPLAY_SETTINGS, "亮度、分辨率、刷新率"),
        Shortcut("声音设置", Settings.ACTION_SOUND_SETTINGS, "音量与振动"),
        Shortcut("电池设置", Intent.ACTION_POWER_USAGE_SUMMARY, "电池用量与省电"),
        Shortcut("应用管理", Settings.ACTION_APPLICATION_SETTINGS, "系统应用列表"),
        Shortcut("无障碍", Settings.ACTION_ACCESSIBILITY_SETTINGS, "无障碍服务"),
        Shortcut("存储设置", Settings.ACTION_INTERNAL_STORAGE_SETTINGS, "存储空间管理"),
        Shortcut("关于手机", Settings.ACTION_DEVICE_INFO_SETTINGS, "硬件与系统信息")
    )

    fun shortcutIntent(action: String): Intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}

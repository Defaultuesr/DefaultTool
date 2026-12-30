package com.defaultuesr.defaulttool.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.net.URL

object NetworkTools {

    fun networkSummary(context: Context): List<InfoRow> {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val caps = network?.let { cm.getNetworkCapabilities(it) }
        val transport = when {
            caps == null -> "未连接"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WLAN"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "移动数据"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "以太网"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
            else -> "其他"
        }
        val rows = mutableListOf(InfoRow("当前网络", transport))
        if (caps != null) {
            rows += InfoRow("下行/上行估算", "${caps.linkDownstreamBandwidthKbps / 1000} / ${caps.linkUpstreamBandwidthKbps / 1000} Mbps")
            rows += InfoRow("网络验证", if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) "可访问互联网" else "无互联网")
        }
        if (transport == "WLAN") {
            val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val info = wifi.connectionInfo
            rows += InfoRow("Wi-Fi SSID", info.ssid.trim('"'))
            rows += InfoRow("BSSID", info.bssid ?: "—")
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                @Suppress("DEPRECATION")
                rows += InfoRow("IP 地址", intToIp(info.ipAddress))
            }
            rows += InfoRow("链路速率", "${info.linkSpeed} Mbps")
            rows += InfoRow("信号强度", "${info.rssi} dBm")
        }
        rows += localIps().map { InfoRow("本机地址", it) }
        return rows
    }

    private fun intToIp(value: Int): String =
        "${value and 0xFF}.${(value shr 8) and 0xFF}.${(value shr 16) and 0xFF}.${(value shr 24) and 0xFF}"

    fun localIps(): List<String> = runCatching {
        NetworkInterface.getNetworkInterfaces().toList()
            .flatMap { it.inetAddresses.toList() }
            .filter { !it.isLoopbackAddress && !it.isLinkLocalAddress }
            .map { it.hostAddress ?: "" }
            .distinct()
    }.getOrDefault(emptyList())

    fun dnsLookup(host: String, timeoutMs: Int = 3000): List<String> = runCatching {
        InetAddress.getAllByName(host.trim()).map { it.hostAddress ?: "—" }.distinct()
    }.getOrDefault(emptyList())

    data class PingResult(val host: String, val ok: Boolean, val ms: Long?, val output: String)

    fun ping(host: String, count: Int = 2): PingResult {
        val target = host.trim()
        if (target.isBlank()) return PingResult(target, false, null, "请输入主机地址")
        val start = System.nanoTime()
        return runCatching {
            val cmd = arrayOf("/system/bin/ping", "-c", count.toString(), "-W", "2", target)
            val proc = Runtime.getRuntime().exec(cmd)
            val out = BufferedReader(InputStreamReader(proc.inputStream)).use { it.readText() }
            val err = BufferedReader(InputStreamReader(proc.errorStream)).use { it.readText() }
            val code = proc.waitFor()
            val elapsed = (System.nanoTime() - start) / 1_000_000L
            val ms = Regex("time[=<]([0-9.]+)\\s*ms").find(out)?.groupValues?.get(1)?.toDoubleOrNull()?.toLong()
            PingResult(target, code == 0, ms ?: if (code == 0) elapsed else null,
                (out + err).trim().ifBlank { if (code == 0) "连通" else "无法连通" })
        }.getOrElse { PingResult(target, false, null, "Ping 不可用：${it.message}") }
    }

    fun checkPort(host: String, port: Int, timeoutMs: Int = 2000): String = runCatching {
        require(port in 1..65535) { "端口范围 1-65535" }
        val start = System.nanoTime()
        Socket().use { socket ->
            socket.connect(InetSocketAddress(host.trim(), port), timeoutMs)
        }
        val ms = (System.nanoTime() - start) / 1_000_000L
        "端口 $port 开放 · 握手耗时 ${ms} ms"
    }.getOrElse { "端口 ${port} 不可用：${it.message}" }

    fun publicIp(): String = runCatching {
        val conn = URL("https://api.ipify.org").openConnection() as HttpURLConnection
        conn.connectTimeout = 4000
        conn.readTimeout = 4000
        conn.requestMethod = "GET"
        conn.inputStream.bufferedReader().use { it.readText().trim() }
    }.getOrElse { "获取失败：${it.message}" }

    val commonPorts = listOf(
        "21 FTP", "22 SSH", "23 Telnet", "53 DNS", "80 HTTP", "443 HTTPS",
        "3306 MySQL", "3389 RDP", "5432 PostgreSQL", "6379 Redis", "8080 HTTP-Alt"
    )
}

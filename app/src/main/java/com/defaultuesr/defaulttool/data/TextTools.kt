package com.defaultuesr.defaulttool.data

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object TextTools {

    fun base64Encode(input: String): String = runCatching {
        Base64.encodeToString(input.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
    }.getOrDefault("")

    fun base64Decode(input: String): String = runCatching {
        String(Base64.decode(input.trim(), Base64.DEFAULT), Charsets.UTF_8)
    }.getOrElse { "Base64 解码失败：${it.message ?: "格式不正确"}" }

    fun urlEncode(input: String): String = runCatching {
        URLEncoder.encode(input, "UTF-8")
    }.getOrDefault("")

    fun urlDecode(input: String): String = runCatching {
        URLDecoder.decode(input, "UTF-8")
    }.getOrElse { "URL 解码失败：${it.message ?: "格式不正确"}" }

    fun hash(input: String, algorithm: String): String = runCatching {
        val md = MessageDigest.getInstance(algorithm)
        md.digest(input.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }.getOrDefault("不支持的算法：$algorithm")

    private fun aesKey(secret: String): ByteArray =
        MessageDigest.getInstance("SHA-256").digest(secret.toByteArray(Charsets.UTF_8))

    fun aesEncrypt(plain: String, secret: String): String = runCatching {
        val iv = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(aesKey(secret), "AES"), IvParameterSpec(iv))
        val enc = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        Base64.encodeToString(iv, Base64.NO_WRAP) + ":" + Base64.encodeToString(enc, Base64.NO_WRAP)
    }.getOrElse { "AES 加密失败：${it.message}" }

    fun aesDecrypt(cipherText: String, secret: String): String = runCatching {
        val parts = cipherText.trim().split(":")
        require(parts.size == 2) { "密文格式应为 <IV>:<密文>" }
        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val data = Base64.decode(parts[1], Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(aesKey(secret), "AES"), IvParameterSpec(iv))
        String(cipher.doFinal(data), Charsets.UTF_8)
    }.getOrElse { "AES 解密失败：${it.message}" }

    fun formatJson(input: String, indent: Int = 2): String = runCatching {
        val trimmed = input.trim()
        val pretty = when {
            trimmed.startsWith("{") -> JSONObject(trimmed).toString(indent)
            trimmed.startsWith("[") -> JSONArray(trimmed).toString(indent)
            else -> return "不是合法的 JSON 对象或数组"
        }
        pretty
    }.getOrElse { "JSON 解析失败：${it.message}" }

    fun compactJson(input: String): String = runCatching {
        val trimmed = input.trim()
        when {
            trimmed.startsWith("{") -> JSONObject(trimmed).toString()
            trimmed.startsWith("[") -> JSONArray(trimmed).toString()
            else -> "不是合法的 JSON 对象或数组"
        }
    }.getOrElse { "JSON 解析失败：${it.message}" }

    fun timestampToDate(ts: Long, millis: Boolean = false): String = runCatching {
        val value = if (millis) ts else ts * 1000
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        sdf.format(Date(value))
    }.getOrDefault("时间戳超出范围")

    fun dateToTimestamp(date: String): String = runCatching {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val ms = sdf.parse(date)?.time ?: return "日期格式：yyyy-MM-dd HH:mm:ss"
        "$ms (毫秒) / ${ms / 1000} (秒)"
    }.getOrElse { "解析失败：${it.message}" }

    fun uuid(): String = UUID.randomUUID().toString()

    fun randomPassword(
        length: Int,
        upper: Boolean = true,
        lower: Boolean = true,
        digits: Boolean = true,
        symbols: Boolean = true
    ): String {
        val pool = buildString {
            if (upper) append("ABCDEFGHJKLMNPQRSTUVWXYZ")
            if (lower) append("abcdefghijkmnopqrstuvwxyz")
            if (digits) append("23456789")
            if (symbols) append("!@#$%^&*-_+=?")
        }
        if (pool.isEmpty()) return "请至少选择一种字符类型"
        val random = SecureRandom()
        return (0 until length.coerceIn(4, 128)).map { pool[random.nextInt(pool.length)] }.joinToString("")
    }

    /** 科学计算器：支持 + - * / % ^、括号、pi、e、sqrt、sin、cos、tan、ln、log、abs */
    fun calculate(expression: String): String {
        if (expression.isBlank()) return ""
        return runCatching {
            val result = Parser(expression.lowercase(Locale.ROOT).replace(" ", "")).parseExpression()
            if (abs(result) > 1e15 || result.isNaN() || result.isInfinite()) "结果超出范围"
            else if (result == result.toLong().toDouble()) result.toLong().toString()
            else "%.10g".format(Locale.US, result)
        }.getOrElse { "表达式错误：${it.message}" }
    }

    private class Parser(private val s: String) {
        private var pos = 0

        fun parseExpression(): Double {
            var value = parseTerm()
            while (pos < s.length && (s[pos] == '+' || s[pos] == '-')) {
                val op = s[pos++]
                val right = parseTerm()
                value = if (op == '+') value + right else value - right
            }
            return value
        }

        private fun parseTerm(): Double {
            var value = parsePower()
            while (pos < s.length && (s[pos] == '*' || s[pos] == '/' || s[pos] == '%')) {
                val op = s[pos++]
                val right = parsePower()
                value = when (op) {
                    '*' -> value * right
                    '/' -> value / right
                    else -> value % right
                }
            }
            return value
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            return if (pos < s.length && s[pos] == '^') {
                pos++
                base.pow(parsePower())
            } else base
        }

        private fun parseUnary(): Double {
            if (pos >= s.length) throw IllegalArgumentException("缺少操作数")
            return when (s[pos]) {
                '+' -> { pos++; parseUnary() }
                '-' -> { pos++; -parseUnary() }
                else -> parsePrimary()
            }
        }

        private fun parsePrimary(): Double {
            if (pos >= s.length) throw IllegalArgumentException("表达式不完整")
            val c = s[pos]
            if (c == '(') {
                pos++
                val v = parseExpression()
                if (pos >= s.length || s[pos] != ')') throw IllegalArgumentException("括号不匹配")
                pos++
                return v
            }
            // 函数名
            val nameStart = pos
            while (pos < s.length && s[pos] in 'a'..'z') pos++
            val fn = s.substring(nameStart, pos)
            if (fn.isNotEmpty()) {
                if (fn == "pi") return Math.PI
                if (fn == "e") return Math.E
                if (fn == "ans") return 0.0
                if (pos < s.length && s[pos] == '(') {
                    pos++
                    val arg = parseExpression()
                    if (pos >= s.length || s[pos] != ')') throw IllegalArgumentException("函数括号不匹配")
                    pos++
                    return when (fn) {
                        "sqrt" -> sqrt(arg)
                        "sin" -> sin(arg)
                        "cos" -> cos(arg)
                        "tan" -> kotlin.math.tan(arg)
                        "ln" -> log10(arg) / log10(Math.E)
                        "log" -> log10(arg)
                        "abs" -> abs(arg)
                        "exp" -> kotlin.math.exp(arg)
                        else -> throw IllegalArgumentException("未知函数 $fn")
                    }
                }
                throw IllegalArgumentException("未知标识 $fn")
            }
            val numStart = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
            if (pos == numStart) throw IllegalArgumentException("非法字符 '$c'")
            return s.substring(numStart, pos).toDouble()
        }
    }

    object Units {
        enum class Category(val label: String, val units: List<Pair<String, Double>>) {
            LENGTH("长度", listOf("米" to 1.0, "千米" to 1000.0, "厘米" to 0.01, "毫米" to 0.001, "英里" to 1609.344, "英尺" to 0.3048, "英寸" to 0.0254, "市里" to 500.0)),
            MASS("质量", listOf("千克" to 1.0, "克" to 0.001, "毫克" to 1e-6, "吨" to 1000.0, "斤" to 0.5, "两" to 0.05, "磅" to 0.45359237, "盎司" to 0.028349523)),
            DATA("数据", listOf("B" to 1.0, "KB" to 1024.0, "MB" to 1024.0.pow(2), "GB" to 1024.0.pow(3), "TB" to 1024.0.pow(4), "KiB" to 1024.0, "MiB" to 1024.0.pow(2))),
            AREA("面积", listOf("平方米" to 1.0, "平方千米" to 1e6, "公顷" to 1e4, "亩" to 666.6666667, "平方英尺" to 0.09290304)),
            TIME("时间", listOf("秒" to 1.0, "分钟" to 60.0, "小时" to 3600.0, "天" to 86400.0, "周" to 604800.0))
        }

        fun convert(value: Double, category: Category, from: String, to: String): Double? {
            if (category == Category.DATA && from == "B" && to == "B") return value
            val f = category.units.firstOrNull { it.first == from }?.second ?: return null
            val t = category.units.firstOrNull { it.first == to }?.second ?: return null
            return value * f / t
        }
    }

    fun livedDays(birthdayMillis: Long, now: Long = System.currentTimeMillis()): String {
        if (birthdayMillis > now) return "出生日期不能晚于当前时间"
        val diff = now - birthdayMillis
        val days = diff / 86_400_000L
        val years = days / 365
        val hours = (diff / 3_600_000L) % 24
        return "已存活 $days 天 · 约 $years 年 · 当天第 $hours 小时，共约 ${diff / 1000} 秒"
    }

    fun formatBytes(bytes: Long): String = when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "%.2f KB".format(bytes / 1024.0)
        bytes < 1024L * 1024 * 1024 -> "%.2f MB".format(bytes / (1024.0 * 1024))
        else -> "%.2f GB".format(bytes / (1024.0 * 1024 * 1024))
    }
}

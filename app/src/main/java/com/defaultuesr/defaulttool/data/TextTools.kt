package com.defaultuesr.defaulttool.data


import com.defaultuesr.defaulttool.i18n.Loc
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
    }.getOrElse { Loc.f("Base64 解码失败：%s", it.message ?: Loc.t("格式不正确")) }

    fun urlEncode(input: String): String = runCatching {
        URLEncoder.encode(input, "UTF-8")
    }.getOrDefault("")

    fun urlDecode(input: String): String = runCatching {
        URLDecoder.decode(input, "UTF-8")
    }.getOrElse { Loc.f("URL 解码失败：%s", it.message ?: Loc.t("格式不正确")) }

    fun hash(input: String, algorithm: String): String = runCatching {
        val md = MessageDigest.getInstance(algorithm)
        md.digest(input.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }.getOrDefault(Loc.f("不支持的算法：%s", algorithm))

    private fun aesKey(secret: String): ByteArray =
        MessageDigest.getInstance("SHA-256").digest(secret.toByteArray(Charsets.UTF_8))

    fun aesEncrypt(plain: String, secret: String): String = runCatching {
        val iv = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(aesKey(secret), "AES"), IvParameterSpec(iv))
        val enc = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        Base64.encodeToString(iv, Base64.NO_WRAP) + ":" + Base64.encodeToString(enc, Base64.NO_WRAP)
    }.getOrElse { Loc.f("AES 加密失败：%s", it.message ?: "") }

    fun aesDecrypt(cipherText: String, secret: String): String = runCatching {
        val parts = cipherText.trim().split(":")
        require(parts.size == 2) { Loc.t("密文格式应为 <IV>:<密文>") }
        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val data = Base64.decode(parts[1], Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(aesKey(secret), "AES"), IvParameterSpec(iv))
        String(cipher.doFinal(data), Charsets.UTF_8)
    }.getOrElse { Loc.f("AES 解密失败：%s", it.message ?: "") }

    fun formatJson(input: String, indent: Int = 2): String = runCatching {
        val trimmed = input.trim()
        val pretty = when {
            trimmed.startsWith("{") -> JSONObject(trimmed).toString(indent)
            trimmed.startsWith("[") -> JSONArray(trimmed).toString(indent)
            else -> return Loc.t("不是合法的 JSON 对象或数组")
        }
        pretty
    }.getOrElse { Loc.f("JSON 解析失败：%s", it.message ?: "") }

    fun compactJson(input: String): String = runCatching {
        val trimmed = input.trim()
        when {
            trimmed.startsWith("{") -> JSONObject(trimmed).toString()
            trimmed.startsWith("[") -> JSONArray(trimmed).toString()
            else -> Loc.t("不是合法的 JSON 对象或数组")
        }
    }.getOrElse { Loc.f("JSON 解析失败：%s", it.message ?: "") }

    fun timestampToDate(ts: Long, millis: Boolean = false): String = runCatching {
        val value = if (millis) ts else ts * 1000
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        sdf.format(Date(value))
    }.getOrDefault(Loc.t("时间戳超出范围"))

    fun dateToTimestamp(date: String): String = runCatching {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val ms = sdf.parse(date)?.time ?: return Loc.t("日期格式：yyyy-MM-dd HH:mm:ss")
        Loc.f("%d (毫秒) / %d (秒)", ms, ms / 1000)
    }.getOrElse { Loc.f("解析失败：%s", it.message ?: "") }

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
        if (pool.isEmpty()) return Loc.t("请至少选择一种字符类型")
        val random = SecureRandom()
        return (0 until length.coerceIn(4, 128)).map { pool[random.nextInt(pool.length)] }.joinToString("")
    }

    /** 科学计算器：支持 + - * / % ^、括号、pi、e、sqrt、sin、cos、tan、ln、log、abs */
    fun calculate(expression: String): String {
        if (expression.isBlank()) return ""
        return runCatching {
            val result = Parser(expression.lowercase(Locale.ROOT).replace(" ", "")).parseExpression()
            if (abs(result) > 1e15 || result.isNaN() || result.isInfinite()) Loc.t("结果超出范围")
            else if (result == result.toLong().toDouble()) result.toLong().toString()
            else "%.10g".format(Locale.US, result)
        }.getOrElse { Loc.f("表达式错误：%s", it.message ?: "") }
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
            if (pos >= s.length) throw IllegalArgumentException(Loc.t("缺少操作数"))
            return when (s[pos]) {
                '+' -> { pos++; parseUnary() }
                '-' -> { pos++; -parseUnary() }
                else -> parsePrimary()
            }
        }

        private fun parsePrimary(): Double {
            if (pos >= s.length) throw IllegalArgumentException(Loc.t("表达式不完整"))
            val c = s[pos]
            if (c == '(') {
                pos++
                val v = parseExpression()
                if (pos >= s.length || s[pos] != ')') throw IllegalArgumentException(Loc.t("括号不匹配"))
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
                    if (pos >= s.length || s[pos] != ')') throw IllegalArgumentException(Loc.t("函数括号不匹配"))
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
                        else -> throw IllegalArgumentException(Loc.f("未知函数 %s", fn))
                    }
                }
                throw IllegalArgumentException(Loc.f("未知标识 %s", fn))
            }
            val numStart = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
            if (pos == numStart) throw IllegalArgumentException(Loc.f("非法字符 '%s'", c))
            return s.substring(numStart, pos).toDouble()
        }
    }

    object Units {
        enum class Category(val label: String, val units: List<Pair<String, Double>>) {
            LENGTH(Loc.t("长度"), listOf(Loc.t("米") to 1.0, Loc.t("千米") to 1000.0, Loc.t("厘米") to 0.01, Loc.t("毫米") to 0.001, Loc.t("英里") to 1609.344, Loc.t("英尺") to 0.3048, Loc.t("英寸") to 0.0254, Loc.t("市里") to 500.0)),
            MASS(Loc.t("质量"), listOf(Loc.t("千克") to 1.0, Loc.t("克") to 0.001, Loc.t("毫克") to 1e-6, Loc.t("吨") to 1000.0, Loc.t("斤") to 0.5, Loc.t("两") to 0.05, Loc.t("磅") to 0.45359237, Loc.t("盎司") to 0.028349523)),
            DATA(Loc.t("数据"), listOf("B" to 1.0, "KB" to 1024.0, "MB" to 1024.0.pow(2), "GB" to 1024.0.pow(3), "TB" to 1024.0.pow(4), "KiB" to 1024.0, "MiB" to 1024.0.pow(2))),
            AREA(Loc.t("面积"), listOf(Loc.t("平方米") to 1.0, Loc.t("平方千米") to 1e6, Loc.t("公顷") to 1e4, Loc.t("亩") to 666.6666667, Loc.t("平方英尺") to 0.09290304)),
            TIME(Loc.t("时间"), listOf(Loc.t("秒") to 1.0, Loc.t("分钟") to 60.0, Loc.t("小时") to 3600.0, Loc.t("天") to 86400.0, Loc.t("周") to 604800.0))
        }

        fun convert(value: Double, category: Category, from: String, to: String): Double? {
            if (category == Category.DATA && from == "B" && to == "B") return value
            val f = category.units.firstOrNull { it.first == from }?.second ?: return null
            val t = category.units.firstOrNull { it.first == to }?.second ?: return null
            return value * f / t
        }
    }

    fun livedDays(birthdayMillis: Long, now: Long = System.currentTimeMillis()): String {
        if (birthdayMillis > now) return Loc.t("出生日期不能晚于当前时间")
        val diff = now - birthdayMillis
        val days = diff / 86_400_000L
        val years = days / 365
        val hours = (diff / 3_600_000L) % 24
        return Loc.f("已存活 %d 天 · 约 %d 年 · 当天第 %d 小时，共约 %d 秒", days, years, hours, diff / 1000)
    }

    object Radix {
        val baseNames = mapOf(2 to Loc.t("二进制"), 8 to Loc.t("八进制"), 10 to Loc.t("十进制"), 16 to Loc.t("十六进制"))

        /** 将整数在 2/8/10/16 进制间互转，返回各进制结果；输入非法返回 null */
        fun convert(value: String, fromBase: Int): Map<Int, String>? {
            val trimmed = value.trim()
            if (trimmed.isEmpty() || fromBase !in baseNames) return null
            val negative = trimmed.startsWith("-")
            val digits = if (negative) trimmed.substring(1) else trimmed
            val n = runCatching { java.math.BigInteger(digits, fromBase) }.getOrNull() ?: return null
            val sign = if (negative) "-" else ""
            return linkedMapOf(
                2 to sign + n.toString(2).uppercase(),
                8 to sign + n.toString(8),
                10 to sign + n.toString(10),
                16 to sign + n.toString(16).uppercase()
            )
        }
    }

    /** 计算 BMI 并按中国成人标准分类 */
    fun bmi(weightKg: Double, heightCm: Double): Pair<Double, String>? {
        if (weightKg <= 0.0 || heightCm <= 0.0) return null
        val m = heightCm / 100.0
        val v = weightKg / (m * m)
        val category = when {
            v < 18.5 -> Loc.t("偏瘦")
            v < 24.0 -> Loc.t("正常")
            v < 28.0 -> Loc.t("偏胖")
            else -> Loc.t("肥胖")
        }
        return v to category
    }

    fun formatBytes(bytes: Long): String = when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "%.2f KB".format(bytes / 1024.0)
        bytes < 1024L * 1024 * 1024 -> "%.2f MB".format(bytes / (1024.0 * 1024))
        else -> "%.2f GB".format(bytes / (1024.0 * 1024 * 1024))
    }
}

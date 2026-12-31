package com.defaultuesr.defaulttool.data


import com.defaultuesr.defaulttool.i18n.Loc
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FileTools {

    fun hash(file: File, algorithm: String = "MD5"): String = runCatching {
        val md = MessageDigest.getInstance(algorithm)
        FileInputStream(file).use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                md.update(buf, 0, read)
            }
        }
        md.digest().joinToString("") { "%02x".format(it) }
    }.getOrElse { Loc.f("计算失败：%s", it.message ?: "") }

    fun fileInfo(file: File): List<InfoRow> = listOf(
        InfoRow(Loc.t("名称"), file.name),
        InfoRow(Loc.t("路径"), file.absolutePath),
        InfoRow(Loc.t("大小"), TextTools.formatBytes(file.length())),
        InfoRow(Loc.t("类型"), if (file.isDirectory) Loc.t("文件夹") else file.extension.ifBlank { Loc.t("无扩展名") }),
        InfoRow(Loc.t("最后修改"), SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(file.lastModified()))),
        InfoRow(Loc.t("可读 / 可写"), "${file.canRead()} / ${file.canWrite()}")
    ) + if (file.isFile && file.length() <= 256L * 1024 * 1024) listOf(
        InfoRow("MD5", hash(file, "MD5")),
        InfoRow("SHA-256", hash(file, "SHA-256"))
    ) else emptyList()

    fun listDir(path: String): List<File> = runCatching {
        val dir = File(path)
        if (!dir.isDirectory) emptyList()
        else dir.listFiles()?.sortedWith(compareBy<File> { !it.isDirectory }.thenBy { it.name.lowercase(Locale.getDefault()) })
            ?: emptyList()
    }.getOrDefault(emptyList())

    fun topLargeFiles(root: File, limit: Int = 15, maxScan: Int = 4000): List<File> {
        val found = mutableListOf<File>()
        fun walk(dir: File, depth: Int) {
            if (depth > 5 || found.size > maxScan) return
            val children = dir.listFiles() ?: return
            for (child in children) {
                if (child.isDirectory) {
                    if (!child.name.startsWith(".")) walk(child, depth + 1)
                } else {
                    found.add(child)
                    if (found.size >= maxScan) return
                }
            }
        }
        runCatching { walk(root, 0) }
        return found.sortedByDescending { it.length() }.take(limit)
    }

    fun directorySize(dir: File, maxFiles: Int = 6000): Long {
        var total = 0L
        var count = 0
        fun walk(d: File, depth: Int) {
            if (depth > 5 || count >= maxFiles) return
            val children = d.listFiles() ?: return
            for (c in children) {
                count++
                if (c.isDirectory) walk(c, depth + 1) else total += c.length()
                if (count >= maxFiles) return
            }
        }
        runCatching { walk(dir, 0) }
        return total
    }

    /** 保存 Bitmap 到 Download/DefaultTool，返回可供分享的 Uri */
    fun saveBitmap(context: Context, bitmap: Bitmap, fileName: String): Uri? = runCatching {
        val displayName = fileName.replace(':', '_').replace('/', '_')
        val out: FileOutputStream
        val uri: Uri
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = android.content.ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/DefaultTool")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: return null
            out = FileOutputStream(context.contentResolver.openFileDescriptor(uri, "w")?.fileDescriptor)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.flush(); out.close()
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            context.contentResolver.update(uri, values, null, null)
        } else {
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "DefaultTool")
            dir.mkdirs()
            val file = File(dir, displayName)
            out = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.flush(); out.close()
            uri = Uri.fromFile(file)
        }
        uri
    }.getOrNull()

    fun shareFile(context: Context, uri: Uri, mime: String = "*/*") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, Loc.t("分享文件"))) }
    }

    fun shareText(context: Context, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, Loc.t("分享文本"))) }
    }
}

package com.tourisain.weijian.presentation.notebook

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import com.tourisain.weijian.R
import com.tourisain.weijian.util.paginateLines
import java.io.File

/**
 * 笔记分享：
 * 将笔记内容以「杂志报刊」样式真实呈现（暖纸底 + 衬线文字 + 暖赭分隔线），
 * 不附带任何软件品牌与修饰文字，只真实展现内容。支持图片 / PDF 两种格式。
 * 全部绘制基于 android.graphics，不依赖 Compose，可脱离组合直接调用。
 */
object NoteShareImage {

    // —— 图片便签尺寸 ——
    private const val W = 1080                 // 便签宽度
    private const val PAD = 72                 // 内边距
    private const val TITLE_SIZE = 62f
    private const val BODY_SIZE = 34f
    private const val MAX_BODY_LINES = 12

    // —— PDF（单位 pt）——
    /** 导出参数：纸型与内容密度 */
    data class PdfOptions(
        val paper: Paper = Paper.A4,
        val density: Density = Density.NORMAL
    )

    enum class Paper(val width: Int, val height: Int) {
        A4(595, 842),
        LETTER(612, 792)
    }

    enum class Density(val titleScale: Float, val bodyScale: Float, val lineSpacing: Float) {
        /** 紧凑：一页塞更多 */
        COMPACT(0.85f, 0.85f, 1.2f),

        /** 常规 */
        NORMAL(1f, 1f, 1.35f),

        /** 宽松：留白多、字大 */
        COMFORTABLE(1.15f, 1.15f, 1.5f)
    }

    private const val PDF_PAD = 48f

    private fun color(hex: Long) = android.graphics.Color.rgb(
        ((hex shr 16) and 0xFF).toInt(),
        ((hex shr 8) and 0xFF).toInt(),
        (hex and 0xFF).toInt()
    )

    private val BG = color(0xFFF4EFE6)         // 暖象牙
    private val CARD = color(0xFFEAE2D4)       // 柔米纸面
    private val NAVY = color(0xFF3A4657)       // 藏青
    private val INK = color(0xFF4A463F)        // 正文墨色
    private val OCHRE = color(0xFFB98B4E)      // 暖赭

    private fun serif(style: Int): Typeface =
        Typeface.create("serif", style)

    /** 渲染便签位图。返回 null 表示内容为空（无需分享）。 */
    fun render(
        context: Context,
        title: String,
        content: String
    ): Bitmap {
        val displayTitle = title.trim().ifEmpty {
            context.getString(R.string.untitled_note)
        }
        val body = content.trim().ifEmpty {
            context.getString(R.string.share_note_empty_body)
        }

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = serif(Typeface.BOLD)
            textSize = TITLE_SIZE
            color = NAVY
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = serif(Typeface.NORMAL)
            textSize = BODY_SIZE
            color = INK
            setLinearText(true)
        }

        val contentWidth = W - PAD * 2

        // 测量高度
        val titleLayout = StaticLayout.Builder
            .obtain(displayTitle, 0, displayTitle.length, titlePaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(2)
            .setEllipsize(android.text.TextUtils.TruncateAt.END)
            .build()
        val bodyLayout = StaticLayout.Builder
            .obtain(body, 0, body.length, bodyPaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, 1.22f)
            .setMaxLines(MAX_BODY_LINES)
            .setEllipsize(android.text.TextUtils.TruncateAt.END)
            .build()

        val titleTop = PAD.toFloat()
        val titleH = titleLayout.height.toFloat()
        val dividerTop = titleTop + titleH + 30f
        val bodyTop = dividerTop + 36f
        val bodyH = bodyLayout.height.toFloat()
        val height = (bodyTop + bodyH + PAD).toInt()

        val bitmap = Bitmap.createBitmap(W, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 暖纸底（无边框、无卡片装饰，只呈现真实内容）
        canvas.drawColor(BG)

        // 标题
        canvas.save()
        canvas.translate(PAD.toFloat(), titleTop)
        titleLayout.draw(canvas)
        canvas.restore()

        // 暖赭分隔线
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = OCHRE
            alpha = 90
            strokeWidth = 2f
        }
        canvas.drawLine(PAD.toFloat(), dividerTop, (W - PAD).toFloat(), dividerTop, linePaint)

        // 正文（墨色衬线，可截断）
        canvas.save()
        canvas.translate(PAD.toFloat(), bodyTop)
        bodyLayout.draw(canvas)
        canvas.restore()

        return bitmap
    }

    /** 渲染杂志报刊风 PDF（暖纸底 + 衬线文字），返回临时文件（cache/share）。 */
    fun renderPdf(
        context: Context,
        title: String,
        content: String,
        options: PdfOptions = PdfOptions()
    ): File? {
        val paper = options.paper
        val density = options.density
        val pdfW = paper.width
        val pdfH = paper.height
        val displayTitle = title.trim().ifEmpty {
            context.getString(R.string.untitled_note)
        }
        val body = content.trim().ifEmpty {
            context.getString(R.string.share_note_empty_body)
        }

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = serif(Typeface.BOLD)
            textSize = 30f * density.titleScale
            color = NAVY
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = serif(Typeface.NORMAL)
            textSize = 15f * density.bodyScale
            color = INK
            setLinearText(true)
        }

        val contentW = (pdfW - PDF_PAD * 2).toInt()

        val titleLayout = StaticLayout.Builder
            .obtain(displayTitle, 0, displayTitle.length, titlePaint, contentW)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(3)
            .setEllipsize(android.text.TextUtils.TruncateAt.END)
            .build()

        val titleTop = PDF_PAD
        val dividerTop = titleTop + titleLayout.height + 22f
        val bodyTop = dividerTop + 28f
        val lineH = bodyPaint.fontSpacing * density.lineSpacing

        // 全量正文排版（不设 maxLines/ellipsize）：长笔记按行切成多页，内容不丢
        val bodyLayout = StaticLayout.Builder
            .obtain(body, 0, body.length, bodyPaint, contentW)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, density.lineSpacing)
            .build()
        val firstCapacity = ((pdfH - bodyTop - PDF_PAD) / lineH).toInt()
        val laterCapacity = ((pdfH - PDF_PAD * 2) / lineH).toInt()
        val pages = paginateLines(bodyLayout.lineCount, firstCapacity, laterCapacity)
        if (pages.isEmpty()) return null

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = OCHRE
            alpha = 90
            strokeWidth = 1.5f
        }

        val doc = PdfDocument()
        pages.forEachIndexed { index, range ->
            val page = doc.startPage(PdfDocument.PageInfo.Builder(pdfW, pdfH, index + 1).create())
            val canvas = page.canvas
            canvas.drawColor(BG)

            var bodyTopOnPage = PDF_PAD
            if (index == 0) {
                // 标题与暖赭分隔线只出现在首页
                canvas.save()
                canvas.translate(PDF_PAD, titleTop)
                titleLayout.draw(canvas)
                canvas.restore()
                canvas.drawLine(PDF_PAD, dividerTop, pdfW - PDF_PAD, dividerTop, linePaint)
                bodyTopOnPage = bodyTop
            }

            // 按行边界切片重排：切点即原布局的行首，贪心换行与整篇一致
            val from = bodyLayout.getLineStart(range.first)
            val to = bodyLayout.getLineEnd(range.last)
            val slice = StaticLayout.Builder
                .obtain(body, from, to, bodyPaint, contentW)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, density.lineSpacing)
                .build()
            canvas.save()
            canvas.translate(PDF_PAD, bodyTopOnPage)
            slice.draw(canvas)
            canvas.restore()

            doc.finishPage(page)
        }

        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        val file = File(dir, "note_${System.currentTimeMillis()}.pdf")
        return runCatching {
            file.outputStream().use { out -> doc.writeTo(out) }
            doc.close()
            file
        }.getOrNull()?.also { Log.d("NoteShareImage", "pdf written: ${it.absolutePath}") }
    }

    /** 保存到系统相册（Pictures/微简）。无需存储权限（MediaStore）。 */
    fun saveToGallery(context: Context, bitmap: Bitmap) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "weijian_note_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/微简")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri: Uri? = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        if (uri == null) {
            Toast.makeText(context, context.getString(R.string.share_save_failed), Toast.LENGTH_SHORT).show()
            return
        }
        val ok = runCatching {
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
        }.isSuccess
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        Toast.makeText(
            context,
            if (ok) context.getString(R.string.share_saved_to_gallery) else context.getString(R.string.share_save_failed),
            Toast.LENGTH_SHORT
        ).show()
    }

    /** 保存 PDF 到下载目录（API 29+ 用 MediaStore Downloads；旧系统保存到应用专属目录）。 */
    fun savePdf(context: Context, file: File) {
        val ok = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            savePdfToDownloads(context, file)
        } else {
            val dir = File(context.getExternalFilesDir(null), "微简").apply { mkdirs() }
            val dest = File(dir, "weijian_note_${System.currentTimeMillis()}.pdf")
            runCatching {
                file.inputStream().use { input -> dest.outputStream().use { output -> input.copyTo(output) } }
            }.isSuccess
        }
        file.delete()
        Toast.makeText(
            context,
            if (ok) context.getString(R.string.share_saved_to_downloads) else context.getString(R.string.share_save_failed),
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun savePdfToDownloads(context: Context, file: File): Boolean {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, "weijian_note_${System.currentTimeMillis()}.pdf")
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/微简")
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return false
        val ok = runCatching {
            resolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } }
        }.isSuccess
        values.clear()
        values.put(MediaStore.Downloads.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        return ok
    }

    /** 分享到社交软件（FileProvider + ACTION_SEND）。 */
    fun share(context: Context, bitmap: Bitmap) {
        val file = writeTemp(context, bitmap) ?: run {
            Toast.makeText(context, context.getString(R.string.share_failed), Toast.LENGTH_SHORT).show()
            return
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, context.getString(R.string.share_note))
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        runCatching { context.startActivity(chooser) }
            .onFailure { Toast.makeText(context, context.getString(R.string.share_failed), Toast.LENGTH_SHORT).show() }
    }

    /** 分享 PDF（FileProvider + ACTION_SEND）。 */
    fun sharePdf(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, context.getString(R.string.share_note))
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        runCatching { context.startActivity(chooser) }
            .onFailure { Toast.makeText(context, context.getString(R.string.share_failed), Toast.LENGTH_SHORT).show() }
    }

    /**
     * 分享纯文本 / Markdown 文本。
     *
     * 纯文本不需要 FileProvider：直接 EXTRA_TEXT 丢给目标 App 即可。
     * Markdown 要带自己的 MIME（text/markdown），否则收件 App 只能当纯文本渲染。
     */
    fun shareText(context: Context, text: String, asMarkdown: Boolean, title: String = "") {
        if (text.isBlank()) {
            Toast.makeText(context, context.getString(R.string.share_failed), Toast.LENGTH_SHORT).show()
            return
        }
        val send = Intent(Intent.ACTION_SEND).apply {
            type = if (asMarkdown) "text/markdown" else "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title.ifBlank { context.getString(R.string.app_name) })
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(send, context.getString(R.string.share_note))
        runCatching { context.startActivity(chooser) }
            .onFailure { Toast.makeText(context, context.getString(R.string.share_failed), Toast.LENGTH_SHORT).show() }
    }

    private fun writeTemp(context: Context, bitmap: Bitmap): File? {
        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        val file = File(dir, "note_${System.currentTimeMillis()}.png")
        return runCatching {
            file.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            file
        }.getOrNull()?.also { Log.d("NoteShareImage", "temp written: ${it.absolutePath}") }
    }
}

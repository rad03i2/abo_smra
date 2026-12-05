package com.abosmra.app.share

import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.res.ResourcesCompat
import com.abosmra.app.R
import com.abosmra.app.domain.AppState
import com.abosmra.app.domain.LedgerEntry
import com.abosmra.app.domain.customerLedger
import com.abosmra.app.domain.fmt
import com.abosmra.app.domain.fmtDate
import com.abosmra.app.domain.isSettled
import com.abosmra.app.domain.money
import com.abosmra.app.domain.signed
import com.abosmra.app.ui.LedgerText
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs

/** سطر في كشف الحساب المصوَّر. [dir] = +1 دين يزيد، −1 تسديد، 0 بدون أثر */
class StatementRow(val title: String, val detail: String, val amount: String, val balance: String, val dir: Int)

/** كل ما يلزم لرسم كشف حساب زبون (صورة أو PDF) أو مشاركته كنص */
data class StatementData(
    val customerName: String,
    val subtitle: String,
    val dateText: String,
    val balanceLabel: String,
    val balanceText: String,
    /** true = دين على الزبون (يُلوَّن بالأحمر) */
    val isDebt: Boolean,
    val rows: List<StatementRow>,
    val hiddenCount: Int,
    val fileBase: String,
    val plainText: String,
)

object Statements {

    /** عدد العمليات في الصورة والـ PDF (الأحدث أولًا). الباقي يُذكر بسطر واحد */
    const val MAX_ROWS = 60

    fun build(res: Resources, state: AppState, customerId: Long, now: Long = System.currentTimeMillis()): StatementData? {
        val s = state.customer(customerId) ?: return null
        val cur = state.settings.currency
        val ledger = customerLedger(
            s.customer,
            state.sales.filter { it.customerId == customerId },
            state.payments.filter { it.customerId == customerId },
        )
        val shown = ledger.take(MAX_ROWS)
        val rows = shown.map { e -> row(res, e, cur) }

        val settled = isSettled(s.debt)
        val balanceLabel = res.getString(
            when {
                settled -> R.string.balance_account
                s.debt > 0 -> R.string.balance_debt
                else -> R.string.balance_credit
            }
        )
        val balanceText = if (settled) res.getString(R.string.balance_settled) else money(abs(s.debt), cur)
        val subtitle = listOf(s.customer.area, s.customer.phone).filter { it.isNotBlank() }.joinToString(" •\u00A0")

        return StatementData(
            customerName = s.customer.name,
            subtitle = subtitle,
            dateText = fmtDate(now),
            balanceLabel = balanceLabel,
            balanceText = balanceText,
            isDebt = s.debt > 0.5,
            rows = rows,
            hiddenCount = (ledger.size - shown.size).coerceAtLeast(0),
            fileBase = safeName(res.getString(R.string.statement_header) + "-" + s.customer.name),
            plainText = text(res, s.customer.name, s.debt, ledger, cur, now),
        )
    }

    private fun row(res: Resources, e: LedgerEntry, cur: String): StatementRow {
        val up = e.delta > 0.5
        val down = e.delta < -0.5
        return StatementRow(
            title = LedgerText.title(res, e, cur),
            detail = fmtDate(e.date),
            amount = if (up || down) signed(e.delta) else "0",
            balance = res.getString(R.string.ledger_balance, e.balance.fmt()),
            dir = if (up) 1 else if (down) -1 else 0,
        )
    }

    /** نسخة نصية (واتساب/رسالة): آخر 10 عمليات */
    private fun text(res: Resources, name: String, debt: Double, ledger: List<LedgerEntry>, cur: String, now: Long): String {
        val sb = StringBuilder()
        sb.appendLine(res.getString(R.string.statement_title, name))
        sb.appendLine(res.getString(R.string.statement_date, fmtDate(now)))
        sb.appendLine()
        when {
            isSettled(debt) -> sb.appendLine(res.getString(R.string.statement_settled))
            debt > 0 -> sb.appendLine(res.getString(R.string.statement_debt, money(debt, cur)))
            else -> sb.appendLine(res.getString(R.string.statement_credit, money(abs(debt), cur)))
        }
        sb.appendLine()
        sb.appendLine(res.getString(R.string.statement_recent))
        ledger.take(10).forEach {
            sb.appendLine("• ${fmtDate(it.date)}: ${LedgerText.title(res, it, cur)} (${signed(it.delta)})")
        }
        sb.appendLine()
        sb.append(res.getString(R.string.statement_footer))
        return sb.toString()
    }

    /** اسم ملف آمن (يحتفظ بالحروف العربية والأرقام) */
    fun safeName(raw: String): String {
        val cleaned = raw.trim().map { if (it.isLetterOrDigit() || it == '-') it else '_' }.joinToString("")
            .replace(Regex("_+"), "_").trim('_')
        return cleaned.take(60).ifBlank { "statement" }
    }
}

/** يرسم الكشف على Canvas (صورة PNG أو صفحات PDF) بخط التطبيق وباتجاه عربي صحيح */
object StatementRenderer {

    private const val W = 1240f          // عرض التصميم (A4 بدقة 150)
    private const val PAGE_H = 1754f
    private const val M = 64f            // الهامش
    private const val ROW_H = 104f

    private val NAVY = Color.parseColor("#0A2A5E")
    private val FLAME = Color.parseColor("#F26A1B")
    private val INK = Color.parseColor("#10213F")
    private val GRAY = Color.parseColor("#5B6B86")
    private val LINE = Color.parseColor("#DCE3EE")
    private val BAND = Color.parseColor("#EEF2F8")
    private val RED = Color.parseColor("#C62828")
    private val GREEN = Color.parseColor("#1B7F46")
    private val RED_SOFT = Color.parseColor("#FDECEA")
    private val GREEN_SOFT = Color.parseColor("#E7F5EC")

    private class Kit(private val ctx: Context) {
        val res: Resources = ctx.resources
        private fun font(id: Int): Typeface = ResourcesCompat.getFont(ctx, id) ?: Typeface.DEFAULT
        val regular = font(R.font.ibm_plex_sans_arabic_regular)
        val medium = font(R.font.ibm_plex_sans_arabic_medium)
        val bold = font(R.font.ibm_plex_sans_arabic_bold)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)

        fun paint(size: Float, color: Int, tf: Typeface) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size; this.color = color; typeface = tf
        }

        fun rect(c: Canvas, l: Float, t: Float, r: Float, b: Float, color: Int, radius: Float = 0f) {
            fill.color = color
            if (radius > 0f) c.drawRoundRect(RectF(l, t, r, b), radius, radius, fill) else c.drawRect(l, t, r, b, fill)
        }

        /** نص داخل صندوق [left, left+width]؛ في الاتجاه العربي «normal» = محاذاة لليمين */
        fun text(
            c: Canvas, s: String, p: TextPaint, left: Float, top: Float, width: Float,
            alignRight: Boolean = true, maxLines: Int = 1,
        ): Float {
            if (s.isEmpty()) return 0f
            val layout = StaticLayout.Builder.obtain(s, 0, s.length, p, width.toInt())
                .setAlignment(if (alignRight) Layout.Alignment.ALIGN_NORMAL else Layout.Alignment.ALIGN_OPPOSITE)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setMaxLines(maxLines)
                .setEllipsize(TextUtils.TruncateAt.END)
                .build()
            c.save()
            c.translate(left, top)
            layout.draw(c)
            c.restore()
            return layout.height.toFloat()
        }
    }

    // ---------------------------------------------------------------- مقاطع الصفحة

    private fun Kit.fullHeader(c: Canvas, d: StatementData): Float {
        rect(c, 0f, 0f, W, 190f, NAVY)
        rect(c, 0f, 190f, W, 198f, FLAME)
        text(c, res.getString(R.string.app_name), paint(62f, Color.WHITE, bold), M, 52f, W - 2 * M)
        text(c, res.getString(R.string.statement_header), paint(40f, Color.parseColor("#C9D6EE"), medium), M, 70f, W - 2 * M, alignRight = false)

        var y = 250f
        y += text(c, d.customerName, paint(60f, INK, bold), M, y, W - 2 * M - 360f) + 8f
        if (d.subtitle.isNotBlank()) y += text(c, d.subtitle, paint(32f, GRAY, regular), M, y, W - 2 * M) + 6f
        // التاريخ يسار الاسم
        text(c, d.dateText, paint(30f, GRAY, regular), M, 262f, 340f, alignRight = false)
        y += 22f

        // بطاقة الرصيد
        val soft = if (d.isDebt) RED_SOFT else GREEN_SOFT
        val tone = if (d.isDebt) RED else GREEN
        rect(c, M, y, W - M, y + 176f, soft, 28f)
        text(c, d.balanceLabel, paint(34f, GRAY, medium), M + 40f, y + 26f, W - 2 * M - 80f)
        text(c, d.balanceText, paint(78f, tone, bold), M + 40f, y + 72f, W - 2 * M - 80f)
        return y + 176f + 40f
    }

    private fun Kit.miniHeader(c: Canvas, d: StatementData): Float {
        rect(c, 0f, 0f, W, 104f, NAVY)
        rect(c, 0f, 104f, W, 110f, FLAME)
        text(c, res.getString(R.string.app_name), paint(46f, Color.WHITE, bold), M, 26f, W - 2 * M)
        text(c, d.customerName, paint(36f, Color.parseColor("#C9D6EE"), medium), M, 34f, W / 2f - M, alignRight = false)
        return 150f
    }

    private fun Kit.tableHeader(c: Canvas, y: Float): Float {
        rect(c, M, y, W - M, y + 64f, BAND, 16f)
        val p = paint(28f, GRAY, medium)
        text(c, res.getString(R.string.statement_col_op), p, M + 24f, y + 15f, 600f)
        text(c, res.getString(R.string.statement_col_amount), p, M + 24f, y + 15f, W - 2 * M - 48f, alignRight = false)
        return y + 64f + 8f
    }

    private fun Kit.drawRow(c: Canvas, y: Float, r: StatementRow) {
        val tone = when (r.dir) {
            1 -> RED
            -1 -> GREEN
            else -> GRAY
        }
        val innerW = W - 2 * M - 48f
        text(c, r.title, paint(34f, INK, bold), M + 24f, y + 10f, innerW * 0.62f)
        text(c, r.detail, paint(27f, GRAY, regular), M + 24f, y + 58f, innerW * 0.62f)
        text(c, r.amount, paint(36f, tone, bold), M + 24f, y + 10f, innerW, alignRight = false)
        text(c, r.balance, paint(27f, GRAY, regular), M + 24f, y + 58f, innerW, alignRight = false)
        rect(c, M, y + ROW_H - 2f, W - M, y + ROW_H, LINE)
    }

    private fun Kit.moreRows(c: Canvas, y: Float, d: StatementData): Float {
        if (d.hiddenCount <= 0) return y
        text(c, res.getString(R.string.statement_more_rows, d.hiddenCount.fmt()), paint(28f, GRAY, regular), M, y + 12f, W - 2 * M)
        return y + 64f
    }

    private fun Kit.footer(c: Canvas, pageH: Float, page: Int, pages: Int) {
        val p = paint(26f, GRAY, regular)
        text(c, res.getString(R.string.statement_footer), p, M, pageH - 70f, W - 2 * M)
        if (pages > 1) {
            text(c, res.getString(R.string.statement_page, page.fmt(), pages.fmt()), p, M, pageH - 70f, W - 2 * M, alignRight = false)
        }
    }

    // ---------------------------------------------------------------- صورة PNG

    /** عدد العمليات في الصورة (الأحدث أولًا)؛ الـ PDF يتّسع لأكثر لأنه يُقسَّم على صفحات */
    const val IMAGE_ROWS = 25

    /** [scale] أقل من 1 لمعاينة صغيرة داخل التطبيق دون استهلاك ذاكرة كبيرة */
    fun renderBitmap(ctx: Context, source: StatementData, scale: Float = 1f): Bitmap {
        val kit = Kit(ctx)
        val shown = source.rows.take(IMAGE_ROWS)
        val d = source.copy(rows = shown, hiddenCount = source.hiddenCount + (source.rows.size - shown.size))
        val rowsH = d.rows.size * ROW_H
        val moreH = if (d.hiddenCount > 0) 64f else 0f
        val headerH = 250f + (if (d.subtitle.isNotBlank()) 52f else 0f) + 70f + 176f + 40f
        val height = headerH + 72f + rowsH + moreH + 130f
        val bmp = Bitmap.createBitmap((W * scale).toInt(), (height * scale).toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.WHITE)
        c.scale(scale, scale)
        var y = kit.fullHeader(c, d)
        y = kit.tableHeader(c, y)
        d.rows.forEach { kit.drawRow(c, y, it); y += ROW_H }
        kit.moreRows(c, y, d)
        kit.footer(c, height, 1, 1)
        return bmp
    }

    fun writePng(ctx: Context, d: StatementData): File {
        val bmp = renderBitmap(ctx, d)
        val file = File(shareDir(ctx), d.fileBase + ".png")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bmp.recycle()
        return file
    }

    // ---------------------------------------------------------------- PDF (A4، يقسّم العمليات على صفحات)

    fun writePdf(ctx: Context, d: StatementData): File {
        val kit = Kit(ctx)
        val firstCap = 9
        val nextCap = 13
        val pages = if (d.rows.size <= firstCap) 1 else 1 + ((d.rows.size - firstCap) + nextCap - 1) / nextCap
        val doc = PdfDocument()
        val scale = 595f / W
        var index = 0
        for (page in 1..pages) {
            val info = PdfDocument.PageInfo.Builder(595, 842, page).create()
            val p = doc.startPage(info)
            val c = p.canvas
            c.scale(scale, scale)
            c.drawColor(Color.WHITE)
            var y = if (page == 1) kit.fullHeader(c, d) else kit.miniHeader(c, d)
            y = kit.tableHeader(c, y)
            val cap = if (page == 1) firstCap else nextCap
            val end = (index + cap).coerceAtMost(d.rows.size)
            while (index < end) { kit.drawRow(c, y, d.rows[index]); y += ROW_H; index++ }
            if (page == pages) kit.moreRows(c, y, d)
            kit.footer(c, PAGE_H, page, pages)
            doc.finishPage(p)
        }
        val file = File(shareDir(ctx), d.fileBase + ".pdf")
        try {
            FileOutputStream(file).use { doc.writeTo(it) }
        } finally {
            doc.close()
        }
        return file
    }

    /** مجلد مؤقت داخل ذاكرة التخزين المؤقت للتطبيق (يُنظَّف بين الحين والآخر) */
    fun shareDir(ctx: Context): File {
        val dir = File(ctx.cacheDir, "shared")
        dir.mkdirs()
        // لا نحتفظ بكشوفات قديمة
        dir.listFiles()?.filter { System.currentTimeMillis() - it.lastModified() > 24L * 60 * 60 * 1000 }?.forEach { it.delete() }
        return dir
    }
}

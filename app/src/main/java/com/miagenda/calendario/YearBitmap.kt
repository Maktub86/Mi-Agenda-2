package com.miagenda.calendario

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import java.time.LocalDate
import java.time.YearMonth

// Dibuja un mes pequeño (solo colores de día completo) para la vista de año del widget.
object YearBitmap {
    private const val W = 260
    private const val H = 234

    fun draw(
        month: YearMonth,
        marks: Map<String, List<Int>>,
        labels: Map<Int, Label>,
        today: LocalDate,
        theme: AppTheme
    ): Bitmap {
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.typeface = Typeface.DEFAULT_BOLD
        p.textAlign = Paint.Align.CENTER
        p.color = theme.title
        p.textSize = 26f
        canvas.drawText(monthName(month), W / 2f, 27f, p)

        val left0 = 4f
        val top0 = 38f
        val cw = (W - 8f) / 7f
        val ch = (H - top0 - 4f) / 6f
        p.textSize = 15f

        for (i in 0 until 42) {
            val date = dayForCell(month, i) ?: continue
            val col = i % 7
            val row = i / 7
            val l = left0 + col * cw
            val t = top0 + row * ch
            val fulls = fullDayLabelsFor(date, marks, labels)
            val isToday = date == today
            val bg = if (fulls.isNotEmpty()) fulls[0].color
            else if (isToday) theme.today
            else theme.cell

            val rect = RectF(l + 1.5f, t + 1.5f, l + cw - 1.5f, t + ch - 1.5f)
            p.style = Paint.Style.FILL
            p.color = bg
            canvas.drawRoundRect(rect, 6f, 6f, p)

            if (fulls.size > 1) {
                p.color = fulls[1].color
                canvas.drawRoundRect(RectF(rect.left, rect.bottom - 7f, rect.right, rect.bottom), 3f, 3f, p)
            }

            if (isToday) {
                p.style = Paint.Style.STROKE
                p.strokeWidth = 3f
                p.color = theme.pill
                canvas.drawRoundRect(rect, 6f, 6f, p)
                p.style = Paint.Style.FILL
            }

            p.color = if (fulls.isNotEmpty()) textColorFor(bg)
            else if (isToday) theme.todayText
            else theme.cellText
            canvas.drawText(date.dayOfMonth.toString(), l + cw / 2f, t + ch / 2f + 5f, p)
        }
        return bmp
    }
}

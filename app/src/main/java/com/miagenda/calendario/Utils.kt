package com.miagenda.calendario

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.drawable.GradientDrawable
import android.media.ExifInterface
import android.net.Uri
import android.view.ViewGroup
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

val ES: Locale = Locale.forLanguageTag("es-ES")

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

// Fondo con el degradado del estilo (para las pantallas de la app)
fun bgDrawable(t: AppTheme, radiusPx: Float): GradientDrawable {
    val d = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(t.bgStart, t.bgEnd))
    d.cornerRadius = radiusPx
    return d
}

// Color de texto secundario sobre el color de casilla del estilo
fun subColor(t: AppTheme): Int =
    Color.argb(0x99, Color.red(t.cellText), Color.green(t.cellText), Color.blue(t.cellText))

fun rounded(color: Int, radiusPx: Float): GradientDrawable {
    val d = GradientDrawable()
    d.setColor(color)
    d.cornerRadius = radiusPx
    return d
}

// Negro o blanco según lo claro que sea el fondo
fun textColorFor(bg: Int): Int {
    val lum = (0.299 * Color.red(bg) + 0.587 * Color.green(bg) + 0.114 * Color.blue(bg)) / 255.0
    return if (lum > 0.6) Color.BLACK else Color.WHITE
}

fun monthName(m: YearMonth): String {
    val name = m.month.getDisplayName(TextStyle.FULL, ES)
    return name.replaceFirstChar { it.uppercase() }
}

fun monthTitle(m: YearMonth): String = monthName(m) + " " + m.year

fun dayTitle(d: LocalDate): String {
    val dow = d.dayOfWeek.getDisplayName(TextStyle.FULL, ES)
    val mon = d.month.getDisplayName(TextStyle.FULL, ES)
    return dow.replaceFirstChar { it.uppercase() } + ", " + d.dayOfMonth + " de " + mon + " de " + d.year
}

// Casilla 0..41 de la cuadrícula (semana empieza en lunes). Devuelve null si está vacía.
fun dayForCell(month: YearMonth, i: Int): LocalDate? {
    val startCol = month.atDay(1).dayOfWeek.value - 1
    val d = i - startCol + 1
    return if (d in 1..month.lengthOfMonth()) month.atDay(d) else null
}

// Miniatura de una foto enlazada (por su dirección). Devuelve null si ya no se puede leer.
fun loadThumb(c: Context, uriStr: String, targetPx: Int): Bitmap? {
    try {
        val uri = Uri.parse(uriStr)
        val bounds = BitmapFactory.Options()
        bounds.inJustDecodeBounds = true
        c.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= targetPx && bounds.outHeight / (sample * 2) >= targetPx) {
            sample *= 2
        }
        val opts = BitmapFactory.Options()
        opts.inSampleSize = sample
        var decoded: Bitmap? = null
        c.contentResolver.openInputStream(uri)?.use { decoded = BitmapFactory.decodeStream(it, null, opts) }
        val b = decoded ?: return null
        var degrees = 0
        try {
            c.contentResolver.openInputStream(uri)?.use {
                val exif = ExifInterface(it)
                val o = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
                degrees = when (o) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270
                    else -> 0
                }
            }
        } catch (e: Exception) {
            // sin datos de giro
        }
        if (degrees == 0) return b
        val m = Matrix()
        m.postRotate(degrees.toFloat())
        return Bitmap.createBitmap(b, 0, 0, b.width, b.height, m, true)
    } catch (e: Exception) {
        return null
    }
}

// Iconos que salen junto al número del día (máximo 2): etiqueta de la nota, foto, día completo.
fun iconsFor(fulls: List<Label>, notes: List<Note>, labels: Map<Int, Label>): String {
    val list = ArrayList<String>()
    if (notes.isNotEmpty()) {
        val nl = labels[notes[0].category]
        if (nl != null && nl.icon.isNotEmpty()) list.add(nl.icon)
    }
    if (notes.any { it.photo.isNotEmpty() }) list.add("📷")
    if (fulls.isNotEmpty() && fulls[0].icon.isNotEmpty()) list.add(fulls[0].icon)
    return list.take(2).joinToString("")
}

// Etiquetas de "día completo" de un día: primero las que has marcado tú, luego el festivo (si lo hay).
fun fullDayLabelsFor(
    date: LocalDate,
    marks: Map<String, List<Int>>,
    labels: Map<Int, Label>
): List<Label> {
    val res = ArrayList<Label>()
    val ids = marks[date.toString()]
    if (ids != null) {
        for (id in ids) {
            val l = labels[id]
            if (l != null && l.fullDay) res.add(l)
        }
    }
    val h = Holidays.get(date)
    if (h != null) {
        val l = labels[if (h.local) LabelStore.ID_LOCAL else LabelStore.ID_NATIONAL]
        if (l != null) res.add(l)
    }
    return res
}

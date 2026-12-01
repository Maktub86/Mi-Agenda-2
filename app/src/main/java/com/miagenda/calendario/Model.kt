package com.miagenda.calendario

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.YearMonth

data class Label(
    val id: Int,
    val name: String,
    val color: Int,
    val icon: String,
    val fullDay: Boolean
)

object LabelStore {
    const val ID_NATIONAL = 7
    const val ID_LOCAL = 8
    private const val KEY = "labels"

    private fun prefs(c: Context) = c.getSharedPreferences("agenda", Context.MODE_PRIVATE)

    private fun defaults(): List<Label> = listOf(
        Label(0, "Familia", 0xFF2979FF.toInt(), "🏠", false),
        Label(1, "Teniente", 0xFF2E9E4F.toInt(), "⭐", false),
        Label(2, "Pauta", 0xFFEC4899.toInt(), "📋", false),
        Label(3, "Urgente", 0xFFE53935.toInt(), "❗", false),
        Label(4, "Plantilla", 0xFFFBC02D.toInt(), "👥", false),
        Label(5, "Vacaciones", 0xFF26A69A.toInt(), "🌴", true),
        Label(6, "Asuntos propios", 0xFFAB47BC.toInt(), "👤", true),
        Label(7, "Festivo nacional", 0xFFEF5350.toInt(), "🎉", true),
        Label(8, "Festivo local", 0xFFFF9800.toInt(), "🔔", true),
        Label(9, "Vac. Navidad", 0xFF66BB6A.toInt(), "🎄", true),
        Label(10, "Vac. Semana Santa", 0xFF7E57C2.toInt(), "🙏", true)
    )

    fun unknown(id: Int): Label = Label(id, "(sin etiqueta)", 0xFF9E9E9E.toInt(), "", false)

    fun all(c: Context): List<Label> {
        val raw = prefs(c).getString(KEY, null)
        if (raw == null) {
            val d = defaults()
            save(c, d)
            return d
        }
        val list = ArrayList<Label>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    Label(
                        o.getInt("id"),
                        o.getString("name"),
                        o.getInt("color"),
                        o.optString("icon", ""),
                        o.optBoolean("full", false)
                    )
                )
            }
        } catch (e: Exception) {
            return defaults()
        }
        return list
    }

    private fun save(c: Context, labels: List<Label>) {
        val arr = JSONArray()
        for (l in labels) {
            val o = JSONObject()
            o.put("id", l.id)
            o.put("name", l.name)
            o.put("color", l.color)
            o.put("icon", l.icon)
            o.put("full", l.fullDay)
            arr.put(o)
        }
        prefs(c).edit().putString(KEY, arr.toString()).apply()
    }

    fun map(c: Context): Map<Int, Label> = all(c).associateBy { it.id }

    fun add(c: Context, name: String, color: Int, icon: String, fullDay: Boolean) {
        val list = all(c).toMutableList()
        var nextId = 11
        for (l in list) {
            if (l.id >= nextId) nextId = l.id + 1
        }
        list.add(Label(nextId, name, color, icon, fullDay))
        save(c, list)
    }

    fun update(c: Context, label: Label) {
        save(c, all(c).map { if (it.id == label.id) label else it })
    }

    fun delete(c: Context, id: Int) {
        save(c, all(c).filter { it.id != id })
        NoteStore.removeMarksOfLabel(c, id)
    }
}

data class Note(
    val id: Long,
    val date: String,
    val category: Int,
    val text: String,
    val repeat: Boolean,
    val photo: String = ""
) {
    val start: LocalDate = try {
        LocalDate.parse(date)
    } catch (e: Exception) {
        LocalDate.of(1970, 1, 1)
    }

    // ¿Aparece esta nota en el día d? Si se repite, sale el mismo día de cada mes
    // (si el mes no tiene ese día, sale el último día del mes).
    fun occursOn(d: LocalDate): Boolean {
        if (!repeat) return start == d
        if (d.isBefore(start)) return false
        return d.dayOfMonth == minOf(start.dayOfMonth, d.lengthOfMonth())
    }
}

object NoteStore {
    private const val PREFS = "agenda"
    private const val KEY_NOTES = "notes"
    private const val KEY_MARKS = "marks"
    private const val KEY_OFFSET = "offset"
    private const val KEY_YEAR_MODE = "yearMode"
    private const val KEY_YEAR = "year"

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // ---------- Notas ----------
    fun all(c: Context): List<Note> {
        val raw = prefs(c).getString(KEY_NOTES, "[]") ?: "[]"
        val list = ArrayList<Note>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    Note(
                        o.getLong("id"),
                        o.getString("date"),
                        o.getInt("cat"),
                        o.getString("text"),
                        o.optBoolean("rep", false),
                        o.optString("photo", "")
                    )
                )
            }
        } catch (e: Exception) {
            // si algo estuviera corrupto, se ignora
        }
        return list
    }

    private fun save(c: Context, notes: List<Note>) {
        val arr = JSONArray()
        for (n in notes) {
            val o = JSONObject()
            o.put("id", n.id)
            o.put("date", n.date)
            o.put("cat", n.category)
            o.put("text", n.text)
            o.put("rep", n.repeat)
            o.put("photo", n.photo)
            arr.put(o)
        }
        prefs(c).edit().putString(KEY_NOTES, arr.toString()).apply()
    }

    fun notesFor(c: Context, d: LocalDate): List<Note> = all(c).filter { it.occursOn(d) }

    fun add(c: Context, date: String, category: Int, text: String, repeat: Boolean, photo: String) {
        val list = all(c).toMutableList()
        list.add(Note(System.currentTimeMillis(), date, category, text, repeat, photo))
        save(c, list)
    }

    fun update(c: Context, id: Long, category: Int, text: String, repeat: Boolean, photo: String) {
        val list = all(c).map {
            if (it.id == id) Note(it.id, it.date, category, text, repeat, photo) else it
        }
        save(c, list)
    }

    fun delete(c: Context, id: Long) {
        save(c, all(c).filter { it.id != id })
    }

    // ---------- Días completos (vacaciones, asuntos propios...) ----------
    private fun readMarks(c: Context): MutableSet<String> {
        val set = LinkedHashSet<String>()
        try {
            val arr = JSONArray(prefs(c).getString(KEY_MARKS, "[]") ?: "[]")
            for (i in 0 until arr.length()) {
                set.add(arr.getString(i))
            }
        } catch (e: Exception) {
            // se ignora
        }
        return set
    }

    private fun writeMarks(c: Context, set: Set<String>) {
        val arr = JSONArray()
        for (s in set) arr.put(s)
        prefs(c).edit().putString(KEY_MARKS, arr.toString()).apply()
    }

    fun marksByDate(c: Context): Map<String, List<Int>> {
        val res = HashMap<String, MutableList<Int>>()
        for (s in readMarks(c)) {
            val p = s.split("|")
            if (p.size != 2) continue
            val id = p[1].toIntOrNull() ?: continue
            res.getOrPut(p[0]) { ArrayList() }.add(id)
        }
        return res
    }

    fun marksFor(c: Context, d: LocalDate): List<Int> = marksByDate(c)[d.toString()] ?: emptyList()

    fun setMarkRange(c: Context, from: LocalDate, to: LocalDate, labelId: Int, on: Boolean) {
        val set = readMarks(c)
        var d = from
        var n = 0
        while (!d.isAfter(to) && n < 400) {
            val key = d.toString() + "|" + labelId
            if (on) set.add(key) else set.remove(key)
            d = d.plusDays(1)
            n++
        }
        writeMarks(c, set)
    }

    fun removeMarksOfLabel(c: Context, labelId: Int) {
        val set = readMarks(c)
        val suffix = "|" + labelId
        val keep = LinkedHashSet<String>()
        for (s in set) {
            if (!s.endsWith(suffix)) keep.add(s)
        }
        writeMarks(c, keep)
    }

    // ---------- Estado del widget ----------
    fun getOffset(c: Context): Int = prefs(c).getInt(KEY_OFFSET, 0)

    fun setOffset(c: Context, value: Int) {
        prefs(c).edit().putInt(KEY_OFFSET, value).apply()
    }

    fun isYearMode(c: Context): Boolean = prefs(c).getBoolean(KEY_YEAR_MODE, false)

    fun setYearMode(c: Context, value: Boolean) {
        prefs(c).edit().putBoolean(KEY_YEAR_MODE, value).apply()
    }

    fun getYear(c: Context): Int = prefs(c).getInt(KEY_YEAR, YearMonth.now().year)

    fun setYear(c: Context, value: Int) {
        prefs(c).edit().putInt(KEY_YEAR, value).apply()
    }
}

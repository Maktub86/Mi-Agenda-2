package com.miagenda.calendario

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.time.LocalDate

class DayActivity : Activity() {

    private val reqPhoto = 7

    private lateinit var date: LocalDate
    private lateinit var theme: AppTheme
    private lateinit var holidayText: TextView
    private lateinit var emptyText: TextView
    private lateinit var listBox: LinearLayout
    private lateinit var input: EditText
    private lateinit var photoPlaceholder: TextView
    private lateinit var photoThumb: ImageView
    private lateinit var labelRow: LinearLayout
    private lateinit var repeatCheck: CheckBox
    private lateinit var saveBtn: Button
    private lateinit var moreToggle: TextView
    private lateinit var moreBox: LinearLayout
    private lateinit var markRow: LinearLayout
    private var selectedLabel = 0
    private var editingId = -1L
    private var editorPhoto = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        date = try {
            LocalDate.parse(intent.getStringExtra("date") ?: "")
        } catch (e: Exception) {
            LocalDate.now()
        }

        window.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE or
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )
        theme = Themes.current(this)
        window.setBackgroundDrawable(rounded(theme.cell, dp(16).toFloat()))

        val content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        content.setPadding(dp(16), dp(14), dp(16), dp(12))

        // ---- Título del día ----
        val title = TextView(this)
        title.text = dayTitle(date)
        title.textSize = 18f
        title.setTextColor(theme.cellText)
        title.setTypeface(title.typeface, Typeface.BOLD)
        title.setPadding(0, 0, 0, dp(6))
        content.addView(title)

        holidayText = TextView(this)
        holidayText.textSize = 14f
        holidayText.setPadding(dp(10), dp(6), dp(10), dp(6))
        holidayText.visibility = View.GONE
        val hlp = LinearLayout.LayoutParams(WRAP, WRAP)
        hlp.bottomMargin = dp(6)
        content.addView(holidayText, hlp)

        // ---- Notas del día ----
        emptyText = TextView(this)
        emptyText.text = "Todavía no hay notas este día."
        emptyText.setTextColor(subColor(theme))
        emptyText.setPadding(0, 0, 0, dp(8))
        content.addView(emptyText)

        listBox = LinearLayout(this)
        listBox.orientation = LinearLayout.VERTICAL
        content.addView(listBox, LinearLayout.LayoutParams(MATCH, WRAP))

        // ---- Escribir una nota (+ cuadrito de foto) ----
        val editRow = LinearLayout(this)
        editRow.orientation = LinearLayout.HORIZONTAL
        editRow.gravity = Gravity.CENTER_VERTICAL

        input = EditText(this)
        input.hint = "Escribe una nota…"
        input.minLines = 2
        input.setTextColor(theme.cellText)
        input.setHintTextColor(subColor(theme))
        input.gravity = Gravity.TOP or Gravity.START
        input.inputType = InputType.TYPE_CLASS_TEXT or
            InputType.TYPE_TEXT_FLAG_MULTI_LINE or
            InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        editRow.addView(input, LinearLayout.LayoutParams(0, WRAP, 1f))

        val photoBox = LinearLayout(this)
        photoBox.orientation = LinearLayout.VERTICAL
        photoBox.gravity = Gravity.CENTER
        photoBox.background = rounded(
            Color.argb(0x22, Color.red(theme.cellText), Color.green(theme.cellText), Color.blue(theme.cellText)),
            dp(10).toFloat()
        )
        photoPlaceholder = TextView(this)
        photoPlaceholder.text = "🖼"
        photoPlaceholder.textSize = 24f
        photoPlaceholder.gravity = Gravity.CENTER
        photoBox.addView(photoPlaceholder, LinearLayout.LayoutParams(WRAP, WRAP))
        photoThumb = ImageView(this)
        photoThumb.scaleType = ImageView.ScaleType.CENTER_CROP
        photoThumb.visibility = View.GONE
        photoBox.addView(photoThumb, LinearLayout.LayoutParams(MATCH, MATCH))
        photoBox.setOnClickListener { onPhotoBox() }
        val plp = LinearLayout.LayoutParams(dp(56), dp(56))
        plp.leftMargin = dp(8)
        editRow.addView(photoBox, plp)
        content.addView(editRow, LinearLayout.LayoutParams(MATCH, WRAP))

        // ---- Etiquetas de color de la nota ----
        labelRow = LinearLayout(this)
        labelRow.orientation = LinearLayout.HORIZONTAL
        val labelScroll = HorizontalScrollView(this)
        labelScroll.isHorizontalScrollBarEnabled = false
        labelScroll.addView(labelRow)
        content.addView(labelScroll, LinearLayout.LayoutParams(MATCH, WRAP))

        repeatCheck = CheckBox(this)
        repeatCheck.text = "🔁 Repetir cada mes este mismo día"
        repeatCheck.setTextColor(theme.cellText)
        content.addView(repeatCheck)

        val btnRow = LinearLayout(this)
        btnRow.orientation = LinearLayout.HORIZONTAL
        val closeBtn = Button(this)
        closeBtn.text = "Cerrar"
        closeBtn.setOnClickListener { finish() }
        saveBtn = Button(this)
        saveBtn.text = "Guardar"
        saveBtn.setOnClickListener { save() }
        btnRow.addView(closeBtn, LinearLayout.LayoutParams(0, WRAP, 1f))
        btnRow.addView(saveBtn, LinearLayout.LayoutParams(0, WRAP, 1f))
        content.addView(btnRow)

        // ---- Más opciones (plegado): día completo y etiquetas ----
        moreToggle = TextView(this)
        moreToggle.text = "▸ Más opciones (vacaciones, asuntos propios, etiquetas…)"
        moreToggle.textSize = 13f
        moreToggle.setTextColor(subColor(theme))
        moreToggle.setPadding(0, dp(14), 0, dp(6))
        moreToggle.setOnClickListener { toggleMore() }
        content.addView(moreToggle)

        moreBox = LinearLayout(this)
        moreBox.orientation = LinearLayout.VERTICAL
        moreBox.visibility = View.GONE

        moreBox.addView(sectionTitle("Día completo (colorea todo el día)"))
        markRow = LinearLayout(this)
        markRow.orientation = LinearLayout.HORIZONTAL
        val markScroll = HorizontalScrollView(this)
        markScroll.isHorizontalScrollBarEnabled = false
        markScroll.addView(markRow)
        moreBox.addView(markScroll, LinearLayout.LayoutParams(MATCH, WRAP))

        val rangeRow = LinearLayout(this)
        rangeRow.orientation = LinearLayout.HORIZONTAL
        val addRange = Button(this)
        addRange.text = "Marcar varios días…"
        addRange.textSize = 12f
        addRange.setOnClickListener { rangeFlow(true) }
        val delRange = Button(this)
        delRange.text = "Quitar varios días…"
        delRange.textSize = 12f
        delRange.setOnClickListener { rangeFlow(false) }
        rangeRow.addView(addRange, LinearLayout.LayoutParams(0, WRAP, 1f))
        rangeRow.addView(delRange, LinearLayout.LayoutParams(0, WRAP, 1f))
        moreBox.addView(rangeRow)

        val editLabels = TextView(this)
        editLabels.text = "⚙ Editar etiquetas (nombre, color, icono)"
        editLabels.textSize = 13f
        editLabels.setTextColor(theme.pill)
        editLabels.setPadding(0, dp(10), 0, dp(4))
        editLabels.setOnClickListener {
            startActivity(Intent(this, LabelsActivity::class.java))
        }
        moreBox.addView(editLabels)
        content.addView(moreBox)

        val scroll = ScrollView(this)
        scroll.addView(content)
        setContentView(scroll)
        window.setLayout(MATCH, WRAP)

        input.requestFocus()
    }

    override fun onResume() {
        super.onResume()
        refreshHeader()
        buildChipRows()
        render()
        refreshPhotoBox()
    }

    private fun toggleMore() {
        if (moreBox.visibility == View.GONE) {
            moreBox.visibility = View.VISIBLE
            moreToggle.text = "▾ Más opciones (vacaciones, asuntos propios, etiquetas…)"
        } else {
            moreBox.visibility = View.GONE
            moreToggle.text = "▸ Más opciones (vacaciones, asuntos propios, etiquetas…)"
        }
    }

    private fun sectionTitle(text: String): TextView {
        val tv = TextView(this)
        tv.text = text
        tv.textSize = 12f
        tv.setTextColor(subColor(theme))
        tv.setPadding(0, dp(6), 0, dp(2))
        return tv
    }

    private fun makeChip(l: Label): TextView {
        val tv = TextView(this)
        tv.text = (if (l.icon.isEmpty()) "" else l.icon + " ") + l.name
        tv.textSize = 13f
        tv.maxLines = 1
        tv.setTextColor(textColorFor(l.color))
        tv.setPadding(dp(10), dp(8), dp(10), dp(8))
        tv.background = rounded(l.color, dp(10).toFloat())
        return tv
    }

    private fun chipParams(): LinearLayout.LayoutParams {
        val lp = LinearLayout.LayoutParams(WRAP, WRAP)
        lp.setMargins(0, dp(4), dp(6), dp(4))
        return lp
    }

    private fun refreshHeader() {
        val h = Holidays.get(date)
        if (h == null) {
            holidayText.visibility = View.GONE
            return
        }
        val id = if (h.local) LabelStore.ID_LOCAL else LabelStore.ID_NATIONAL
        val l = LabelStore.map(this)[id] ?: LabelStore.unknown(id)
        holidayText.text = (if (l.icon.isEmpty()) "" else l.icon + " ") + h.name +
            (if (h.local) " · festivo local (Sevilla)" else " · festivo")
        holidayText.setTextColor(textColorFor(l.color))
        holidayText.background = rounded(l.color, dp(8).toFloat())
        holidayText.visibility = View.VISIBLE
    }

    private fun buildChipRows() {
        val labels = LabelStore.all(this)
        val marks = NoteStore.marksFor(this, date)

        markRow.removeAllViews()
        var anyFull = false
        for (l in labels) {
            if (!l.fullDay) continue
            anyFull = true
            val tv = makeChip(l)
            tv.alpha = if (marks.contains(l.id)) 1f else 0.35f
            tv.setOnClickListener { toggleMark(l) }
            markRow.addView(tv, chipParams())
        }
        if (!anyFull) {
            val tv = TextView(this)
            tv.text = "No hay etiquetas de día completo (créalas en ⚙ Editar etiquetas)."
            tv.setTextColor(subColor(theme))
            markRow.addView(tv)
        }

        labelRow.removeAllViews()
        val noteLabels = labels.filter { !it.fullDay }
        if (noteLabels.isNotEmpty() && noteLabels.none { it.id == selectedLabel }) {
            selectedLabel = noteLabels[0].id
        }
        for (l in noteLabels) {
            val tv = makeChip(l)
            tv.alpha = if (l.id == selectedLabel) 1f else 0.35f
            tv.setOnClickListener {
                selectedLabel = l.id
                buildChipRows()
            }
            labelRow.addView(tv, chipParams())
        }
    }

    private fun toggleMark(l: Label) {
        val on = !NoteStore.marksFor(this, date).contains(l.id)
        NoteStore.setMarkRange(this, date, date, l.id, on)
        CalendarWidget.refreshAll(this)
        buildChipRows()
    }

    // Marcar o quitar una etiqueta de día completo desde este día hasta otra fecha
    private fun rangeFlow(on: Boolean) {
        val fl = LabelStore.all(this).filter { it.fullDay }
        if (fl.isEmpty()) {
            Toast.makeText(this, "No hay etiquetas de día completo", Toast.LENGTH_SHORT).show()
            return
        }
        val names = fl.map { (if (it.icon.isEmpty()) "" else it.icon + " ") + it.name }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(if (on) "¿Qué quieres marcar?" else "¿Qué quieres quitar?")
            .setItems(names) { _, which ->
                val label = fl[which]
                val dlg = DatePickerDialog(
                    this,
                    { _, y, m, d ->
                        val end = LocalDate.of(y, m + 1, d)
                        if (end.isBefore(date)) {
                            Toast.makeText(this, "La fecha final es anterior a este día", Toast.LENGTH_SHORT).show()
                        } else {
                            NoteStore.setMarkRange(this, date, end, label.id, on)
                            CalendarWidget.refreshAll(this)
                            buildChipRows()
                            Toast.makeText(this, "Hecho", Toast.LENGTH_SHORT).show()
                        }
                    },
                    date.year, date.monthValue - 1, date.dayOfMonth
                )
                dlg.setTitle(
                    if (on) "Marcar desde hoy hasta (incluido)" else "Quitar desde hoy hasta (incluido)"
                )
                dlg.show()
            }
            .show()
    }

    // ---------------- Fotos ----------------
    private fun onPhotoBox() {
        if (editorPhoto.isEmpty()) {
            pickPhoto()
            return
        }
        AlertDialog.Builder(this)
            .setItems(arrayOf("Ver foto", "Cambiar foto", "Quitar foto")) { _, which ->
                when (which) {
                    0 -> openPhoto(editorPhoto)
                    1 -> pickPhoto()
                    2 -> {
                        editorPhoto = ""
                        refreshPhotoBox()
                    }
                }
            }
            .show()
    }

    private fun pickPhoto() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT)
        i.addCategory(Intent.CATEGORY_OPENABLE)
        i.type = "image/*"
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        try {
            startActivityForResult(i, reqPhoto)
        } catch (e: Exception) {
            Toast.makeText(this, "No se pudo abrir el selector de fotos", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == reqPhoto && resultCode == RESULT_OK) {
            val uri = data?.data
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (e: Exception) {
                    // algunas fuentes no permiten guardar el permiso
                }
                editorPhoto = uri.toString()
                refreshPhotoBox()
            }
        }
    }

    private fun openPhoto(uriStr: String) {
        try {
            val i = Intent(Intent.ACTION_VIEW)
            i.setDataAndType(Uri.parse(uriStr), "image/*")
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(i)
        } catch (e: Exception) {
            Toast.makeText(this, "No se pudo abrir la foto (¿se ha borrado o movido?)", Toast.LENGTH_LONG).show()
        }
    }

    private fun refreshPhotoBox() {
        if (editorPhoto.isEmpty()) {
            photoThumb.visibility = View.GONE
            photoPlaceholder.text = "🖼"
            photoPlaceholder.visibility = View.VISIBLE
            return
        }
        val bmp = loadThumb(this, editorPhoto, dp(56))
        if (bmp != null) {
            photoThumb.setImageBitmap(bmp)
            photoThumb.visibility = View.VISIBLE
            photoPlaceholder.visibility = View.GONE
        } else {
            photoThumb.visibility = View.GONE
            photoPlaceholder.text = "⚠️"
            photoPlaceholder.visibility = View.VISIBLE
        }
    }

    // ---------------- Notas ----------------
    private fun render() {
        listBox.removeAllViews()
        val notes = NoteStore.notesFor(this, date)
        val labels = LabelStore.map(this)
        emptyText.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE

        for (n in notes) {
            val l = labels[n.category] ?: LabelStore.unknown(n.category)
            val fg = textColorFor(l.color)

            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            row.background = rounded(l.color, dp(8).toFloat())
            row.setPadding(dp(10), dp(6), dp(4), dp(6))

            if (n.photo.isNotEmpty()) {
                val bmp = loadThumb(this, n.photo, dp(48))
                val thumb: View
                if (bmp != null) {
                    val iv = ImageView(this)
                    iv.setImageBitmap(bmp)
                    iv.scaleType = ImageView.ScaleType.CENTER_CROP
                    thumb = iv
                } else {
                    val broken = TextView(this)
                    broken.text = "⚠️"
                    broken.textSize = 20f
                    broken.gravity = Gravity.CENTER
                    thumb = broken
                }
                thumb.setOnClickListener { openPhoto(n.photo) }
                val tlp = LinearLayout.LayoutParams(dp(48), dp(48))
                tlp.rightMargin = dp(8)
                row.addView(thumb, tlp)
            }

            val tv = TextView(this)
            tv.text = (if (n.repeat) "🔁 " else "") +
                (if (l.icon.isEmpty()) "" else l.icon + " ") + l.name + " · " + n.text
            tv.textSize = 15f
            tv.setTextColor(fg)
            tv.setOnClickListener { startEdit(n) }

            val del = TextView(this)
            del.text = "✕"
            del.textSize = 18f
            del.setTextColor(fg)
            del.setPadding(dp(12), dp(6), dp(12), dp(6))
            del.setOnClickListener { confirmDelete(n) }

            row.addView(tv, LinearLayout.LayoutParams(0, WRAP, 1f))
            row.addView(del, LinearLayout.LayoutParams(WRAP, WRAP))

            val lp = LinearLayout.LayoutParams(MATCH, WRAP)
            lp.bottomMargin = dp(6)
            listBox.addView(row, lp)
        }
    }

    private fun startEdit(n: Note) {
        editingId = n.id
        selectedLabel = n.category
        repeatCheck.isChecked = n.repeat
        editorPhoto = n.photo
        input.setText(n.text)
        input.setSelection(input.text.length)
        saveBtn.text = "Guardar cambios"
        buildChipRows()
        refreshPhotoBox()
        input.requestFocus()
    }

    private fun clearEditor() {
        editingId = -1L
        input.setText("")
        repeatCheck.isChecked = false
        editorPhoto = ""
        saveBtn.text = "Guardar"
        refreshPhotoBox()
    }

    private fun save() {
        val text = input.text.toString().trim()
        if (text.isEmpty()) {
            Toast.makeText(this, "Escribe algo primero", Toast.LENGTH_SHORT).show()
            return
        }
        if (editingId >= 0) {
            NoteStore.update(this, editingId, selectedLabel, text, repeatCheck.isChecked, editorPhoto)
        } else {
            NoteStore.add(this, date.toString(), selectedLabel, text, repeatCheck.isChecked, editorPhoto)
        }
        clearEditor()
        CalendarWidget.refreshAll(this)
        render()
    }

    private fun confirmDelete(n: Note) {
        val msg = if (n.repeat) "¿Borrar esta nota? Se borrará en todos los meses." else "¿Borrar esta nota?"
        AlertDialog.Builder(this)
            .setMessage(msg)
            .setPositiveButton("Borrar") { _, _ ->
                NoteStore.delete(this, n.id)
                if (editingId == n.id) clearEditor()
                CalendarWidget.refreshAll(this)
                render()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}

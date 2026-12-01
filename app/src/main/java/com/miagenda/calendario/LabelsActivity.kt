package com.miagenda.calendario

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class LabelsActivity : Activity() {

    private lateinit var outer: LinearLayout
    private lateinit var titleTv: TextView
    private lateinit var hintTv: TextView
    private lateinit var listBox: LinearLayout

    private val palette = listOf(
        0xFF2979FF.toInt(), 0xFF2E9E4F.toInt(), 0xFFEC4899.toInt(), 0xFFE53935.toInt(),
        0xFFFBC02D.toInt(), 0xFFFB8C00.toInt(), 0xFF8E24AA.toInt(), 0xFF00897B.toInt(),
        0xFF6D4C41.toInt(), 0xFF757575.toInt(), 0xFF29B6F6.toInt(), 0xFF9CCC65.toInt()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        outer = LinearLayout(this)
        outer.orientation = LinearLayout.VERTICAL
        outer.setPadding(dp(14), dp(14), dp(14), dp(14))

        val header = LinearLayout(this)
        header.orientation = LinearLayout.HORIZONTAL
        header.gravity = Gravity.CENTER_VERTICAL

        titleTv = TextView(this)
        titleTv.text = "Etiquetas"
        titleTv.textSize = 22f
        titleTv.setTypeface(titleTv.typeface, Typeface.BOLD)
        header.addView(titleTv, LinearLayout.LayoutParams(0, WRAP, 1f))

        val addBtn = Button(this)
        addBtn.text = "＋ Añadir"
        addBtn.setOnClickListener { showEditor(null) }
        header.addView(addBtn)
        outer.addView(header)

        hintTv = TextView(this)
        hintTv.text = "Toca una etiqueta para cambiar su nombre, color o icono, o para quitarla."
        hintTv.textSize = 13f
        hintTv.setPadding(0, dp(4), 0, dp(8))
        outer.addView(hintTv)

        listBox = LinearLayout(this)
        listBox.orientation = LinearLayout.VERTICAL
        val sv = ScrollView(this)
        sv.addView(listBox)
        outer.addView(sv, LinearLayout.LayoutParams(MATCH, 0, 1f))

        setContentView(outer)
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun sectionTitle(text: String): TextView {
        val tv = TextView(this)
        tv.text = text
        tv.textSize = 14f
        tv.setTypeface(tv.typeface, Typeface.BOLD)
        tv.setTextColor(Themes.current(this).title)
        tv.setPadding(0, dp(12), 0, dp(6))
        return tv
    }

    private fun render() {
        val theme = Themes.current(this)
        outer.background = bgDrawable(theme, 0f)
        titleTv.setTextColor(theme.title)
        hintTv.setTextColor(theme.weekday)
        listBox.removeAllViews()
        val labels = LabelStore.all(this)

        listBox.addView(sectionTitle("Para notas (salen escritas debajo del día)"))
        for (l in labels) {
            if (!l.fullDay) addRow(l)
        }
        listBox.addView(sectionTitle("De día completo (colorean todo el día)"))
        for (l in labels) {
            if (l.fullDay) addRow(l)
        }
    }

    private fun addRow(l: Label) {
        val r = LinearLayout(this)
        r.orientation = LinearLayout.HORIZONTAL
        r.gravity = Gravity.CENTER_VERTICAL
        r.setPadding(dp(10), dp(8), dp(10), dp(8))
        val theme = Themes.current(this)
        r.background = rounded(theme.cell, dp(10).toFloat())

        val sw = TextView(this)
        sw.text = l.icon
        sw.textSize = 18f
        sw.gravity = Gravity.CENTER
        sw.setTextColor(textColorFor(l.color))
        sw.background = rounded(l.color, dp(10).toFloat())
        r.addView(sw, LinearLayout.LayoutParams(dp(44), dp(44)))

        val name = TextView(this)
        name.text = l.name
        name.textSize = 16f
        name.setTextColor(theme.cellText)
        name.setPadding(dp(12), 0, 0, 0)
        r.addView(name, LinearLayout.LayoutParams(0, WRAP, 1f))

        r.setOnClickListener { showEditor(l) }

        val lp = LinearLayout.LayoutParams(MATCH, WRAP)
        lp.bottomMargin = dp(6)
        listBox.addView(r, lp)
    }

    private fun showEditor(existing: Label?) {
        val protectedLabel = existing != null &&
            (existing.id == LabelStore.ID_NATIONAL || existing.id == LabelStore.ID_LOCAL)
        var color = existing?.color ?: palette[0]

        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(dp(20), dp(10), dp(20), dp(10))

        val nameEt = EditText(this)
        nameEt.hint = "Nombre"
        nameEt.setText(existing?.name ?: "")
        nameEt.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        box.addView(nameEt)

        val iconEt = EditText(this)
        iconEt.hint = "Icono (un emoji, opcional)"
        iconEt.setText(existing?.icon ?: "")
        box.addView(iconEt)

        val colors = ArrayList<Int>(palette)
        if (!colors.contains(color)) colors.add(0, color)
        val swatches = ArrayList<TextView>()

        fun refreshSwatches() {
            for (i in colors.indices) {
                swatches[i].text = if (colors[i] == color) "✓" else ""
            }
        }

        val colorTitle = TextView(this)
        colorTitle.text = "Color"
        colorTitle.setPadding(0, dp(10), 0, dp(2))
        box.addView(colorTitle)

        for (chunk in colors.chunked(6)) {
            val rowLl = LinearLayout(this)
            rowLl.orientation = LinearLayout.HORIZONTAL
            for (c in chunk) {
                val sw = TextView(this)
                sw.gravity = Gravity.CENTER
                sw.textSize = 18f
                sw.setTextColor(textColorFor(c))
                sw.background = rounded(c, dp(8).toFloat())
                sw.setOnClickListener {
                    color = c
                    refreshSwatches()
                }
                val lp = LinearLayout.LayoutParams(dp(40), dp(40))
                lp.setMargins(dp(3), dp(3), dp(3), dp(3))
                rowLl.addView(sw, lp)
                swatches.add(sw)
            }
            box.addView(rowLl)
        }
        refreshSwatches()

        val fullCheck = CheckBox(this)
        fullCheck.text = "Es de día completo (vacaciones, descansos…)"
        fullCheck.isChecked = existing?.fullDay ?: false
        if (protectedLabel) fullCheck.visibility = View.GONE
        box.addView(fullCheck)

        val sv = ScrollView(this)
        sv.addView(box)

        val builder = AlertDialog.Builder(this)
            .setTitle(if (existing == null) "Nueva etiqueta" else "Editar etiqueta")
            .setView(sv)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
        if (existing != null && !protectedLabel) {
            builder.setNeutralButton("Quitar", null)
        }
        val dlg = builder.create()
        dlg.show()

        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val name = nameEt.text.toString().trim()
            if (name.isEmpty()) {
                Toast.makeText(this, "Ponle un nombre", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val icon = iconEt.text.toString().trim()
            val full = if (protectedLabel) true else fullCheck.isChecked
            if (existing == null) {
                LabelStore.add(this, name, color, icon, full)
            } else {
                LabelStore.update(this, Label(existing.id, name, color, icon, full))
            }
            CalendarWidget.refreshAll(this)
            dlg.dismiss()
            render()
        }

        if (existing != null && !protectedLabel) {
            dlg.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
                AlertDialog.Builder(this)
                    .setMessage("¿Quitar la etiqueta \"" + existing.name + "\"? Las notas que la usen se quedarán en gris.")
                    .setPositiveButton("Quitar") { _, _ ->
                        LabelStore.delete(this, existing.id)
                        CalendarWidget.refreshAll(this)
                        dlg.dismiss()
                        render()
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        }
    }
}

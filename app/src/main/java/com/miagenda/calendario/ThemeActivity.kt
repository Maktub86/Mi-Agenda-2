package com.miagenda.calendario

import android.app.Activity
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class ThemeActivity : Activity() {

    private lateinit var outer: LinearLayout
    private lateinit var titleTv: TextView
    private lateinit var hintTv: TextView
    private lateinit var listBox: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        outer = LinearLayout(this)
        outer.orientation = LinearLayout.VERTICAL
        outer.setPadding(dp(14), dp(14), dp(14), dp(14))

        titleTv = TextView(this)
        titleTv.text = "🎨 Estilos"
        titleTv.textSize = 22f
        titleTv.setTypeface(titleTv.typeface, Typeface.BOLD)
        outer.addView(titleTv)

        hintTv = TextView(this)
        hintTv.text = "Toca un estilo para ponerlo. Se aplica al widget y a la app."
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

    private fun square(color: Int): TextView {
        val tv = TextView(this)
        tv.background = rounded(color, dp(4).toFloat())
        return tv
    }

    private fun render() {
        val current = Themes.current(this)
        outer.background = bgDrawable(current, 0f)
        titleTv.setTextColor(current.title)
        hintTv.setTextColor(current.weekday)
        listBox.removeAllViews()

        for (t in Themes.all) {
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            row.setPadding(dp(10), dp(10), dp(10), dp(10))
            row.background = rounded(current.cell, dp(12).toFloat())

            // Vista previa: degradado del estilo con tres cuadraditos (casilla, hoy, botón)
            val preview = LinearLayout(this)
            preview.orientation = LinearLayout.HORIZONTAL
            preview.gravity = Gravity.CENTER
            preview.background = bgDrawable(t, dp(10).toFloat())
            val sq = LinearLayout.LayoutParams(dp(16), dp(16))
            sq.setMargins(dp(3), 0, dp(3), 0)
            preview.addView(square(t.cell), sq)
            val sq2 = LinearLayout.LayoutParams(dp(16), dp(16))
            sq2.setMargins(dp(3), 0, dp(3), 0)
            preview.addView(square(t.today), sq2)
            val sq3 = LinearLayout.LayoutParams(dp(16), dp(16))
            sq3.setMargins(dp(3), 0, dp(3), 0)
            preview.addView(square(t.pill), sq3)
            row.addView(preview, LinearLayout.LayoutParams(dp(90), dp(48)))

            val name = TextView(this)
            name.text = t.name + (if (t.deco.isEmpty()) "" else " " + t.deco) +
                (if (t.id == current.id) "  ✓" else "")
            name.textSize = 17f
            name.setTextColor(current.cellText)
            name.setPadding(dp(14), 0, 0, 0)
            row.addView(name, LinearLayout.LayoutParams(0, WRAP, 1f))

            row.setOnClickListener {
                Themes.set(this, t.id)
                CalendarWidget.refreshAll(this)
                render()
            }

            val lp = LinearLayout.LayoutParams(MATCH, WRAP)
            lp.bottomMargin = dp(8)
            listBox.addView(row, lp)
        }
    }
}

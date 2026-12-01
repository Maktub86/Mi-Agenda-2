package com.miagenda.calendario

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.Typeface
import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.time.LocalDate
import java.time.YearMonth

class MainActivity : Activity() {

    private var offset = 0
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(12), dp(12), dp(12), dp(12))
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun navButton(label: String, color: Int, onClick: () -> Unit): TextView {
        val tv = TextView(this)
        tv.text = label
        tv.textSize = 28f
        tv.gravity = Gravity.CENTER
        tv.setTextColor(color)
        tv.setPadding(dp(16), dp(4), dp(16), dp(4))
        tv.setOnClickListener { onClick() }
        return tv
    }

    private fun render() {
        root.removeAllViews()
        val theme = Themes.current(this)
        root.background = bgDrawable(theme, 0f)

        val month = YearMonth.now().plusMonths(offset.toLong())
        val today = LocalDate.now()
        val labels = LabelStore.map(this)
        val marks = NoteStore.marksByDate(this)
        val allNotes = NoteStore.all(this)

        val header = LinearLayout(this)
        header.orientation = LinearLayout.HORIZONTAL
        header.gravity = Gravity.CENTER_VERTICAL

        val title = TextView(this)
        title.text = monthTitle(month) + (if (theme.deco.isEmpty()) "" else " " + theme.deco)
        title.textSize = 20f
        title.setTypeface(title.typeface, Typeface.BOLD)
        title.setTextColor(theme.title)
        title.gravity = Gravity.CENTER
        title.setOnClickListener {
            offset = 0
            render()
        }

        header.addView(navButton("‹", theme.arrow) {
            offset--
            render()
        })
        header.addView(title, LinearLayout.LayoutParams(0, WRAP, 1f))

        val circle = TextView(this)
        circle.text = today.dayOfMonth.toString()
        circle.textSize = 12f
        circle.setTypeface(circle.typeface, Typeface.BOLD)
        circle.gravity = Gravity.CENTER
        circle.setTextColor(theme.pillText)
        val gd = GradientDrawable()
        gd.shape = GradientDrawable.OVAL
        gd.setColor(theme.pill)
        circle.background = gd
        circle.setOnClickListener {
            offset = 0
            render()
        }
        header.addView(circle, LinearLayout.LayoutParams(dp(30), dp(30)))
        header.addView(navButton("›", theme.arrow) {
            offset++
            render()
        })
        root.addView(header)

        val week = LinearLayout(this)
        week.orientation = LinearLayout.HORIZONTAL
        for (d in listOf("L", "M", "X", "J", "V", "S", "D")) {
            val tv = TextView(this)
            tv.text = d
            tv.gravity = Gravity.CENTER
            tv.setTextColor(theme.weekday)
            week.addView(tv, LinearLayout.LayoutParams(0, WRAP, 1f))
        }
        root.addView(week)

        for (r in 0 until 6) {
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            for (c in 0 until 7) {
                val i = r * 7 + c
                val date = dayForCell(month, i)
                val cell = LinearLayout(this)
                cell.orientation = LinearLayout.VERTICAL
                cell.setPadding(dp(2), dp(2), dp(2), dp(2))

                if (date != null) {
                    val isToday = date == today
                    val fulls = fullDayLabelsFor(date, marks, labels)
                    val bg = if (fulls.isNotEmpty()) fulls[0].color
                    else if (isToday) theme.today
                    else theme.cell
                    val fg = if (fulls.isNotEmpty()) textColorFor(bg)
                    else if (isToday) theme.todayText
                    else theme.cellText
                    cell.setBackgroundColor(bg)

                    val notes = allNotes.filter { it.occursOn(date) }

                    val top = LinearLayout(this)
                    top.orientation = LinearLayout.HORIZONTAL
                    top.gravity = Gravity.CENTER_HORIZONTAL

                    val num = TextView(this)
                    num.text = date.dayOfMonth.toString()
                    num.textSize = 13f
                    num.setTypeface(num.typeface, Typeface.BOLD)
                    num.setTextColor(fg)
                    top.addView(num)

                    val icons = iconsFor(fulls, notes, labels)
                    if (icons.isNotEmpty()) {
                        val ic = TextView(this)
                        ic.text = icons
                        ic.textSize = 10f
                        ic.setPadding(dp(2), 0, 0, 0)
                        top.addView(ic)
                    }
                    cell.addView(top)

                    for (k in 0 until minOf(notes.size, 3)) {
                        val chip = TextView(this)
                        if (k == 2 && notes.size > 3) {
                            chip.text = "+" + (notes.size - 2)
                            chip.setTextColor(Color.WHITE)
                            chip.setBackgroundColor(0xFF9E9E9E.toInt())
                        } else {
                            val l = labels[notes[k].category] ?: LabelStore.unknown(notes[k].category)
                            chip.text = notes[k].text
                            chip.setTextColor(textColorFor(l.color))
                            chip.setBackgroundColor(l.color)
                        }
                        chip.textSize = 9f
                        chip.maxLines = 1
                        chip.ellipsize = TextUtils.TruncateAt.END
                        chip.setPadding(dp(2), 0, dp(2), 0)
                        val clp = LinearLayout.LayoutParams(MATCH, WRAP)
                        clp.topMargin = dp(1)
                        cell.addView(chip, clp)
                    }

                    cell.setOnClickListener {
                        val intent = Intent(this, DayActivity::class.java)
                        intent.putExtra("date", date.toString())
                        startActivity(intent)
                    }
                }

                val lp = LinearLayout.LayoutParams(0, MATCH, 1f)
                lp.setMargins(dp(1), dp(1), dp(1), dp(1))
                row.addView(cell, lp)
            }
            root.addView(row, LinearLayout.LayoutParams(MATCH, 0, 1f))
        }

        val buttons = LinearLayout(this)
        buttons.orientation = LinearLayout.HORIZONTAL
        val themeBtn = Button(this)
        themeBtn.text = "🎨 Estilos"
        themeBtn.setOnClickListener {
            startActivity(Intent(this, ThemeActivity::class.java))
        }
        val labelsBtn = Button(this)
        labelsBtn.text = "⚙ Etiquetas"
        labelsBtn.setOnClickListener {
            startActivity(Intent(this, LabelsActivity::class.java))
        }
        buttons.addView(themeBtn, LinearLayout.LayoutParams(0, WRAP, 1f))
        buttons.addView(labelsBtn, LinearLayout.LayoutParams(0, WRAP, 1f))
        root.addView(buttons)

        val hint = TextView(this)
        hint.text = "Para poner el widget: mantén pulsado el escritorio → Widgets → Mi Agenda."
        hint.textSize = 12f
        hint.setTextColor(theme.weekday)
        hint.setPadding(0, dp(4), 0, 0)
        root.addView(hint)
    }
}

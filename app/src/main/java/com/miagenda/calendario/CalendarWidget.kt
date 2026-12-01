package com.miagenda.calendario

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.text.SpannableString
import android.text.Spanned
import android.text.style.UnderlineSpan
import android.view.View
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

class CalendarWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val views = buildViews(context)
        for (id in appWidgetIds) {
            appWidgetManager.updateAppWidget(id, views)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_PREV -> {
                NoteStore.setOffset(context, NoteStore.getOffset(context) - 1)
                refreshAll(context)
            }
            ACTION_NEXT -> {
                NoteStore.setOffset(context, NoteStore.getOffset(context) + 1)
                refreshAll(context)
            }
            ACTION_TODAY -> {
                NoteStore.setOffset(context, 0)
                NoteStore.setYearMode(context, false)
                refreshAll(context)
            }
            ACTION_YEAR -> {
                val ym = YearMonth.now().plusMonths(NoteStore.getOffset(context).toLong())
                NoteStore.setYear(context, ym.year)
                NoteStore.setYearMode(context, true)
                refreshAll(context)
            }
            ACTION_MONTH -> {
                NoteStore.setYearMode(context, false)
                refreshAll(context)
            }
            ACTION_YPREV -> {
                NoteStore.setYear(context, NoteStore.getYear(context) - 1)
                refreshAll(context)
            }
            ACTION_YNEXT -> {
                NoteStore.setYear(context, NoteStore.getYear(context) + 1)
                refreshAll(context)
            }
            ACTION_GOTO -> {
                val s = intent.getStringExtra("ym")
                if (s != null) {
                    try {
                        val target = YearMonth.parse(s)
                        val diff = ChronoUnit.MONTHS.between(YearMonth.now(), target)
                        NoteStore.setOffset(context, diff.toInt())
                        NoteStore.setYearMode(context, false)
                        refreshAll(context)
                    } catch (e: Exception) {
                        // se ignora
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_PREV = "com.miagenda.calendario.PREV"
        const val ACTION_NEXT = "com.miagenda.calendario.NEXT"
        const val ACTION_TODAY = "com.miagenda.calendario.TODAY"
        const val ACTION_YEAR = "com.miagenda.calendario.YEAR"
        const val ACTION_MONTH = "com.miagenda.calendario.MONTH"
        const val ACTION_YPREV = "com.miagenda.calendario.YPREV"
        const val ACTION_YNEXT = "com.miagenda.calendario.YNEXT"
        const val ACTION_GOTO = "com.miagenda.calendario.GOTO"

        fun refreshAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, CalendarWidget::class.java))
            if (ids.isEmpty()) return
            val views = buildViews(context)
            for (id in ids) {
                mgr.updateAppWidget(id, views)
            }
        }

        private fun actionIntent(context: Context, action: String, code: Int, ym: String? = null): PendingIntent {
            val i = Intent(context, CalendarWidget::class.java)
            i.action = action
            if (ym != null) {
                i.putExtra("ym", ym)
                i.data = Uri.parse("agenda://ym/$ym")
            }
            return PendingIntent.getBroadcast(
                context, code, i,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun themeIntent(context: Context): PendingIntent {
            val i = Intent(context, ThemeActivity::class.java)
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            return PendingIntent.getActivity(
                context, 50, i,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun chipText(views: RemoteViews, id: Int, text: String?, bg: Int, fg: Int) {
            if (text == null) {
                views.setViewVisibility(id, View.GONE)
                return
            }
            views.setViewVisibility(id, View.VISIBLE)
            views.setTextViewText(id, text)
            views.setTextColor(id, fg)
            views.setInt(id, "setBackgroundColor", bg)
        }

        private fun chipNote(views: RemoteViews, id: Int, note: Note, labels: Map<Int, Label>) {
            val label = labels[note.category] ?: LabelStore.unknown(note.category)
            chipText(views, id, note.text, label.color, textColorFor(label.color))
        }

        fun buildViews(context: Context): RemoteViews {
            return if (NoteStore.isYearMode(context)) buildYear(context) else buildMonth(context)
        }

        // ---------------- Vista del año (12 meses, solo colores) ----------------
        private fun buildYear(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_year)
            val year = NoteStore.getYear(context)
            val today = LocalDate.now()
            val theme = Themes.current(context)
            views.setInt(R.id.year_root, "setBackgroundResource", theme.bgRes)
            views.setTextViewText(R.id.yr_title, year.toString() + (if (theme.deco.isEmpty()) "" else " " + theme.deco))
            views.setTextColor(R.id.yr_title, theme.title)
            views.setInt(R.id.yr_today, "setBackgroundResource", theme.circleRes)
            views.setTextColor(R.id.yr_today, theme.pillText)
            views.setTextViewText(R.id.yr_today, today.dayOfMonth.toString())
            views.setOnClickPendingIntent(R.id.yr_today, actionIntent(context, ACTION_TODAY, 15))
            views.setTextColor(R.id.yr_prev, theme.arrow)
            views.setTextColor(R.id.yr_next, theme.arrow)
            views.setInt(R.id.yr_month, "setBackgroundResource", theme.pillRes)
            views.setTextColor(R.id.yr_month, theme.pillText)
            views.setOnClickPendingIntent(R.id.yr_theme, themeIntent(context))
            views.setOnClickPendingIntent(R.id.yr_prev, actionIntent(context, ACTION_YPREV, 11))
            views.setOnClickPendingIntent(R.id.yr_next, actionIntent(context, ACTION_YNEXT, 12))
            views.setOnClickPendingIntent(R.id.yr_title, actionIntent(context, ACTION_TODAY, 13))
            views.setOnClickPendingIntent(R.id.yr_month, actionIntent(context, ACTION_MONTH, 14))

            val labels = LabelStore.map(context)
            val marks = NoteStore.marksByDate(context)
            for (m in 1..12) {
                val ym = YearMonth.of(year, m)
                val bmp = YearBitmap.draw(ym, marks, labels, today, theme)
                views.setImageViewBitmap(WidgetIds.YM[m - 1], bmp)
                views.setOnClickPendingIntent(
                    WidgetIds.YM[m - 1],
                    actionIntent(context, ACTION_GOTO, 100 + m, ym.toString())
                )
            }
            return views
        }

        // ---------------- Vista del mes ----------------
        private fun buildMonth(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_calendar)
            val month = YearMonth.now().plusMonths(NoteStore.getOffset(context).toLong())
            val today = LocalDate.now()

            val theme = Themes.current(context)
            views.setInt(R.id.widget_root, "setBackgroundResource", theme.bgRes)
            views.setTextViewText(R.id.title, monthName(month) + (if (theme.deco.isEmpty()) "" else " " + theme.deco))
            views.setTextColor(R.id.title, theme.title)
            views.setInt(R.id.btn_today, "setBackgroundResource", theme.circleRes)
            views.setTextColor(R.id.btn_today, theme.pillText)
            views.setTextViewText(R.id.btn_today, today.dayOfMonth.toString())
            views.setOnClickPendingIntent(R.id.btn_today, actionIntent(context, ACTION_TODAY, 5))
            views.setTextColor(R.id.btn_prev, theme.arrow)
            views.setTextColor(R.id.btn_next, theme.arrow)
            views.setInt(R.id.year_btn, "setBackgroundResource", theme.pillRes)
            views.setTextColor(R.id.year_btn, theme.pillText)
            views.setTextViewText(R.id.year_btn, month.year.toString())
            for (k in 0 until 7) {
                views.setTextColor(WidgetIds.WD[k], theme.weekday)
            }
            views.setOnClickPendingIntent(R.id.btn_theme, themeIntent(context))
            views.setOnClickPendingIntent(R.id.btn_prev, actionIntent(context, ACTION_PREV, 1))
            views.setOnClickPendingIntent(R.id.btn_next, actionIntent(context, ACTION_NEXT, 2))
            views.setOnClickPendingIntent(R.id.title, actionIntent(context, ACTION_TODAY, 3))
            views.setOnClickPendingIntent(R.id.year_btn, actionIntent(context, ACTION_YEAR, 4))

            val labels = LabelStore.map(context)
            val marks = NoteStore.marksByDate(context)
            val allNotes = NoteStore.all(context)

            for (i in 0 until 42) {
                val date = dayForCell(month, i)
                if (date == null) {
                    views.setInt(WidgetIds.CELL[i], "setBackgroundColor", Color.TRANSPARENT)
                    views.setTextViewText(WidgetIds.DAY[i], "")
                    views.setTextViewText(WidgetIds.IC[i], "")
                    views.setViewVisibility(WidgetIds.N0[i], View.GONE)
                    views.setViewVisibility(WidgetIds.N1[i], View.GONE)
                    continue
                }

                val isToday = date == today
                val fulls = fullDayLabelsFor(date, marks, labels)
                val bg = if (fulls.isNotEmpty()) fulls[0].color
                else if (isToday) theme.today
                else theme.cell
                val fg = if (fulls.isNotEmpty()) textColorFor(bg)
                else if (isToday) theme.todayText
                else theme.cellText

                views.setInt(WidgetIds.CELL[i], "setBackgroundColor", bg)

                val dayText = SpannableString(date.dayOfMonth.toString())
                if (isToday) {
                    dayText.setSpan(UnderlineSpan(), 0, dayText.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                views.setTextViewText(WidgetIds.DAY[i], dayText)
                views.setTextColor(WidgetIds.DAY[i], fg)

                val notes = allNotes.filter { it.occursOn(date) }

                views.setTextViewText(WidgetIds.IC[i], iconsFor(fulls, notes, labels))

                if (notes.isNotEmpty()) {
                    chipNote(views, WidgetIds.N0[i], notes[0], labels)
                } else {
                    chipText(views, WidgetIds.N0[i], null, 0, 0)
                }

                if (notes.size == 2) {
                    chipNote(views, WidgetIds.N1[i], notes[1], labels)
                } else if (notes.size > 2) {
                    chipText(views, WidgetIds.N1[i], "+" + (notes.size - 1), 0xFF9E9E9E.toInt(), Color.WHITE)
                } else {
                    chipText(views, WidgetIds.N1[i], null, 0, 0)
                }

                val intent = Intent(context, DayActivity::class.java)
                intent.data = Uri.parse("agenda://dia/$date")
                intent.putExtra("date", date.toString())
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                val pi = PendingIntent.getActivity(
                    context, i, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(WidgetIds.CELL[i], pi)
            }
            return views
        }
    }
}

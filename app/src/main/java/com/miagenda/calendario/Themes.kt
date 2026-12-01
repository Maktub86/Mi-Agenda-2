package com.miagenda.calendario

import android.content.Context

data class AppTheme(
    val id: String,
    val name: String,
    val deco: String,
    val bgStart: Int,
    val bgEnd: Int,
    val bgRes: Int,
    val pillRes: Int,
    val circleRes: Int,
    val pill: Int,
    val pillText: Int,
    val title: Int,
    val arrow: Int,
    val weekday: Int,
    val cell: Int,
    val cellText: Int,
    val today: Int,
    val todayText: Int
)

// Archivo generado: estilos de la agenda (colores del widget y de la app).
object Themes {
    val all: List<AppTheme> = listOf(
        AppTheme("claro", "Claro", "", 0xFFF5F5FA.toInt(), 0xFFF5F5FA.toInt(), R.drawable.bg_claro, R.drawable.pill_claro, R.drawable.circle_claro, 0xFF3B5BDB.toInt(), 0xFFFFFFFF.toInt(), 0xFF222222.toInt(), 0xFF333333.toInt(), 0xFF777777.toInt(), 0xFFFFFFFF.toInt(), 0xFF333333.toInt(), 0xFFDCE8FF.toInt(), 0xFF1D4ED8.toInt()),
        AppTheme("oscuro", "Oscuro", "🌙", 0xFF15171C.toInt(), 0xFF15171C.toInt(), R.drawable.bg_oscuro, R.drawable.pill_oscuro, R.drawable.circle_oscuro, 0xFF5C7CFA.toInt(), 0xFFFFFFFF.toInt(), 0xFFF1F3F5.toInt(), 0xFFDEE2E6.toInt(), 0xFF868E96.toInt(), 0xFF23262D.toInt(), 0xFFE9ECEF.toInt(), 0xFF364FC7.toInt(), 0xFFFFFFFF.toInt()),
        AppTheme("betis", "Betis", "💚", 0xFFFFFFFF.toInt(), 0xFFD8F3E3.toInt(), R.drawable.bg_betis, R.drawable.pill_betis, R.drawable.circle_betis, 0xFF00954C.toInt(), 0xFFFFFFFF.toInt(), 0xFF006B35.toInt(), 0xFF00954C.toInt(), 0xFF3E8E63.toInt(), 0xFFFFFFFF.toInt(), 0xFF1B4332.toInt(), 0xFFBFEBD0.toInt(), 0xFF006B35.toInt()),
        AppTheme("neon", "Neón", "⚡", 0xFF0B0221.toInt(), 0xFF1B0A3C.toInt(), R.drawable.bg_neon, R.drawable.pill_neon, R.drawable.circle_neon, 0xFFFF2BD6.toInt(), 0xFFFFFFFF.toInt(), 0xFF00F5FF.toInt(), 0xFFFF2BD6.toInt(), 0xFF9D8DF1.toInt(), 0xFF1A1040.toInt(), 0xFFE0F7FF.toInt(), 0xFF5B1FA8.toInt(), 0xFF00F5FF.toInt()),
        AppTheme("verano", "Verano", "☀️", 0xFFFFF1B8.toInt(), 0xFFFFC971.toInt(), R.drawable.bg_verano, R.drawable.pill_verano, R.drawable.circle_verano, 0xFF0EA5E9.toInt(), 0xFFFFFFFF.toInt(), 0xFFD9480F.toInt(), 0xFFE8590C.toInt(), 0xFFB35C1E.toInt(), 0xFFFFFBEA.toInt(), 0xFF5C3B0D.toInt(), 0xFFFFD43B.toInt(), 0xFF7A3E00.toInt()),
        AppTheme("kawaii", "Kawaii", "🌸", 0xFFFFE3F1.toInt(), 0xFFE8D9FF.toInt(), R.drawable.bg_kawaii, R.drawable.pill_kawaii, R.drawable.circle_kawaii, 0xFFFF7EB6.toInt(), 0xFFFFFFFF.toInt(), 0xFFD6336C.toInt(), 0xFFE64980.toInt(), 0xFFB07BAC.toInt(), 0xFFFFF5FA.toInt(), 0xFF7A3E65.toInt(), 0xFFFFC9E3.toInt(), 0xFFC2255C.toInt()),
        AppTheme("oceano", "Océano", "🌊", 0xFFD6F0FF.toInt(), 0xFF8ED1FC.toInt(), R.drawable.bg_oceano, R.drawable.pill_oceano, R.drawable.circle_oceano, 0xFF0277BD.toInt(), 0xFFFFFFFF.toInt(), 0xFF01579B.toInt(), 0xFF0277BD.toInt(), 0xFF3A7CA5.toInt(), 0xFFF2FAFF.toInt(), 0xFF0B3C5D.toInt(), 0xFFB3E5FC.toInt(), 0xFF01579B.toInt()),
        AppTheme("otono", "Otoño", "🍂", 0xFFF6E7D0.toInt(), 0xFFE4B88A.toInt(), R.drawable.bg_otono, R.drawable.pill_otono, R.drawable.circle_otono, 0xFFB4531A.toInt(), 0xFFFFFFFF.toInt(), 0xFF7C2D0A.toInt(), 0xFF9A3F12.toInt(), 0xFF8F5B3A.toInt(), 0xFFFFF8EE.toInt(), 0xFF4A2A12.toInt(), 0xFFF4C28A.toInt(), 0xFF7C2D0A.toInt()),
        AppTheme("feria", "Feria", "💃", 0xFFFFF4E0.toInt(), 0xFFFFD6D6.toInt(), R.drawable.bg_feria, R.drawable.pill_feria, R.drawable.circle_feria, 0xFFD62828.toInt(), 0xFFFFFFFF.toInt(), 0xFFB71C1C.toInt(), 0xFFD62828.toInt(), 0xFFA4553A.toInt(), 0xFFFFFFFF.toInt(), 0xFF5A1A1A.toInt(), 0xFFFFE08A.toInt(), 0xFFB71C1C.toInt()),
        AppTheme("navidad", "Navidad", "🎄", 0xFF0F3D2E.toInt(), 0xFF145A3B.toInt(), R.drawable.bg_navidad, R.drawable.pill_navidad, R.drawable.circle_navidad, 0xFFD32F2F.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFD54F.toInt(), 0xFFA5D6A7.toInt(), 0xFFF6FFF8.toInt(), 0xFF1B4332.toInt(), 0xFFFFCDD2.toInt(), 0xFFB71C1C.toInt()),
        AppTheme("atardecer", "Atardecer", "🌅", 0xFF4B2A7B.toInt(), 0xFFFF8A5B.toInt(), R.drawable.bg_atardecer, R.drawable.pill_atardecer, R.drawable.circle_atardecer, 0xFFFFD166.toInt(), 0xFF3A1C71.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFE0CC.toInt(), 0xFFFFF3EC.toInt(), 0xFF4A2145.toInt(), 0xFFFFD3B6.toInt(), 0xFF8A2D3B.toInt()),
        AppTheme("bosque", "Bosque", "🌲", 0xFFE6F2E0.toInt(), 0xFFA9D18E.toInt(), R.drawable.bg_bosque, R.drawable.pill_bosque, R.drawable.circle_bosque, 0xFF2F6B2F.toInt(), 0xFFFFFFFF.toInt(), 0xFF1B4D1B.toInt(), 0xFF2F6B2F.toInt(), 0xFF4F7A4F.toInt(), 0xFFF7FBF3.toInt(), 0xFF20401F.toInt(), 0xFFC5E3AF.toInt(), 0xFF1B4D1B.toInt())
    )

    fun get(id: String?): AppTheme = all.firstOrNull { it.id == id } ?: all[0]

    fun current(c: Context): AppTheme =
        get(c.getSharedPreferences("agenda", Context.MODE_PRIVATE).getString("theme", "claro"))

    fun set(c: Context, id: String) {
        c.getSharedPreferences("agenda", Context.MODE_PRIVATE).edit().putString("theme", id).apply()
    }
}

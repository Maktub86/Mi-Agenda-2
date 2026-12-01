package com.miagenda.calendario

import java.time.LocalDate

data class Holiday(val name: String, val local: Boolean)

// Festivos de Andalucía y de Sevilla capital.
// 2026: Decreto 101/2025 (BOJA) y fiestas locales aprobadas por el Ayuntamiento de Sevilla.
// 2027: Decreto 84/2026 (BOJA de 5 de mayo de 2026). Las dos fiestas locales de Sevilla de 2027
//       (Miércoles de Feria y Corpus) son la propuesta del Ayuntamiento, pendientes de confirmar en el BOJA.
object Holidays {
    private val table: Map<String, Holiday> = mapOf(
        // ---- 2026 ----
        "2026-01-01" to Holiday("Año Nuevo", false),
        "2026-01-06" to Holiday("Epifanía del Señor", false),
        "2026-02-28" to Holiday("Día de Andalucía", false),
        "2026-04-02" to Holiday("Jueves Santo", false),
        "2026-04-03" to Holiday("Viernes Santo", false),
        "2026-05-01" to Holiday("Fiesta del Trabajo", false),
        "2026-08-15" to Holiday("Asunción de la Virgen", false),
        "2026-10-12" to Holiday("Fiesta Nacional de España", false),
        "2026-11-02" to Holiday("Todos los Santos (trasladado)", false),
        "2026-12-07" to Holiday("Día de la Constitución (trasladado)", false),
        "2026-12-08" to Holiday("Inmaculada Concepción", false),
        "2026-12-25" to Holiday("Natividad del Señor", false),
        "2026-04-22" to Holiday("Miércoles de Feria", true),
        "2026-06-04" to Holiday("Corpus Christi", true),
        // ---- 2027 ----
        "2027-01-01" to Holiday("Año Nuevo", false),
        "2027-01-06" to Holiday("Epifanía del Señor", false),
        "2027-03-01" to Holiday("Día de Andalucía (trasladado)", false),
        "2027-03-25" to Holiday("Jueves Santo", false),
        "2027-03-26" to Holiday("Viernes Santo", false),
        "2027-05-01" to Holiday("Fiesta del Trabajo", false),
        "2027-08-16" to Holiday("Asunción de la Virgen (trasladado)", false),
        "2027-10-12" to Holiday("Fiesta Nacional de España", false),
        "2027-11-01" to Holiday("Todos los Santos", false),
        "2027-12-06" to Holiday("Día de la Constitución", false),
        "2027-12-08" to Holiday("Inmaculada Concepción", false),
        "2027-12-25" to Holiday("Natividad del Señor", false),
        "2027-04-14" to Holiday("Miércoles de Feria (propuesta)", true),
        "2027-05-27" to Holiday("Corpus Christi (propuesta)", true)
    )

    fun get(d: LocalDate): Holiday? = table[d.toString()]
}

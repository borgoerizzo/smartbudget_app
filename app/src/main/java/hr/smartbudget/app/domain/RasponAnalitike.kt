package hr.smartbudget.app.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** Razdoblje prikazano u Analitici: jedan ciklus (zadano), zadnjih 6 ili 12 ciklusa, ili proizvoljan raspon datuma. */
enum class VrstaRaspona(val naziv: String, val ciklusa: Int) {
    CIKLUS("Ciklus", 1),
    SEST_MJESECI("6 mj.", 6),
    GODINA("Godina", 12),
    PROIZVOLJNO("Raspon", 0),
}

data class RasponAnalitike(
    val vrsta: VrstaRaspona = VrstaRaspona.CIKLUS,
    val od: LocalDate? = null,
    val doDana: LocalDate? = null,
)

object Razdoblja {
    /**
     * Raspon za Analitiku. [odabrani] je ciklus odabran strelicama: 6 mjeseci i godina završavaju njime
     * (zadnjih 6 odnosno 12 ciklusa), proizvoljni raspon je od–do kako ga je korisnik odabrao.
     */
    fun raspon(r: RasponAnalitike, odabrani: Ciklus, cm: CycleManager): Ciklus = when (r.vrsta) {
        VrstaRaspona.CIKLUS -> odabrani
        VrstaRaspona.SEST_MJESECI, VrstaRaspona.GODINA ->
            Ciklus(odabrani.sidro, cm.ciklusZaSidro(odabrani.sidro.minusMonths(r.vrsta.ciklusa - 1L)).pocetak, odabrani.kraj)
        VrstaRaspona.PROIZVOLJNO -> {
            val od = r.od ?: odabrani.pocetak
            val doD = (r.doDana ?: odabrani.kraj).let { if (it.isBefore(od)) od else it }
            Ciklus(YearMonth.from(od), od, doD)
        }
    }

    /** Razdoblje s kojim se uspoređuje: prethodni ciklus, odnosno jednako dugo razdoblje neposredno prije. */
    fun prethodni(r: RasponAnalitike, a: Ciklus, cm: CycleManager): Ciklus = when (r.vrsta) {
        VrstaRaspona.CIKLUS -> cm.ciklusZaSidro(a.sidro.minusMonths(1))
        VrstaRaspona.SEST_MJESECI, VrstaRaspona.GODINA -> {
            val sidro = a.sidro.minusMonths(r.vrsta.ciklusa.toLong())
            Ciklus(sidro, cm.ciklusZaSidro(sidro.minusMonths(r.vrsta.ciklusa - 1L)).pocetak, a.pocetak.minusDays(1))
        }
        VrstaRaspona.PROIZVOLJNO -> {
            val dana = ChronoUnit.DAYS.between(a.pocetak, a.kraj) + 1
            Ciklus(YearMonth.from(a.pocetak.minusDays(dana)), a.pocetak.minusDays(dana), a.pocetak.minusDays(1))
        }
    }
}

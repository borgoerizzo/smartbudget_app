package hr.smartbudget.app

import hr.smartbudget.app.domain.CycleManager
import hr.smartbudget.app.domain.RasponAnalitike
import hr.smartbudget.app.domain.Razdoblja
import hr.smartbudget.app.domain.VrstaRaspona
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class RasponAnalitikeTest {
    private val cm = CycleManager(10)
    private val c = cm.ciklusZaSidro(YearMonth.of(2026, 11))

    @Test
    fun sestMjeseciZavrsavaOdabranimCiklusom() {
        val r = RasponAnalitike(VrstaRaspona.SEST_MJESECI)
        val a = Razdoblja.raspon(r, c, cm)
        assertEquals(cm.ciklusZaSidro(YearMonth.of(2026, 6)).pocetak, a.pocetak)
        assertEquals(c.kraj, a.kraj)
        val p = Razdoblja.prethodni(r, a, cm)
        assertEquals(a.pocetak.minusDays(1), p.kraj)
        assertEquals(cm.ciklusZaSidro(YearMonth.of(2025, 12)).pocetak, p.pocetak)
    }

    @Test
    fun proizvoljniRasponIJednakoDugoPrije() {
        val r = RasponAnalitike(VrstaRaspona.PROIZVOLJNO, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 10))
        val a = Razdoblja.raspon(r, c, cm)
        assertEquals(10, a.brojDana)
        val p = Razdoblja.prethodni(r, a, cm)
        assertEquals(LocalDate.of(2026, 2, 19), p.pocetak)
        assertEquals(LocalDate.of(2026, 2, 28), p.kraj)
    }

    @Test
    fun ciklusOstajeIsti() {
        val r = RasponAnalitike()
        assertEquals(c, Razdoblja.raspon(r, c, cm))
        assertEquals(cm.ciklusZaSidro(YearMonth.of(2026, 10)), Razdoblja.prethodni(r, c, cm))
    }
}

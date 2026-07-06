package br.com.doevida.domain.donation

import br.com.doevida.domain.model.Sex
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DonationEligibilityCalculatorTest {

    private val calculator = DonationEligibilityCalculator()
    private val today = LocalDate.of(2026, 7, 6)

    @Test
    fun `given no donations when evaluating then donor is eligible today`() {
        val result = calculator.evaluate(Sex.MALE, emptyList(), today)

        assertTrue(result.isEligible)
        assertEquals(today, result.eligibleFrom)
        assertEquals(0, result.daysUntilEligible)
    }

    @Test
    fun `given male donor when 59 days since last donation then not eligible with 1 day remaining`() {
        val lastDonation = today.minusDays(59)

        val result = calculator.evaluate(Sex.MALE, listOf(lastDonation), today)

        assertFalse(result.isEligible)
        assertEquals(today.plusDays(1), result.eligibleFrom)
        assertEquals(1, result.daysUntilEligible)
    }

    @Test
    fun `given male donor when exactly 60 days since last donation then eligible`() {
        val lastDonation = today.minusDays(60)

        val result = calculator.evaluate(Sex.MALE, listOf(lastDonation), today)

        assertTrue(result.isEligible)
        assertEquals(0, result.daysUntilEligible)
    }

    @Test
    fun `given female donor when 89 days since last donation then not eligible with 1 day remaining`() {
        val lastDonation = today.minusDays(89)

        val result = calculator.evaluate(Sex.FEMALE, listOf(lastDonation), today)

        assertFalse(result.isEligible)
        assertEquals(1, result.daysUntilEligible)
    }

    @Test
    fun `given female donor when exactly 90 days since last donation then eligible`() {
        val lastDonation = today.minusDays(90)

        val result = calculator.evaluate(Sex.FEMALE, listOf(lastDonation), today)

        assertTrue(result.isEligible)
    }

    @Test
    fun `given male donor with 4 donations in rolling year when interval passed then blocked by annual cap`() {
        val donations = listOf(
            LocalDate.of(2025, 8, 1),
            LocalDate.of(2025, 10, 1),
            LocalDate.of(2025, 12, 1),
            LocalDate.of(2026, 2, 1),
        )

        val result = calculator.evaluate(Sex.MALE, donations, today)

        assertFalse(result.isEligible)
        // Libera quando a 4ª doação mais recente (2025-08-01) sair da janela de 365 dias.
        assertEquals(LocalDate.of(2026, 8, 1), result.eligibleFrom)
        assertEquals(26, result.daysUntilEligible)
    }

    @Test
    fun `given female donor with 3 donations in rolling year then blocked until oldest leaves the window`() {
        val donations = listOf(
            LocalDate.of(2025, 9, 10),
            LocalDate.of(2025, 12, 10),
            LocalDate.of(2026, 3, 10),
        )

        val result = calculator.evaluate(Sex.FEMALE, donations, today)

        assertFalse(result.isEligible)
        assertEquals(LocalDate.of(2026, 9, 10), result.eligibleFrom)
        assertEquals(66, result.daysUntilEligible)
    }

    @Test
    fun `given donation exactly 365 days ago then it is out of the rolling window`() {
        val donations = listOf(
            today.minusDays(365),
            LocalDate.of(2026, 1, 5),
            LocalDate.of(2026, 3, 5),
            LocalDate.of(2026, 5, 5),
        )

        val result = calculator.evaluate(Sex.MALE, donations, today)

        // 3 doações na janela (limite 4) e intervalo de 60 dias vencido em 2026-07-04.
        assertTrue(result.isEligible)
    }

    @Test
    fun `given unsorted donation dates then most recent one drives the interval`() {
        val donations = listOf(
            LocalDate.of(2026, 1, 10),
            LocalDate.of(2026, 6, 20),
        )

        val result = calculator.evaluate(Sex.MALE, donations, today)

        assertFalse(result.isEligible)
        assertEquals(LocalDate.of(2026, 8, 19), result.eligibleFrom)
        assertEquals(44, result.daysUntilEligible)
    }
}

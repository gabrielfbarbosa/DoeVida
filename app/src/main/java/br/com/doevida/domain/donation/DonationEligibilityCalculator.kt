package br.com.doevida.domain.donation

import br.com.doevida.domain.model.Sex
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Regras do Ministério da Saúde para doação de sangue:
 * homens aguardam 60 dias entre doações e doam no máximo 4x a cada 12 meses;
 * mulheres aguardam 90 dias e doam no máximo 3x a cada 12 meses.
 * A janela de 12 meses é móvel (rolling), não o ano-calendário.
 *
 * Kotlin puro (JSR-330 apenas): testável na JVM sem Android — ver
 * DonationEligibilityCalculatorTest.
 */
class DonationEligibilityCalculator @Inject constructor() {

    fun evaluate(sex: Sex, donationDates: List<LocalDate>, today: LocalDate): EligibilityResult {
        if (donationDates.isEmpty()) {
            return EligibilityResult(isEligible = true, eligibleFrom = today, daysUntilEligible = 0)
        }

        val mostRecentFirst = donationDates.sortedDescending()
        val intervalDays = when (sex) {
            Sex.MALE -> 60L
            Sex.FEMALE -> 90L
        }
        val maxPerRollingYear = when (sex) {
            Sex.MALE -> 4
            Sex.FEMALE -> 3
        }

        val eligibleByInterval = mostRecentFirst.first().plusDays(intervalDays)

        // Uma doação sai da janela móvel exatos 365 dias depois de feita. Quando a
        // enésima (= limite anual) mais recente sai, abre vaga para doar de novo —
        // por isso a data de liberação do limite é a dela + 365.
        val inRollingYear = mostRecentFirst.filter { it.isAfter(today.minusDays(365)) }
        val eligibleByAnnualCap = if (inRollingYear.size >= maxPerRollingYear) {
            inRollingYear[maxPerRollingYear - 1].plusDays(365)
        } else {
            null
        }

        val eligibleFrom = maxOf(eligibleByInterval, eligibleByAnnualCap ?: eligibleByInterval)
        val isEligible = !eligibleFrom.isAfter(today)
        return EligibilityResult(
            isEligible = isEligible,
            eligibleFrom = if (isEligible) today else eligibleFrom,
            daysUntilEligible = if (isEligible) 0 else ChronoUnit.DAYS.between(today, eligibleFrom),
        )
    }
}

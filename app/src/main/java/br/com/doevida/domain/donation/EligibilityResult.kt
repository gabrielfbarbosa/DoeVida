package br.com.doevida.domain.donation

import java.time.LocalDate

data class EligibilityResult(
    val isEligible: Boolean,
    /** Hoje, se o doador já está apto; senão, a primeira data em que poderá doar. */
    val eligibleFrom: LocalDate,
    /** Zero quando apto; senão, quantos dias faltam a partir de hoje. */
    val daysUntilEligible: Long,
)

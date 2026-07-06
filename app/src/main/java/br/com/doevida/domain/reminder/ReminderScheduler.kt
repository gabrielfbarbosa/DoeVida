package br.com.doevida.domain.reminder

import java.time.LocalDate

/**
 * Porta do domínio para agendamento de lembretes: o domínio expressa a intenção
 * ("avise quando estiver apto"), a implementação com WorkManager vive no data.
 */
interface ReminderScheduler {

    fun scheduleEligibilityReminder(eligibleFrom: LocalDate)

    fun cancelEligibilityReminder()
}

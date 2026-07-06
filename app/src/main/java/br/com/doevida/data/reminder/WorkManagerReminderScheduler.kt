package br.com.doevida.data.reminder

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import br.com.doevida.domain.reminder.ReminderScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

class WorkManagerReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val clock: Clock,
) : ReminderScheduler {

    override fun scheduleEligibilityReminder(eligibleFrom: LocalDate) {
        // Notifica às 9h locais do dia da liberação: cedo o bastante para o doador
        // planejar a ida ao hemocentro no mesmo dia, tarde o bastante para não acordar ninguém.
        val triggerAt = eligibleFrom.atTime(LocalTime.of(9, 0)).atZone(clock.zone).toInstant()
        val delay = Duration.between(clock.instant(), triggerAt)
        if (delay.isNegative || delay.isZero) return

        val request = OneTimeWorkRequestBuilder<EligibilityReminderWorker>()
            .setInitialDelay(delay)
            .build()
        // REPLACE: existe no máximo um lembrete válido por vez; cada recomputação
        // do status reagenda por cima do anterior, mantendo a operação idempotente.
        WorkManager.getInstance(context)
            .enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    override fun cancelEligibilityReminder() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    private companion object {
        const val WORK_NAME = "eligibility_reminder"
    }
}

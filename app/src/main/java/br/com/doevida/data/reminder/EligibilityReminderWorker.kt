package br.com.doevida.data.reminder

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import br.com.doevida.R
import br.com.doevida.data.notification.DonationNotifier
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class EligibilityReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        DonationNotifier.show(
            context = applicationContext,
            title = applicationContext.getString(R.string.notification_eligible_title),
            text = applicationContext.getString(R.string.notification_eligible_text),
            notificationId = DonationNotifier.ELIGIBILITY_NOTIFICATION_ID,
        )
        return Result.success()
    }
}

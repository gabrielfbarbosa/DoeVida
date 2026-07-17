package br.com.doevida.data.notification

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import br.com.doevida.MainActivity
import br.com.doevida.R

// Ponto único de exibição de notificações — usado pelo lembrete do WorkManager
// e pelo push do FCM, para canal e aparência ficarem consistentes.
object DonationNotifier {

    const val ELIGIBILITY_NOTIFICATION_ID = 1
    const val PUSH_NOTIFICATION_ID = 2

    private const val CHANNEL_ID = "eligibility_reminders"

    // areNotificationsEnabled() já cobre a permissão POST_NOTIFICATIONS (33+) e o
    // toggle de notificações nas versões anteriores — daí a supressão do lint.
    @SuppressLint("MissingPermission")
    fun show(context: Context, title: String, text: String, notificationId: Int) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return

        val channel = NotificationChannelCompat
            .Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_HIGH)
            .setName(context.getString(R.string.notification_channel_name))
            .build()
        manager.createNotificationChannel(channel)

        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()
        manager.notify(notificationId, notification)
    }
}

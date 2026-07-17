package br.com.doevida.data.push

import br.com.doevida.R
import br.com.doevida.data.notification.DonationNotifier
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class DoeVidaMessagingService : FirebaseMessagingService() {

    // O token identifica este aparelho para push direcionado. Sem backend próprio
    // ainda, não há para onde enviá-lo — campanhas do console usam tópicos/broadcast,
    // que funcionam sem registro manual.
    override fun onNewToken(token: String) = Unit

    // Só é chamado com o app em primeiro plano; em background, mensagens de
    // notificação do console são exibidas pelo próprio sistema.
    override fun onMessageReceived(message: RemoteMessage) {
        val notification = message.notification ?: return
        DonationNotifier.show(
            context = this,
            title = notification.title ?: getString(R.string.app_name),
            text = notification.body.orEmpty(),
            notificationId = DonationNotifier.PUSH_NOTIFICATION_ID,
        )
    }
}

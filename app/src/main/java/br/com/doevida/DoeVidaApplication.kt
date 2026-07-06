package br.com.doevida

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

// Raiz do grafo do Hilt: é a partir daqui que os @Modules ficam visíveis
// para Activities (@AndroidEntryPoint) e ViewModels (@HiltViewModel).
@HiltAndroidApp
class DoeVidaApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    // Inicialização on-demand do WorkManager com a factory do Hilt, para que
    // Workers anotados com @HiltWorker recebam dependências injetadas.
    // O inicializador automático é removido no AndroidManifest.
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()
}

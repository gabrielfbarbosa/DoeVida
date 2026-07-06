package br.com.doevida

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Raiz do grafo do Hilt: é a partir daqui que os @Modules ficam visíveis
// para Activities (@AndroidEntryPoint) e ViewModels (@HiltViewModel).
@HiltAndroidApp
class DoeVidaApplication : Application()

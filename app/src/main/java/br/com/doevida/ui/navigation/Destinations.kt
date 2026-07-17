package br.com.doevida.ui.navigation

import kotlinx.serialization.Serializable

// Rotas type-safe (Navigation 2.8+): objetos serializáveis no lugar de strings —
// erro de rota vira erro de compilação, não crash em runtime.
@Serializable
data object RegistrationDestination

@Serializable
data object BloodCentersDestination

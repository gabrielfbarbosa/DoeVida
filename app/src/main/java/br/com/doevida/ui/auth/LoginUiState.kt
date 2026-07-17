package br.com.doevida.ui.auth

import br.com.doevida.domain.model.AuthError

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isRegisterMode: Boolean = false,
    val isLoading: Boolean = false,
    val error: AuthError? = null,
) {
    val isFormValid: Boolean
        get() = email.contains('@') && password.length >= MIN_PASSWORD_LENGTH

    companion object {
        // Mínimo exigido pelo Firebase Auth; validar antes evita uma ida à rede
        // que falharia de qualquer jeito.
        const val MIN_PASSWORD_LENGTH = 6
    }
}

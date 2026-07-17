package br.com.doevida.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.doevida.domain.model.AuthException
import br.com.doevida.domain.repository.AuthRepository
import br.com.doevida.domain.repository.DonationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val donationRepository: DonationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, error = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, error = null) }
    }

    fun onToggleMode() {
        _uiState.update { it.copy(isRegisterMode = !it.isRegisterMode, error = null) }
    }

    fun onSubmit() {
        val state = _uiState.value
        if (!state.isFormValid || state.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                if (state.isRegisterMode) {
                    authRepository.signUp(state.email.trim(), state.password)
                } else {
                    authRepository.signIn(state.email.trim(), state.password)
                }
                // Reinstalou o app? Puxa o histórico da nuvem para o Room local.
                donationRepository.restoreFromCloud()
                // Sem navegação aqui: o gate no MainActivity observa o estado de
                // autenticação e troca para o app principal sozinho.
                //
                // Reset obrigatório: este ViewModel é escopado à Activity e sobrevive
                // ao logout — sem isso, um novo login encontraria isLoading=true preso
                // (botão desabilitado) e as credenciais anteriores ainda em memória.
                _uiState.value = LoginUiState()
            } catch (e: AuthException) {
                _uiState.update { it.copy(isLoading = false, error = e.error) }
            }
        }
    }
}

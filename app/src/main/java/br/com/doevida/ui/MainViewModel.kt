package br.com.doevida.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.doevida.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface AuthUiState {
    /** Primeira emissão do Firebase ainda não chegou — evita piscar a tela de login. */
    data object Loading : AuthUiState
    data object LoggedOut : AuthUiState
    data object LoggedIn : AuthUiState
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    // WhileSubscribed(5000): o upstream sobrevive a mudanças de configuração
    // (rotação ≈ re-inscrição rápida) mas para quando o app sai de cena de verdade.
    val authState: StateFlow<AuthUiState> = authRepository.currentUser
        .map { user -> if (user == null) AuthUiState.LoggedOut else AuthUiState.LoggedIn }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AuthUiState.Loading,
        )

    fun signOut() {
        authRepository.signOut()
    }
}

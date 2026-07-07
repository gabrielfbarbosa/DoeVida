package br.com.doevida.ui.bloodcenters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.doevida.domain.model.BrazilianState
import br.com.doevida.domain.repository.BloodCenterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class BloodCentersViewModel @Inject constructor(
    private val bloodCenterRepository: BloodCenterRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BloodCentersUiState())
    val uiState: StateFlow<BloodCentersUiState> = _uiState.asStateFlow()

    fun onStateSelect(state: BrazilianState) {
        _uiState.update { it.copy(selectedState = state) }
        search(state)
    }

    fun onRetry() {
        _uiState.value.selectedState?.let(::search)
    }

    private fun search(state: BrazilianState) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, hasError = false) }
            try {
                val centers = bloodCenterRepository.findByState(state)
                _uiState.update {
                    it.copy(isLoading = false, hasSearched = true, bloodCenters = centers)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Rede falha de muitos jeitos (sem conexão, HTTP 5xx, parse); para o
                // usuário é tudo "não deu para carregar" + retry, então tratamos igual.
                _uiState.update {
                    it.copy(isLoading = false, hasSearched = true, hasError = true)
                }
            }
        }
    }
}

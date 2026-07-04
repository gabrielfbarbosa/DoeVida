package br.com.doevida.ui.registration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.doevida.data.local.DoeVidaDatabase
import br.com.doevida.data.local.Donation
import br.com.doevida.data.local.DonationDao
import java.time.LocalDate
import br.com.doevida.domain.model.BloodType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Fase 1: o ViewModel fala direto com o DAO. O Repository entre eles chega na Fase 2,
// junto com o Hilt — mantenha a comparação em mente ao revisar aquele diff.
class RegistrationViewModel(
    private val donationDao: DonationDao,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    init {
        refreshDonations()
    }

    fun onDonorNameChange(name: String) {
        _uiState.update { it.copy(donorName = name) }
    }

    fun onBloodTypeSelect(bloodType: BloodType) {
        _uiState.update { it.copy(bloodType = bloodType) }
    }

    fun onDonationDateSelect(date: LocalDate) {
        _uiState.update { it.copy(donationDate = date) }
    }

    fun onSaveClick() {
        val state = _uiState.value
        if (!state.isFormValid || state.isSaving) return

        // Room proíbe I/O na main thread, então o mínimo de coroutine (suspend +
        // viewModelScope) já é necessário aqui; a reatividade de verdade fica pra Fase 2.
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            donationDao.insert(
                Donation(
                    donorName = state.donorName.trim(),
                    bloodType = requireNotNull(state.bloodType),
                    donationDate = requireNotNull(state.donationDate),
                ),
            )
            // Recarga manual: sem Flow reativo, o banco não avisa que mudou.
            val donations = donationDao.getAll()
            _uiState.update {
                it.copy(
                    donations = donations,
                    donorName = "",
                    bloodType = null,
                    donationDate = null,
                    isSaving = false,
                )
            }
        }
    }

    private fun refreshDonations() {
        viewModelScope.launch {
            val donations = donationDao.getAll()
            _uiState.update { it.copy(donations = donations) }
        }
    }

    companion object {
        // Factory manual: sem DI, alguém precisa saber construir o ViewModel com o DAO.
        // Na Fase 2 o @HiltViewModel elimina isto por completo.
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = requireNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                RegistrationViewModel(DoeVidaDatabase.getInstance(application).donationDao())
            }
        }
    }
}

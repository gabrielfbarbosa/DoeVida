package br.com.doevida.ui.registration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.doevida.data.local.Donation
import br.com.doevida.domain.donation.DonationEligibilityCalculator
import br.com.doevida.domain.model.BloodType
import br.com.doevida.domain.model.Sex
import br.com.doevida.domain.reminder.ReminderScheduler
import br.com.doevida.domain.repository.DonationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Fase 2: o Hilt constrói este ViewModel (adeus Factory manual) e injeta a abstração
// DonationRepository — o ViewModel não conhece mais Room nem DAO.
@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val donationRepository: DonationRepository,
    private val eligibilityCalculator: DonationEligibilityCalculator,
    private val reminderScheduler: ReminderScheduler,
    private val clock: Clock,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    init {
        // Coleta contínua: o Room re-emite a lista a cada mudança no banco, então
        // este único collect substitui todas as recargas manuais da Fase 1.
        viewModelScope.launch {
            donationRepository.observeDonations().collect { donations ->
                val eligibility = computeEligibility(donations)
                // Cada recomputação sincroniza o lembrete: agenda quando há carência,
                // cancela quando o doador já está apto (operação idempotente).
                if (eligibility != null && !eligibility.isEligible) {
                    reminderScheduler.scheduleEligibilityReminder(eligibility.eligibleFrom)
                } else {
                    reminderScheduler.cancelEligibilityReminder()
                }
                _uiState.update { it.copy(donations = donations, eligibility = eligibility) }
            }
        }
    }

    // Identidade real de usuário só chega com o Auth (restante da Fase 3); até lá,
    // o status exibido é o do doador do registro mais recente, considerando todo
    // o histórico registrado com o mesmo nome.
    private fun computeEligibility(donations: List<Donation>): EligibilityUiModel? {
        val latest = donations.firstOrNull() ?: return null
        val donorHistory = donations
            .filter { it.donorName.equals(latest.donorName, ignoreCase = true) }
            .map { it.donationDate }
        val result = eligibilityCalculator.evaluate(latest.sex, donorHistory, LocalDate.now(clock))
        return EligibilityUiModel(
            donorName = latest.donorName,
            isEligible = result.isEligible,
            eligibleFrom = result.eligibleFrom,
            daysUntilEligible = result.daysUntilEligible,
        )
    }

    fun onDonorNameChange(name: String) {
        _uiState.update { it.copy(donorName = name) }
    }

    fun onSexSelect(sex: Sex) {
        _uiState.update { it.copy(sex = sex) }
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

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            donationRepository.addDonation(
                Donation(
                    donorName = state.donorName.trim(),
                    sex = requireNotNull(state.sex),
                    bloodType = requireNotNull(state.bloodType),
                    donationDate = requireNotNull(state.donationDate),
                ),
            )
            // Nenhuma recarga aqui: o collect do init recebe a lista nova sozinho.
            _uiState.update {
                it.copy(
                    donorName = "",
                    sex = null,
                    bloodType = null,
                    donationDate = null,
                    isSaving = false,
                )
            }
        }
    }
}

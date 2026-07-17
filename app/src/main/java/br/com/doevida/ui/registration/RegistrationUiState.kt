package br.com.doevida.ui.registration

import br.com.doevida.data.local.Donation
import br.com.doevida.domain.model.BloodType
import br.com.doevida.domain.model.Sex
import java.time.LocalDate

data class RegistrationUiState(
    val donorName: String = "",
    val sex: Sex? = null,
    val bloodType: BloodType? = null,
    val donationDate: LocalDate? = null,
    val donations: List<Donation> = emptyList(),
    val eligibility: EligibilityUiModel? = null,
    val isSaving: Boolean = false,
) {
    val isFormValid: Boolean
        get() = donorName.isNotBlank() && sex != null && bloodType != null && donationDate != null
}

data class EligibilityUiModel(
    val donorName: String,
    val isEligible: Boolean,
    val eligibleFrom: LocalDate,
    val daysUntilEligible: Long,
)

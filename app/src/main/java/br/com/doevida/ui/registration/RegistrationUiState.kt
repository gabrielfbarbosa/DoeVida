package br.com.doevida.ui.registration

import br.com.doevida.data.local.Donation
import br.com.doevida.domain.model.BloodType
import java.time.LocalDate

data class RegistrationUiState(
    val donorName: String = "",
    val bloodType: BloodType? = null,
    val donationDate: LocalDate? = null,
    val donations: List<Donation> = emptyList(),
    val isSaving: Boolean = false,
) {
    val isFormValid: Boolean
        get() = donorName.isNotBlank() && bloodType != null && donationDate != null
}

package br.com.doevida.ui.bloodcenters

import br.com.doevida.domain.model.BloodCenter
import br.com.doevida.domain.model.BrazilianState

data class BloodCentersUiState(
    val selectedState: BrazilianState? = null,
    val isLoading: Boolean = false,
    val hasError: Boolean = false,
    val hasSearched: Boolean = false,
    val bloodCenters: List<BloodCenter> = emptyList(),
)

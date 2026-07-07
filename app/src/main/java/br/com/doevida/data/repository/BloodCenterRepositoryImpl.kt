package br.com.doevida.data.repository

import br.com.doevida.data.remote.CnesApiService
import br.com.doevida.data.remote.toDomain
import br.com.doevida.domain.model.BloodCenter
import br.com.doevida.domain.model.BrazilianState
import br.com.doevida.domain.repository.BloodCenterRepository
import javax.inject.Inject

class BloodCenterRepositoryImpl @Inject constructor(
    private val cnesApiService: CnesApiService,
) : BloodCenterRepository {

    override suspend fun findByState(state: BrazilianState): List<BloodCenter> =
        cnesApiService.getBloodCenters(stateCode = state.ibgeCode)
            .establishments
            .map { it.toDomain() }
            .sortedBy { it.name }
}

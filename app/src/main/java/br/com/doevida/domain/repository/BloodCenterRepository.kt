package br.com.doevida.domain.repository

import br.com.doevida.domain.model.BloodCenter
import br.com.doevida.domain.model.BrazilianState

interface BloodCenterRepository {

    suspend fun findByState(state: BrazilianState): List<BloodCenter>
}

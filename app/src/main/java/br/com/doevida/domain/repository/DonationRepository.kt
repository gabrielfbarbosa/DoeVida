package br.com.doevida.domain.repository

import br.com.doevida.data.local.Donation
import kotlinx.coroutines.flow.Flow

/**
 * Porta do domínio para persistência: o ViewModel passa a depender desta abstração,
 * não do Room. Na Fase 4, Donation será dividido em modelo de domínio + entity com
 * mapeamento; por ora a entity circula entre camadas para manter o foco em Flow + DI.
 */
interface DonationRepository {

    fun observeDonations(): Flow<List<Donation>>

    suspend fun addDonation(donation: Donation)

    /** Puxa o histórico da nuvem para o banco local (ex.: app recém-instalado). */
    suspend fun restoreFromCloud()
}

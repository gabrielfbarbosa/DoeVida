package br.com.doevida.data.repository

import br.com.doevida.data.local.Donation
import br.com.doevida.data.local.DonationDao
import br.com.doevida.data.remote.DonationRemoteDataSource
import br.com.doevida.domain.repository.DonationRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

// Room é a fonte de verdade (offline-first); o Firestore é um espelho por
// usuário para backup e reinstalação — a UI nunca lê da nuvem diretamente.
class DonationRepositoryImpl @Inject constructor(
    private val donationDao: DonationDao,
    private val remoteDataSource: DonationRemoteDataSource,
) : DonationRepository {

    override fun observeDonations(): Flow<List<Donation>> = donationDao.observeAll()

    override suspend fun addDonation(donation: Donation) {
        donationDao.insert(donation)
        remoteDataSource.backup(donation)
    }

    // Simplificação deliberada: só restaura quando o banco local está vazio.
    // Merge bidirecional com deduplicação fica para quando o app tiver
    // edição/exclusão de doações — hoje não há o que conflitar.
    override suspend fun restoreFromCloud() {
        if (donationDao.count() > 0) return
        try {
            remoteDataSource.fetchAll().forEach { donationDao.insert(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Best-effort: sem rede, o restore falha em silêncio e o app segue
            // funcional com os dados locais.
        }
    }
}

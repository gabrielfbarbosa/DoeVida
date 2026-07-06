package br.com.doevida.data.repository

import br.com.doevida.data.local.Donation
import br.com.doevida.data.local.DonationDao
import br.com.doevida.domain.repository.DonationRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class DonationRepositoryImpl @Inject constructor(
    private val donationDao: DonationDao,
) : DonationRepository {

    override fun observeDonations(): Flow<List<Donation>> = donationDao.observeAll()

    override suspend fun addDonation(donation: Donation) = donationDao.insert(donation)
}

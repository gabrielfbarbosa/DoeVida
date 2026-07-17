package br.com.doevida.di

import br.com.doevida.data.auth.FirebaseAuthRepository
import br.com.doevida.data.repository.BloodCenterRepositoryImpl
import br.com.doevida.data.repository.DonationRepositoryImpl
import br.com.doevida.domain.repository.AuthRepository
import br.com.doevida.domain.repository.BloodCenterRepository
import br.com.doevida.domain.repository.DonationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    // @Binds em vez de @Provides: só liga interface → implementação, sem corpo de
    // função — o Dagger gera menos código e a intenção fica explícita.
    @Binds
    @Singleton
    fun bindDonationRepository(impl: DonationRepositoryImpl): DonationRepository

    @Binds
    @Singleton
    fun bindBloodCenterRepository(impl: BloodCenterRepositoryImpl): BloodCenterRepository

    @Binds
    @Singleton
    fun bindAuthRepository(impl: FirebaseAuthRepository): AuthRepository
}

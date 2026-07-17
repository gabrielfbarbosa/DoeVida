package br.com.doevida.di

import android.content.Context
import androidx.room.Room
import br.com.doevida.data.local.DoeVidaDatabase
import br.com.doevida.data.local.DonationDao
import br.com.doevida.data.local.MIGRATION_1_2
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    // O @Singleton do Hilt substitui o singleton manual (companion + @Volatile +
    // synchronized) que a Fase 1 mantinha dentro do DoeVidaDatabase.
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): DoeVidaDatabase =
        Room.databaseBuilder(context, DoeVidaDatabase::class.java, "doevida.db")
            .addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    fun provideDonationDao(database: DoeVidaDatabase): DonationDao = database.donationDao()
}

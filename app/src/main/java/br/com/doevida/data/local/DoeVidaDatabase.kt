package br.com.doevida.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

// exportSchema desligado enquanto não versionamos migrações; volta a true quando
// o schema precisar evoluir, junto com o diretório de schemas no Git.
// A construção (e o ciclo de vida singleton) agora é responsabilidade do Hilt,
// no di/DatabaseModule — compare com o companion object que existia na Fase 1.
@Database(entities = [Donation::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class DoeVidaDatabase : RoomDatabase() {

    abstract fun donationDao(): DonationDao
}

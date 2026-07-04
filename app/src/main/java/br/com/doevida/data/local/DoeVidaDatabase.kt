package br.com.doevida.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

// exportSchema desligado enquanto não versionamos migrações; volta a true quando
// o schema precisar evoluir (Fase 2+), junto com o diretório de schemas no Git.
@Database(entities = [Donation::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class DoeVidaDatabase : RoomDatabase() {

    abstract fun donationDao(): DonationDao

    companion object {

        @Volatile
        private var instance: DoeVidaDatabase? = null

        // Singleton manual (double-checked locking): é exatamente este boilerplate
        // que o Hilt elimina na Fase 2 — mantido aqui para a comparação ser visível.
        fun getInstance(context: Context): DoeVidaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DoeVidaDatabase::class.java,
                    "doevida.db",
                ).build().also { instance = it }
            }
    }
}

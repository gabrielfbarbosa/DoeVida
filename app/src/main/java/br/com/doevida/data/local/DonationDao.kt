package br.com.doevida.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface DonationDao {

    @Insert
    suspend fun insert(donation: Donation)

    // Consulta one-shot de propósito (Fase 1): quem chama precisa recarregar a lista
    // manualmente após cada insert. A Fase 2 troca por Flow<List<Donation>> reativo.
    @Query("SELECT * FROM donations ORDER BY donationDate DESC, id DESC")
    suspend fun getAll(): List<Donation>
}

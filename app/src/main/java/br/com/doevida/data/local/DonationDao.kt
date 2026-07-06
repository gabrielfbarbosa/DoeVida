package br.com.doevida.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DonationDao {

    @Insert
    suspend fun insert(donation: Donation)

    // Flow reativo: o Room re-emite a lista a cada mudança na tabela, então a UI
    // se atualiza sozinha — sem as recargas manuais que a Fase 1 fazia.
    @Query("SELECT * FROM donations ORDER BY donationDate DESC, id DESC")
    fun observeAll(): Flow<List<Donation>>

    // Consulta one-shot da Fase 1 — removida no próximo commit, quando o ViewModel
    // migrar para o caminho reativo (refactor expand & contract).
    @Query("SELECT * FROM donations ORDER BY donationDate DESC, id DESC")
    suspend fun getAll(): List<Donation>
}

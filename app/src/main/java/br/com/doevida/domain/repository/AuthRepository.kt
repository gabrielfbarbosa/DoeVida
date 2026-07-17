package br.com.doevida.domain.repository

import br.com.doevida.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    /** Emite o usuário atual e re-emite a cada login/logout. */
    val currentUser: Flow<AuthUser?>

    suspend fun signIn(email: String, password: String)

    suspend fun signUp(email: String, password: String)

    fun signOut()
}

package br.com.doevida.data.auth

import br.com.doevida.domain.model.AuthError
import br.com.doevida.domain.model.AuthException
import br.com.doevida.domain.model.AuthUser
import br.com.doevida.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
) : AuthRepository {

    // callbackFlow adapta a API de listener do Firebase para Flow; o listener é
    // registrado ao coletar e removido no awaitClose (sem vazamento).
    override val currentUser: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.toDomain())
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override suspend fun signIn(email: String, password: String) {
        translateErrors { firebaseAuth.signInWithEmailAndPassword(email, password).await() }
    }

    override suspend fun signUp(email: String, password: String) {
        translateErrors { firebaseAuth.createUserWithEmailAndPassword(email, password).await() }
    }

    override fun signOut() {
        firebaseAuth.signOut()
    }

    // WEAK_PASSWORD antes de INVALID_CREDENTIALS: no SDK do Firebase, a exceção de
    // senha fraca é subclasse da de credenciais inválidas — a ordem dos catches importa.
    private suspend fun <T> translateErrors(block: suspend () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: FirebaseAuthWeakPasswordException) {
        throw AuthException(AuthError.WEAK_PASSWORD)
    } catch (e: FirebaseAuthInvalidCredentialsException) {
        throw AuthException(AuthError.INVALID_CREDENTIALS)
    } catch (e: FirebaseAuthInvalidUserException) {
        throw AuthException(AuthError.INVALID_CREDENTIALS)
    } catch (e: FirebaseAuthUserCollisionException) {
        throw AuthException(AuthError.EMAIL_ALREADY_IN_USE)
    } catch (e: Exception) {
        throw AuthException(AuthError.GENERIC)
    }

    private fun FirebaseUser.toDomain() = AuthUser(uid = uid, email = email)
}

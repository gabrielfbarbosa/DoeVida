package br.com.doevida.data.remote

import br.com.doevida.data.local.Donation
import br.com.doevida.domain.model.BloodType
import br.com.doevida.domain.model.Sex
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

class DonationRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth,
) {

    // Sem await() de propósito: o Firestore grava primeiro no cache local e
    // sincroniza quando houver rede — aguardar o ack do servidor travaria o
    // fluxo de salvar quando o aparelho estiver offline.
    fun backup(donation: Donation) {
        userDonations()?.add(donation.toFirestoreMap())
    }

    suspend fun fetchAll(): List<Donation> {
        val collection = userDonations() ?: return emptyList()
        return collection.get().await().documents.mapNotNull { document ->
            // Documento malformado é pulado em vez de derrubar o restore inteiro.
            runCatching {
                Donation(
                    donorName = requireNotNull(document.getString(FIELD_DONOR_NAME)),
                    sex = Sex.valueOf(requireNotNull(document.getString(FIELD_SEX))),
                    bloodType = BloodType.valueOf(requireNotNull(document.getString(FIELD_BLOOD_TYPE))),
                    donationDate = LocalDate.ofEpochDay(requireNotNull(document.getLong(FIELD_DATE))),
                )
            }.getOrNull()
        }
    }

    // Escopo por usuário: users/{uid}/donations — as regras de segurança do
    // Firestore garantem que cada usuário só lê e escreve o próprio subcaminho.
    private fun userDonations() = firebaseAuth.currentUser?.uid?.let { uid ->
        firestore.collection(USERS_COLLECTION).document(uid).collection(DONATIONS_COLLECTION)
    }

    private fun Donation.toFirestoreMap() = mapOf(
        FIELD_DONOR_NAME to donorName,
        FIELD_SEX to sex.name,
        FIELD_BLOOD_TYPE to bloodType.name,
        FIELD_DATE to donationDate.toEpochDay(),
    )

    private companion object {
        const val USERS_COLLECTION = "users"
        const val DONATIONS_COLLECTION = "donations"
        const val FIELD_DONOR_NAME = "donorName"
        const val FIELD_SEX = "sex"
        const val FIELD_BLOOD_TYPE = "bloodType"
        const val FIELD_DATE = "donationDateEpochDay"
    }
}

package br.com.doevida.domain.model

data class BloodCenter(
    val cnesCode: Long,
    val name: String,
    val address: String,
    val neighborhood: String?,
    val phone: String?,
    val openingHours: String?,
    val latitude: Double?,
    val longitude: Double?,
)

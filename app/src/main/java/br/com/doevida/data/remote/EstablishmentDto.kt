package br.com.doevida.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EstablishmentsResponse(
    @SerialName("estabelecimentos") val establishments: List<EstablishmentDto> = emptyList(),
)

// Quase tudo é anulável de propósito: o CNES é preenchido manualmente pelos
// estabelecimentos e vem com lacunas; o mapper decide os fallbacks.
@Serializable
data class EstablishmentDto(
    @SerialName("codigo_cnes") val cnesCode: Long,
    @SerialName("nome_razao_social") val corporateName: String? = null,
    @SerialName("nome_fantasia") val tradeName: String? = null,
    @SerialName("endereco_estabelecimento") val street: String? = null,
    @SerialName("numero_estabelecimento") val number: String? = null,
    @SerialName("bairro_estabelecimento") val neighborhood: String? = null,
    @SerialName("numero_telefone_estabelecimento") val phone: String? = null,
    @SerialName("descricao_turno_atendimento") val openingHours: String? = null,
    @SerialName("latitude_estabelecimento_decimo_grau") val latitude: Double? = null,
    @SerialName("longitude_estabelecimento_decimo_grau") val longitude: Double? = null,
)

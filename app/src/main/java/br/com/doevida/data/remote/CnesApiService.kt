package br.com.doevida.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface CnesApiService {

    @GET("cnes/estabelecimentos")
    suspend fun getBloodCenters(
        @Query("codigo_uf") stateCode: Int,
        @Query("codigo_tipo_unidade") unitTypeCode: Int = HEMOTHERAPY_UNIT_TYPE,
        @Query("limit") limit: Int = PAGE_LIMIT,
    ): EstablishmentsResponse

    companion object {
        const val BASE_URL = "https://apidadosabertos.saude.gov.br/"

        // 69 = "CENTRO DE ATENCAO HEMOTERAPIA E OU HEMATOLOGICA" na tabela
        // /cnes/tipounidades da API de Dados Abertos do Ministério da Saúde.
        const val HEMOTHERAPY_UNIT_TYPE = 69

        // Sem paginação por ora: nenhum estado passa disso em unidades tipo 69.
        const val PAGE_LIMIT = 100
    }
}

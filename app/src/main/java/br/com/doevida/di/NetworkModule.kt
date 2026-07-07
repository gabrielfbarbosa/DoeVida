package br.com.doevida.di

import br.com.doevida.data.remote.CnesApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // ignoreUnknownKeys: a API do CNES devolve dezenas de campos além dos que o app
    // usa — sem isso, qualquer campo novo publicado pelo governo quebraria o parse.
    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideRetrofit(json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(CnesApiService.BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    fun provideCnesApiService(retrofit: Retrofit): CnesApiService =
        retrofit.create(CnesApiService::class.java)
}

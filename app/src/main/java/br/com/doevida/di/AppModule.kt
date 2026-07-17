package br.com.doevida.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // Clock injetável: produção usa o relógio do sistema; testes usam Clock.fixed
    // para que cálculos de data sejam determinísticos (ver skill write-tests).
    @Provides
    fun provideClock(): Clock = Clock.systemDefaultZone()
}

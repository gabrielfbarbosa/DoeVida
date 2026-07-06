package br.com.doevida.di

import br.com.doevida.data.reminder.WorkManagerReminderScheduler
import br.com.doevida.domain.reminder.ReminderScheduler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface ReminderModule {

    @Binds
    @Singleton
    fun bindReminderScheduler(impl: WorkManagerReminderScheduler): ReminderScheduler
}

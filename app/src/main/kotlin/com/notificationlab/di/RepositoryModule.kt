package com.notificationlab.di

import com.notificationlab.data.repository.HistoryRepository
import com.notificationlab.data.repository.HistoryRepositoryImpl
import com.notificationlab.data.repository.TemplateRepository
import com.notificationlab.data.repository.TemplateRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module providing repository bindings.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindHistoryRepository(
        impl: HistoryRepositoryImpl,
    ): HistoryRepository

    @Binds
    @Singleton
    abstract fun bindTemplateRepository(
        impl: TemplateRepositoryImpl,
    ): TemplateRepository
}

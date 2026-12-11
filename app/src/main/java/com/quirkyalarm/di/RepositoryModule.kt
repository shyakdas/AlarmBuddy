package com.quirkyalarm.di

import android.content.Context
import com.quirkyalarm.data.local.AlarmLocalDataSource
import com.quirkyalarm.data.repository.AlarmRepositoryImpl
import com.quirkyalarm.domain.repository.AlarmRepository
import com.quirkyalarm.domain.usecase.GetAlarmConfigUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

/**
 * Hilt module responsible for providing repository and use case dependencies.
 *
 * This module is installed in the [SingletonComponent], meaning the provided
 * dependencies will live as long as the application does.
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    /**
     * Provides an instance of [AlarmLocalDataSource] using the application [Context].
     *
     * @param context Application context provided by Hilt via [ApplicationContext].
     * @return A new instance of [AlarmLocalDataSource].
     */
    @Provides
    @Singleton
    fun provideAlarmLocalDataSource(
        @ApplicationContext context: Context
    ): AlarmLocalDataSource {
        return AlarmLocalDataSource(context)
    }

    /**
     * Provides an implementation of [AlarmRepository] by wrapping the [AlarmLocalDataSource].
     *
     * @param localDataSource Local data source for alarm configuration.
     * @return A new instance of [AlarmRepositoryImpl] as [AlarmRepository].
     */
    @Provides
    @Singleton
    fun provideAlarmRepository(
        localDataSource: AlarmLocalDataSource
    ): AlarmRepository {
        return AlarmRepositoryImpl(localDataSource)
    }

    /**
     * Provides the [GetAlarmConfigUseCase] which encapsulates the business logic
     * for retrieving the alarm configuration from the repository.
     *
     * @param repository The [AlarmRepository] instance to be used in the use case.
     * @return A new instance of [GetAlarmConfigUseCase].
     */
    @Provides
    @Singleton
    fun provideGetAlarmConfigUseCase(
        repository: AlarmRepository
    ): GetAlarmConfigUseCase {
        return GetAlarmConfigUseCase(repository)
    }
}
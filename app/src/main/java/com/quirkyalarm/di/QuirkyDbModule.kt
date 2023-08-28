package com.quirkyalarm.di

import android.content.Context
import com.quirkyalarm.database.QuirkyAlarmDatabase
import com.quirkyalarm.database.QuirkyDao
import com.quirkyalarm.screens.intro.repository.IntroductionRepositoryImpl
import com.quirkyalarm.screens.nextGen.intro.repository.NgIntroductionRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
class QuirkyDbModule {

    @Provides
    fun provideQuirkyAlarmDao(@ApplicationContext appContext: Context): QuirkyDao {
        return QuirkyAlarmDatabase.getAppDatabase(appContext)!!.quirkyDao()
    }

    @Provides
    fun provideQuirkyDBRepository(quirkyDao: QuirkyDao) = IntroductionRepositoryImpl(quirkyDao)


    @Provides
    fun provideIntroductionRepository(quirkyDao: QuirkyDao) = NgIntroductionRepositoryImpl(quirkyDao)
}
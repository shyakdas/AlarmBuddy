package com.quirkyalarm.di

import com.quirkyalarm.screens.alarmsettings.repository.AlarmSettingRepository
import com.quirkyalarm.screens.alarmsettings.repository.AlarmSettingRepositoryImpl
import com.quirkyalarm.screens.difficulty.repository.DifficultyRepository
import com.quirkyalarm.screens.difficulty.repository.DifficultyRepositoryImpl
import com.quirkyalarm.screens.home.repository.HomeRepository
import com.quirkyalarm.screens.home.repository.HomeRepositoryImpl
import com.quirkyalarm.screens.intro.repository.IntroductionRepository
import com.quirkyalarm.screens.intro.repository.IntroductionRepositoryImpl
import com.quirkyalarm.screens.nextGen.intro.repository.NgIntroductionRepository
import com.quirkyalarm.screens.nextGen.intro.repository.NgIntroductionRepositoryImpl
import com.quirkyalarm.screens.notification.repository.NotificationRepository
import com.quirkyalarm.screens.notification.repository.NotificationRepositoryImpl
import com.quirkyalarm.screens.theme.repository.ThemeRepository
import com.quirkyalarm.screens.theme.repository.ThemeRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun provideUserRepository(userRepositoryImpl: IntroductionRepositoryImpl): IntroductionRepository

    @Binds
    abstract fun provideThemeRepository(themeRepositoryImpl: ThemeRepositoryImpl): ThemeRepository

    @Binds
    abstract fun provideDifficultyRepository(difficultyRepositoryImpl: DifficultyRepositoryImpl): DifficultyRepository

    @Binds
    abstract fun provideAlarmSettingRepository(alarmSettingRepositoryImpl: AlarmSettingRepositoryImpl): AlarmSettingRepository

    @Binds
    abstract fun provideHomeRepository(homeRepositoryImpl: HomeRepositoryImpl): HomeRepository

    @Binds
    abstract fun provideNotificationRepository(notificationRepositoryImpl: NotificationRepositoryImpl): NotificationRepository

    @Binds
    abstract fun provideNgIntroductionRepository(ngIntroductionRepository: NgIntroductionRepositoryImpl): NgIntroductionRepository
}
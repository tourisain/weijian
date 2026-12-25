package com.tourisain.weijian.data.di

import com.tourisain.weijian.data.preferences.UserPreferences
import com.tourisain.weijian.data.repository.BackupRepository
import com.tourisain.weijian.data.repository.DirectoryExportRepository
import com.tourisain.weijian.data.repository.UserRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent

@EntryPoint
@InstallIn(ActivityComponent::class)
interface UserPreferencesEntryPoint {
    fun userPreferences(): UserPreferences
    fun backupRepository(): BackupRepository
    fun directoryExportRepository(): DirectoryExportRepository
    fun userRepository(): UserRepository
}

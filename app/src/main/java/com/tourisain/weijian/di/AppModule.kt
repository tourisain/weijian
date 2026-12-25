package com.tourisain.weijian.di

import android.app.Application
import android.content.Context
import com.tourisain.weijian.data.database.AppDatabase
import com.tourisain.weijian.data.database.dao.NoteDao
import com.tourisain.weijian.data.database.dao.BlockDao
import com.tourisain.weijian.data.database.dao.NoteLinkDao
import com.tourisain.weijian.data.database.dao.NotePropertyDao
import com.tourisain.weijian.data.database.dao.NoteRevisionDao
import com.tourisain.weijian.data.database.dao.UserDao
import com.tourisain.weijian.data.database.dao.NoteCategoryDao
import com.tourisain.weijian.data.repository.NoteCategoryRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideAppDatabase(app: Application): AppDatabase {
        // 单一数据源：复用 AppDatabase.getDatabase()，确保 Hilt 与 DatabaseHealth 使用
        // 完全相同的迁移链（此前两处各自注册，AppModule 少注册 89→90、90→91，
        // 命中 .fallbackToDestructiveMigration() 会清空用户数据）。
        return AppDatabase.getDatabase(app)
    }

    @Provides
    fun provideNoteDao(db: AppDatabase): NoteDao = db.noteDao()

    @Provides
    fun provideNoteRevisionDao(db: AppDatabase): NoteRevisionDao = db.noteRevisionDao()

    @Provides
    fun provideNoteLinkDao(db: AppDatabase): NoteLinkDao = db.noteLinkDao()

    @Provides
    fun provideBlockDao(db: AppDatabase): BlockDao = db.blockDao()

    @Provides
    fun provideNotePropertyDao(db: AppDatabase): NotePropertyDao = db.notePropertyDao()

    @Provides
    fun provideUserDao(db: AppDatabase): UserDao = db.userDao()

    @Provides
    fun provideNoteCategoryDao(db: AppDatabase): NoteCategoryDao = db.noteCategoryDao()

    @Provides
    @Singleton
    fun provideNoteCategoryRepository(
        noteCategoryDao: NoteCategoryDao
    ): NoteCategoryRepository {
        return NoteCategoryRepository(noteCategoryDao)
    }

    @Provides
    @Singleton
    fun provideNoteRepository(
        noteDao: NoteDao,
        noteRevisionDao: NoteRevisionDao,
        noteLinkDao: NoteLinkDao,
        blockDao: BlockDao,
        notePropertyDao: NotePropertyDao
    ): com.tourisain.weijian.data.repository.NoteRepository {
        return com.tourisain.weijian.data.repository.NoteRepository(
            noteDao, noteRevisionDao, noteLinkDao, blockDao, notePropertyDao
        )
    }

    @Provides
    @Singleton
    fun provideAlarmScheduler(app: Application): com.tourisain.weijian.util.AlarmScheduler {
        return com.tourisain.weijian.util.AlarmScheduler(app)
    }

    @Provides
    @Singleton
    fun provideUserPreferences(app: Application): com.tourisain.weijian.data.preferences.UserPreferences {
        return com.tourisain.weijian.data.preferences.UserPreferences(app)
    }

    @Provides
    @Singleton
    fun provideUserRepository(
        userDao: UserDao, 
        db: AppDatabase,
        userPreferences: com.tourisain.weijian.data.preferences.UserPreferences, 
        @ApplicationContext context: Context
    ): com.tourisain.weijian.data.repository.UserRepository {
        return com.tourisain.weijian.data.repository.UserRepository(
            userDao,
            db,
            userPreferences,
            context
        )
    }

    @Provides
    @Singleton
    fun provideBackupRepository(
        db: AppDatabase,
        userPreferences: com.tourisain.weijian.data.preferences.UserPreferences,
        @ApplicationContext context: Context
    ): com.tourisain.weijian.data.repository.BackupRepository {
        return com.tourisain.weijian.data.repository.BackupRepository(db, userPreferences, context)
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface NoteCategoryRepositoryEntryPoint {
    fun noteCategoryRepository(): NoteCategoryRepository
    fun userRepository(): com.tourisain.weijian.data.repository.UserRepository
    fun noteRepository(): com.tourisain.weijian.data.repository.NoteRepository
}

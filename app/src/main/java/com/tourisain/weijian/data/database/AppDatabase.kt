package com.tourisain.weijian.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.tourisain.weijian.data.database.dao.*
import com.tourisain.weijian.data.database.entity.*

@Database(
    entities = [
        NoteEntity::class,
        UserEntity::class,
        NoteCategoryEntity::class,
        NoteRevisionEntity::class,
        NoteLinkEntity::class,
        BlockEntity::class,
        NotePropertyEntity::class
    ],
    version = 96,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun userDao(): UserDao
    abstract fun noteCategoryDao(): NoteCategoryDao
    abstract fun noteRevisionDao(): NoteRevisionDao
    abstract fun noteLinkDao(): NoteLinkDao
    abstract fun blockDao(): BlockDao
    abstract fun notePropertyDao(): NotePropertyDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun resetInstance() {
            instance = null
        }

        fun getDatabase(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "memo_app_db"
                )
                .addMigrations(
                    MIGRATION_74_75,
                    MIGRATION_75_76,
                    MIGRATION_76_77,
                    MIGRATION_77_78,
                    LEGACY_FEATURE_CLEANUP_MIGRATION_78_79,
                    ENSURE_NOTES_IS_ARCHIVED_MIGRATION_79_80,
                    ADD_IMAGE_URI_AND_SORT_ORDER_MIGRATION_80_81,
                    ENSURE_NOTES_FULL_SCHEMA_MIGRATION_81_82,
                    ADD_ACTION_AND_HABIT_TABLES_MIGRATION_82_83,
                    FIX_NOTES_DEFAULT_VALUES_MIGRATION_83_84,
                    RECREATE_NOTES_WITH_CORRECT_DEFAULTS_MIGRATION_84_85,
                    ADD_NOTES_UPDATED_AT_MIGRATION_85_86,
                    ADD_MISSING_INDICES_MIGRATION_86_87,
                    MIGRATION_87_88,
                    MIGRATION_88_89,
                    MIGRATION_89_90,
                    RECREATE_NOTES_SCHEMA_MIGRATION_90_91,
                    MIGRATION_91_92,
                    MIGRATION_92_93,
                    MIGRATION_93_94,
                    MIGRATION_94_95,
                    MIGRATION_95_96
                )
                .fallbackToDestructiveMigration()
                .fallbackToDestructiveMigrationOnDowngrade()
                .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
                .build().also { instance = it }
            }
        }

        val MIGRATION_74_75 = object : Migration(74, 75) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN is_deleted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE notes ADD COLUMN deleted_at INTEGER")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted ON notes(user_id, is_deleted)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted_created ON notes(user_id, is_deleted, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_deleted_time ON notes(is_deleted, deleted_at)")
            }
        }

        val MIGRATION_75_76 = object : Migration(75, 76) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE account_records ADD COLUMN is_deleted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE account_records ADD COLUMN deleted_at INTEGER")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_account_records_user_id ON account_records(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_account_records_user_deleted ON account_records(user_id, is_deleted)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_account_records_user_deleted_date ON account_records(user_id, is_deleted, date)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_account_records_deleted_time ON account_records(is_deleted, deleted_at)")
            }
        }

        val MIGRATION_76_77 = object : Migration(76, 77) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN is_locked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_locked ON notes(user_id, is_locked)")
            }
        }

        val MIGRATION_77_78 = object : Migration(77, 78) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS note_revisions (
                        id TEXT NOT NULL PRIMARY KEY,
                        note_id TEXT NOT NULL,
                        user_id TEXT NOT NULL,
                        title TEXT NOT NULL,
                        content TEXT NOT NULL,
                        color TEXT NOT NULL,
                        is_pinned INTEGER NOT NULL,
                        skin_id TEXT NOT NULL,
                        created_at INTEGER NOT NULL,
                        saved_at INTEGER NOT NULL,
                        format TEXT NOT NULL,
                        tags TEXT,
                        type TEXT NOT NULL,
                        attachments TEXT,
                        category_id TEXT,
                        is_favorite INTEGER NOT NULL,
                        is_archived INTEGER NOT NULL,
                        is_locked INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_note_revisions_note_user ON note_revisions(note_id, user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_note_revisions_user_saved ON note_revisions(user_id, saved_at)")
            }
        }

        val LEGACY_FEATURE_CLEANUP_MIGRATION_78_79 = object : Migration(78, 79) {
            override fun migrate(db: SupportSQLiteDatabase) {
                listOf(
                    "countdowns",
                    "diaries",
                    "diary_templates",
                    "budgets",
                    "cards",
                    "courses",
                    "forests",
                    "trees",
                    "user_points",
                    "user_purchases",
                    "todos",
                    "markdown_documents"
                ).forEach { table ->
                    db.execSQL("DROP TABLE IF EXISTS $table")
                }
            }
        }

        val ENSURE_NOTES_IS_ARCHIVED_MIGRATION_79_80 = object : Migration(79, 80) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val cursor = db.query("PRAGMA table_info(notes)")
                val hasIsArchived = cursor.use { c ->
                    val nameIndex = c.getColumnIndex("name")
                    if (nameIndex < 0) return@use false
                    while (c.moveToNext()) {
                        if (c.getString(nameIndex) == "is_archived") return@use true
                    }
                    false
                }
                if (!hasIsArchived) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN is_archived INTEGER NOT NULL DEFAULT 0")
                }
            }
        }

        val ADD_IMAGE_URI_AND_SORT_ORDER_MIGRATION_80_81 = object : Migration(80, 81) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val accountCursor = db.query("PRAGMA table_info(account_records)")
                val hasImageUri = accountCursor.use { c ->
                    val nameIndex = c.getColumnIndex("name")
                    if (nameIndex < 0) return@use false
                    while (c.moveToNext()) {
                        if (c.getString(nameIndex) == "image_uri") return@use true
                    }
                    false
                }
                if (!hasImageUri) {
                    db.execSQL("ALTER TABLE account_records ADD COLUMN image_uri TEXT")
                }

                val categoryCursor = db.query("PRAGMA table_info(note_categories)")
                val hasSortOrder = categoryCursor.use { c ->
                    val nameIndex = c.getColumnIndex("name")
                    if (nameIndex < 0) return@use false
                    while (c.moveToNext()) {
                        if (c.getString(nameIndex) == "sort_order") return@use true
                    }
                    false
                }
                if (!hasSortOrder) {
                    db.execSQL("ALTER TABLE note_categories ADD COLUMN sort_order INTEGER NOT NULL DEFAULT 0")
                }
            }
        }

        val ENSURE_NOTES_FULL_SCHEMA_MIGRATION_81_82 = object : Migration(81, 82) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val cursor = db.query("PRAGMA table_info(notes)")
                val existingColumns = mutableSetOf<String>()
                cursor.use { c ->
                    val nameIndex = c.getColumnIndex("name")
                    if (nameIndex >= 0) {
                        while (c.moveToNext()) {
                            existingColumns.add(c.getString(nameIndex))
                        }
                    }
                }

                if (!existingColumns.contains("skin_id")) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN skin_id TEXT NOT NULL DEFAULT 'classic'")
                }
                if (!existingColumns.contains("format")) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN format TEXT NOT NULL DEFAULT 'plain'")
                }
                if (!existingColumns.contains("tags")) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN tags TEXT")
                }
                if (!existingColumns.contains("type")) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN type TEXT NOT NULL DEFAULT 'text'")
                }
                if (!existingColumns.contains("attachments")) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN attachments TEXT")
                }
                if (!existingColumns.contains("category_id")) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN category_id TEXT")
                }
                if (!existingColumns.contains("is_favorite")) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN is_favorite INTEGER NOT NULL DEFAULT 0")
                }
                if (!existingColumns.contains("is_pinned")) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN is_pinned INTEGER NOT NULL DEFAULT 0")
                }
                if (!existingColumns.contains("is_archived")) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN is_archived INTEGER NOT NULL DEFAULT 0")
                }
                if (!existingColumns.contains("is_locked")) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN is_locked INTEGER NOT NULL DEFAULT 0")
                }
                if (!existingColumns.contains("is_deleted")) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN is_deleted INTEGER NOT NULL DEFAULT 0")
                }
                if (!existingColumns.contains("deleted_at")) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN deleted_at INTEGER")
                }

                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_id ON notes(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted ON notes(user_id, is_deleted)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_created ON notes(user_id, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted_created ON notes(user_id, is_deleted, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_pinned_created ON notes(user_id, is_pinned, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_category_id ON notes(category_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_locked ON notes(user_id, is_locked)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_deleted_time ON notes(is_deleted, deleted_at)")
            }
        }

        val ADD_ACTION_AND_HABIT_TABLES_MIGRATION_82_83 = object : Migration(82, 83) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS action_tasks (
                        id TEXT NOT NULL PRIMARY KEY,
                        user_id TEXT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT,
                        date INTEGER NOT NULL,
                        start_time INTEGER,
                        end_time INTEGER,
                        type TEXT NOT NULL DEFAULT 'todo',
                        category TEXT,
                        repeat_rule TEXT NOT NULL DEFAULT 'none',
                        is_completed INTEGER NOT NULL DEFAULT 0,
                        linked_note_id TEXT,
                        linked_account_id TEXT,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_action_tasks_user_date ON action_tasks(user_id, date)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_action_tasks_user_completed ON action_tasks(user_id, is_completed)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS habits (
                        id TEXT NOT NULL PRIMARY KEY,
                        user_id TEXT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT,
                        icon TEXT,
                        color TEXT,
                        repeat_rule TEXT NOT NULL DEFAULT 'daily',
                        reminder_time INTEGER,
                        created_at INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_habits_user_id ON habits(user_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS habit_records (
                        id TEXT NOT NULL PRIMARY KEY,
                        habit_id TEXT NOT NULL,
                        date INTEGER NOT NULL,
                        is_completed INTEGER NOT NULL DEFAULT 0,
                        completed_at INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_habit_records_habit_date ON habit_records(habit_id, date)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_habit_records_date ON habit_records(date)")
            }
        }

        val FIX_NOTES_DEFAULT_VALUES_MIGRATION_83_84 = object : Migration(83, 84) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("PRAGMA foreign_keys=OFF")
                db.execSQL("DROP TABLE IF EXISTS notes_new")
                db.execSQL(
                    """
                    CREATE TABLE notes_new (
                        id TEXT NOT NULL,
                        user_id TEXT NOT NULL,
                        title TEXT NOT NULL,
                        content TEXT NOT NULL,
                        color TEXT NOT NULL,
                        is_pinned INTEGER NOT NULL DEFAULT 0,
                        skin_id TEXT NOT NULL DEFAULT 'classic',
                        created_at INTEGER NOT NULL,
                        format TEXT NOT NULL DEFAULT 'plain',
                        tags TEXT,
                        type TEXT NOT NULL DEFAULT 'text',
                        attachments TEXT,
                        category_id TEXT,
                        is_favorite INTEGER NOT NULL DEFAULT 0,
                        is_archived INTEGER NOT NULL DEFAULT 0,
                        is_locked INTEGER NOT NULL DEFAULT 0,
                        is_deleted INTEGER NOT NULL DEFAULT 0,
                        deleted_at INTEGER,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO notes_new (
                        id, user_id, title, content, color, is_pinned, skin_id, created_at,
                        format, tags, type, attachments, category_id, is_favorite, is_archived,
                        is_locked, is_deleted, deleted_at
                    )
                    SELECT
                        COALESCE(id, lower(hex(randomblob(16)))),
                        COALESCE(user_id, ''),
                        COALESCE(title, ''),
                        COALESCE(content, ''),
                        COALESCE(color, ''),
                        COALESCE(is_pinned, 0),
                        COALESCE(skin_id, 'classic'),
                        COALESCE(created_at, 0),
                        COALESCE(format, 'plain'),
                        tags,
                        COALESCE(type, 'text'),
                        attachments,
                        category_id,
                        COALESCE(is_favorite, 0),
                        COALESCE(is_archived, 0),
                        COALESCE(is_locked, 0),
                        COALESCE(is_deleted, 0),
                        deleted_at
                    FROM notes
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE IF EXISTS notes")
                db.execSQL("ALTER TABLE notes_new RENAME TO notes")

                db.execSQL("DROP INDEX IF EXISTS idx_notes_user_id")
                db.execSQL("DROP INDEX IF EXISTS idx_notes_user_deleted")
                db.execSQL("DROP INDEX IF EXISTS idx_notes_user_created")
                db.execSQL("DROP INDEX IF EXISTS idx_notes_user_deleted_created")
                db.execSQL("DROP INDEX IF EXISTS idx_notes_user_pinned_created")
                db.execSQL("DROP INDEX IF EXISTS idx_notes_category_id")
                db.execSQL("DROP INDEX IF EXISTS idx_notes_user_locked")
                db.execSQL("DROP INDEX IF EXISTS idx_notes_deleted_time")

                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_id ON notes(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted ON notes(user_id, is_deleted)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_created ON notes(user_id, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted_created ON notes(user_id, is_deleted, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_pinned_created ON notes(user_id, is_pinned, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_category_id ON notes(category_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_locked ON notes(user_id, is_locked)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_deleted_time ON notes(is_deleted, deleted_at)")
                db.execSQL("PRAGMA foreign_keys=ON")
            }
        }

        val RECREATE_NOTES_WITH_CORRECT_DEFAULTS_MIGRATION_84_85 = object : Migration(84, 85) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS notes_new")
                db.execSQL(
                    """
                    CREATE TABLE notes_new (
                        id TEXT NOT NULL,
                        user_id TEXT NOT NULL,
                        title TEXT NOT NULL,
                        content TEXT NOT NULL,
                        color TEXT NOT NULL,
                        is_pinned INTEGER NOT NULL DEFAULT 0,
                        skin_id TEXT NOT NULL DEFAULT 'classic',
                        created_at INTEGER NOT NULL,
                        format TEXT NOT NULL DEFAULT 'plain',
                        tags TEXT,
                        type TEXT NOT NULL DEFAULT 'text',
                        attachments TEXT,
                        category_id TEXT,
                        is_favorite INTEGER NOT NULL DEFAULT 0,
                        is_archived INTEGER NOT NULL DEFAULT 0,
                        is_locked INTEGER NOT NULL DEFAULT 0,
                        is_deleted INTEGER NOT NULL DEFAULT 0,
                        deleted_at INTEGER,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO notes_new (
                        id, user_id, title, content, color, is_pinned, skin_id, created_at,
                        format, tags, type, attachments, category_id, is_favorite, is_archived,
                        is_locked, is_deleted, deleted_at
                    )
                    SELECT
                        COALESCE(id, lower(hex(randomblob(16)))),
                        COALESCE(user_id, ''),
                        COALESCE(title, ''),
                        COALESCE(content, ''),
                        COALESCE(color, ''),
                        COALESCE(is_pinned, 0),
                        COALESCE(skin_id, 'classic'),
                        COALESCE(created_at, 0),
                        COALESCE(format, 'plain'),
                        tags,
                        COALESCE(type, 'text'),
                        attachments,
                        category_id,
                        COALESCE(is_favorite, 0),
                        COALESCE(is_archived, 0),
                        COALESCE(is_locked, 0),
                        COALESCE(is_deleted, 0),
                        deleted_at
                    FROM notes
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE IF EXISTS notes")
                db.execSQL("ALTER TABLE notes_new RENAME TO notes")

                db.execSQL("DROP INDEX IF EXISTS idx_notes_user_id")
                db.execSQL("DROP INDEX IF EXISTS idx_notes_user_deleted")
                db.execSQL("DROP INDEX IF EXISTS idx_notes_user_created")
                db.execSQL("DROP INDEX IF EXISTS idx_notes_user_deleted_created")
                db.execSQL("DROP INDEX IF EXISTS idx_notes_user_pinned_created")
                db.execSQL("DROP INDEX IF EXISTS idx_notes_category_id")
                db.execSQL("DROP INDEX IF EXISTS idx_notes_user_locked")
                db.execSQL("DROP INDEX IF EXISTS idx_notes_deleted_time")

                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_id ON notes(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted ON notes(user_id, is_deleted)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_created ON notes(user_id, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted_created ON notes(user_id, is_deleted, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_pinned_created ON notes(user_id, is_pinned, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_category_id ON notes(category_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_locked ON notes(user_id, is_locked)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_deleted_time ON notes(is_deleted, deleted_at)")
            }
        }

        val ADD_NOTES_UPDATED_AT_MIGRATION_85_86 = object : Migration(85, 86) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val cursor = db.query("PRAGMA table_info(notes)")
                val hasUpdatedAt = cursor.use { c ->
                    val nameIndex = c.getColumnIndex("name")
                    if (nameIndex < 0) return@use false
                    while (c.moveToNext()) {
                        if (c.getString(nameIndex) == "updated_at") return@use true
                    }
                    false
                }
                if (!hasUpdatedAt) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("UPDATE notes SET updated_at = created_at")
                }

                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_updated ON notes(user_id, updated_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted_updated ON notes(user_id, is_deleted, updated_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_pinned_updated ON notes(user_id, is_pinned, updated_at)")

                db.execSQL("CREATE INDEX IF NOT EXISTS idx_categories_user_id ON categories(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_note_categories_user_id ON note_categories(user_id)")

                db.execSQL("CREATE INDEX IF NOT EXISTS idx_action_tasks_user_date ON action_tasks(user_id, date)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_action_tasks_user_completed ON action_tasks(user_id, is_completed)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_habits_user_id ON habits(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_habit_records_habit_date ON habit_records(habit_id, date)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_habit_records_date ON habit_records(date)")
            }
        }

        val ADD_MISSING_INDICES_MIGRATION_86_87 = object : Migration(86, 87) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_id ON notes(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted ON notes(user_id, is_deleted)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_created ON notes(user_id, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_updated ON notes(user_id, updated_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted_created ON notes(user_id, is_deleted, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted_updated ON notes(user_id, is_deleted, updated_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_pinned_created ON notes(user_id, is_pinned, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_pinned_updated ON notes(user_id, is_pinned, updated_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_category_id ON notes(category_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_locked ON notes(user_id, is_locked)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_deleted_time ON notes(is_deleted, deleted_at)")

                db.execSQL("CREATE INDEX IF NOT EXISTS idx_account_records_user_id ON account_records(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_account_records_user_deleted ON account_records(user_id, is_deleted)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_account_records_user_deleted_date ON account_records(user_id, is_deleted, date)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_account_records_deleted_time ON account_records(is_deleted, deleted_at)")

                db.execSQL("CREATE INDEX IF NOT EXISTS idx_categories_user_id ON categories(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_note_categories_user_id ON note_categories(user_id)")

                db.execSQL("CREATE INDEX IF NOT EXISTS idx_note_revisions_note_user ON note_revisions(note_id, user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_note_revisions_user_saved ON note_revisions(user_id, saved_at)")

                db.execSQL("CREATE INDEX IF NOT EXISTS idx_action_tasks_user_date ON action_tasks(user_id, date)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_action_tasks_user_completed ON action_tasks(user_id, is_completed)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_habits_user_id ON habits(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_habit_records_habit_date ON habit_records(habit_id, date)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_habit_records_date ON habit_records(date)")
            }
        }

        val MIGRATION_87_88 = object : Migration(87, 88) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS chats (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_chats_updated ON chats(updated_at)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS chat_identities (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        color TEXT NOT NULL,
                        is_default INTEGER NOT NULL DEFAULT 0,
                        sort_order INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_chat_identities_sort ON chat_identities(sort_order)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS chat_messages (
                        id TEXT NOT NULL PRIMARY KEY,
                        chat_id TEXT NOT NULL,
                        identity_id TEXT NOT NULL,
                        content TEXT NOT NULL,
                        type TEXT NOT NULL,
                        duration_ms INTEGER,
                        created_at INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_chat_messages_chat_created ON chat_messages(chat_id, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_chat_messages_identity ON chat_messages(identity_id)")
            }
        }

        val MIGRATION_88_89 = object : Migration(88, 89) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS sections (
                        id TEXT NOT NULL PRIMARY KEY,
                        notebook_id TEXT NOT NULL,
                        name TEXT NOT NULL,
                        color TEXT NOT NULL DEFAULT '#FFB800',
                        sort_order INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_sections_notebook_id ON sections(notebook_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_sections_notebook_sort ON sections(notebook_id, sort_order)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_section_id ON notes(section_id)")

                val cursor = db.query("PRAGMA table_info(notes)")
                var hasSectionId = false
                var hasSortOrder = false
                cursor.use { c ->
                    val nameIndex = c.getColumnIndex("name")
                    if (nameIndex >= 0) {
                        while (c.moveToNext()) {
                            val col = c.getString(nameIndex)
                            if (col == "section_id") hasSectionId = true
                            if (col == "sort_order_in_section") hasSortOrder = true
                        }
                    }
                }
                if (!hasSectionId) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN section_id TEXT")
                }
                if (!hasSortOrder) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN sort_order_in_section INTEGER NOT NULL DEFAULT 0")
                }
            }
        }
        val MIGRATION_89_90 = object : Migration(89, 90) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 修复：旧库经 83→89 迁移后 notes 表缺少 reminder_at 列，导致 NoteEntity 插入失败
                val cursor = db.query("PRAGMA table_info(notes)")
                var hasReminderAt = false
                cursor.use { c ->
                    val nameIndex = c.getColumnIndex("name")
                    if (nameIndex >= 0) {
                        while (c.moveToNext()) {
                            if (c.getString(nameIndex) == "reminder_at") hasReminderAt = true
                        }
                    }
                }
                if (!hasReminderAt) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN reminder_at INTEGER")
                }
                // 防御：旧库 note_categories 可能缺 color/created_at/sort_order 列（同根因预防）
                val catCursor = db.query("PRAGMA table_info(note_categories)")
                var catHasColor = false
                var catHasCreatedAt = false
                var catHasSortOrder = false
                catCursor.use { c ->
                    val nameIndex = c.getColumnIndex("name")
                    if (nameIndex >= 0) {
                        while (c.moveToNext()) {
                            when (c.getString(nameIndex)) {
                                "color" -> catHasColor = true
                                "created_at" -> catHasCreatedAt = true
                                "sort_order" -> catHasSortOrder = true
                            }
                        }
                    }
                }
                if (!catHasColor) db.execSQL("ALTER TABLE note_categories ADD COLUMN color TEXT NOT NULL DEFAULT '#FFB800'")
                if (!catHasCreatedAt) db.execSQL("ALTER TABLE note_categories ADD COLUMN created_at INTEGER NOT NULL DEFAULT 0")
                if (!catHasSortOrder) db.execSQL("ALTER TABLE note_categories ADD COLUMN sort_order INTEGER NOT NULL DEFAULT 0")
            }
        }
        val RECREATE_NOTES_SCHEMA_MIGRATION_90_91 = object : Migration(90, 91) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 修复：迁移链导致 notes 与实体 schema 不一致（缺 reminder_at / idx_notes_section_id，
                // updated_at DEFAULT 不匹配），Room 迁移后校验失败 → 数据库无法写入。重建为与实体完全一致。
                db.execSQL("PRAGMA foreign_keys=OFF")
                db.execSQL("DROP TABLE IF EXISTS notes_new")
                db.execSQL("""
                    CREATE TABLE notes_new (
                        id TEXT NOT NULL PRIMARY KEY,
                        user_id TEXT NOT NULL,
                        title TEXT NOT NULL,
                        content TEXT NOT NULL,
                        color TEXT NOT NULL,
                        is_pinned INTEGER NOT NULL DEFAULT 0,
                        skin_id TEXT NOT NULL DEFAULT 'classic',
                        created_at INTEGER NOT NULL,
                        format TEXT NOT NULL DEFAULT 'plain',
                        tags TEXT,
                        type TEXT NOT NULL DEFAULT 'text',
                        attachments TEXT,
                        category_id TEXT,
                        section_id TEXT,
                        sort_order_in_section INTEGER NOT NULL DEFAULT 0,
                        is_favorite INTEGER NOT NULL DEFAULT 0,
                        is_archived INTEGER NOT NULL DEFAULT 0,
                        is_locked INTEGER NOT NULL DEFAULT 0,
                        is_deleted INTEGER NOT NULL DEFAULT 0,
                        deleted_at INTEGER,
                        updated_at INTEGER NOT NULL,
                        reminder_at INTEGER
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO notes_new (
                        id, user_id, title, content, color, is_pinned, skin_id, created_at,
                        format, tags, type, attachments, category_id, section_id,
                        sort_order_in_section, is_favorite, is_archived, is_locked,
                        is_deleted, deleted_at, updated_at, reminder_at
                    )
                    SELECT
                        COALESCE(id, lower(hex(randomblob(16)))),
                        COALESCE(user_id, ''), COALESCE(title, ''), COALESCE(content, ''),
                        COALESCE(color, ''), COALESCE(is_pinned, 0), COALESCE(skin_id, 'classic'),
                        COALESCE(created_at, 0), COALESCE(format, 'plain'), tags,
                        COALESCE(type, 'text'), attachments, category_id, section_id,
                        COALESCE(sort_order_in_section, 0), COALESCE(is_favorite, 0),
                        COALESCE(is_archived, 0), COALESCE(is_locked, 0),
                        COALESCE(is_deleted, 0), deleted_at,
                        COALESCE(updated_at, created_at, 0), reminder_at
                    FROM notes
                """.trimIndent())
                db.execSQL("DROP TABLE IF EXISTS notes")
                db.execSQL("ALTER TABLE notes_new RENAME TO notes")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_id ON notes(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted ON notes(user_id, is_deleted)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_created ON notes(user_id, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_updated ON notes(user_id, updated_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted_created ON notes(user_id, is_deleted, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted_updated ON notes(user_id, is_deleted, updated_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_pinned_created ON notes(user_id, is_pinned, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_pinned_updated ON notes(user_id, is_pinned, updated_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_category_id ON notes(category_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_locked ON notes(user_id, is_locked)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_deleted_time ON notes(is_deleted, deleted_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_section_id ON notes(section_id)")
                db.execSQL("PRAGMA foreign_keys=ON")
            }
        }

        /**
         * 移除已下线的记账/聊天/习惯/任务/记账分类表，并去掉 users 表上的会员字段。
         * 迁移前先把旧 categories 表中 type='note' 的分类搬进 note_categories（否则随表一起丢弃）。
         */
        val MIGRATION_91_92 = object : Migration(91, 92) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateLegacyNoteCategories(db)

                db.execSQL("PRAGMA foreign_keys=OFF")
                db.execSQL("DROP TABLE IF EXISTS users_new")
                db.execSQL("""
                    CREATE TABLE users_new (
                        id TEXT NOT NULL PRIMARY KEY,
                        username TEXT NOT NULL,
                        password_hash TEXT NOT NULL,
                        avatar_uri TEXT,
                        avatar_frame_id TEXT,
                        created_at INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO users_new (id, username, password_hash, avatar_uri, avatar_frame_id, created_at)
                    SELECT id, username, password_hash, avatar_uri, avatar_frame_id, created_at FROM users
                """.trimIndent())
                db.execSQL("DROP TABLE IF EXISTS users")
                db.execSQL("ALTER TABLE users_new RENAME TO users")
                db.execSQL("PRAGMA foreign_keys=ON")

                db.execSQL("DROP TABLE IF EXISTS account_records")
                db.execSQL("DROP TABLE IF EXISTS categories")
                db.execSQL("DROP TABLE IF EXISTS action_tasks")
                db.execSQL("DROP TABLE IF EXISTS habit_records")
                db.execSQL("DROP TABLE IF EXISTS habits")
                db.execSQL("DROP TABLE IF EXISTS chat_messages")
                db.execSQL("DROP TABLE IF EXISTS chat_identities")
                db.execSQL("DROP TABLE IF EXISTS chats")
            }

            /** 旧 categories 表里的笔记分类搬到 note_categories；表不存在时跳过。 */
            private fun migrateLegacyNoteCategories(db: SupportSQLiteDatabase) {
                val exists = db.query(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name='categories'"
                ).use { it.moveToFirst() }
                if (!exists) return
                db.execSQL("""
                    INSERT OR IGNORE INTO note_categories (id, user_id, name, color, created_at, sort_order)
                    SELECT id, user_id, name, color, created_at,
                        COALESCE((SELECT MAX(sort_order) + 1 FROM note_categories WHERE user_id = categories.user_id), 0)
                    FROM categories
                    WHERE type = 'note'
                """.trimIndent())
            }
        }

        /**
         * v92 → v93：
         * 1. 「分区」层下线 —— 分区名合并进该分区下笔记的标签（分区概念整体删除，不再有 section_id）；
         * 2. 重建 notes 表，去掉 section_id / sort_order_in_section 两列；
         * 3. 删除 sections 表；
         * 4. 新建 note_links 表（双向链接）。
         */
        val MIGRATION_92_93 = object : Migration(92, 93) {
            override fun migrate(db: SupportSQLiteDatabase) {
                mergeSectionsIntoTags(db)

                db.execSQL("PRAGMA foreign_keys=OFF")
                db.execSQL("DROP TABLE IF EXISTS notes_new")
                db.execSQL("""
                    CREATE TABLE notes_new (
                        id TEXT NOT NULL PRIMARY KEY,
                        user_id TEXT NOT NULL,
                        title TEXT NOT NULL,
                        content TEXT NOT NULL,
                        color TEXT NOT NULL,
                        is_pinned INTEGER NOT NULL DEFAULT 0,
                        skin_id TEXT NOT NULL DEFAULT 'classic',
                        created_at INTEGER NOT NULL,
                        format TEXT NOT NULL DEFAULT 'plain',
                        tags TEXT,
                        type TEXT NOT NULL DEFAULT 'text',
                        attachments TEXT,
                        category_id TEXT,
                        is_favorite INTEGER NOT NULL DEFAULT 0,
                        is_archived INTEGER NOT NULL DEFAULT 0,
                        is_locked INTEGER NOT NULL DEFAULT 0,
                        is_deleted INTEGER NOT NULL DEFAULT 0,
                        deleted_at INTEGER,
                        updated_at INTEGER NOT NULL,
                        reminder_at INTEGER
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO notes_new (
                        id, user_id, title, content, color, is_pinned, skin_id, created_at,
                        format, tags, type, attachments, category_id,
                        is_favorite, is_archived, is_locked, is_deleted, deleted_at,
                        updated_at, reminder_at
                    )
                    SELECT
                        COALESCE(id, lower(hex(randomblob(16)))),
                        COALESCE(user_id, ''), COALESCE(title, ''), COALESCE(content, ''),
                        COALESCE(color, ''), COALESCE(is_pinned, 0), COALESCE(skin_id, 'classic'),
                        COALESCE(created_at, 0), COALESCE(format, 'plain'), tags,
                        COALESCE(type, 'text'), attachments, category_id,
                        COALESCE(is_favorite, 0), COALESCE(is_archived, 0), COALESCE(is_locked, 0),
                        COALESCE(is_deleted, 0), deleted_at,
                        COALESCE(updated_at, created_at, 0), reminder_at
                    FROM notes
                """.trimIndent())
                db.execSQL("DROP TABLE IF EXISTS notes")
                db.execSQL("ALTER TABLE notes_new RENAME TO notes")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_id ON notes(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted ON notes(user_id, is_deleted)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_created ON notes(user_id, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_updated ON notes(user_id, updated_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted_created ON notes(user_id, is_deleted, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_deleted_updated ON notes(user_id, is_deleted, updated_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_pinned_created ON notes(user_id, is_pinned, created_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_pinned_updated ON notes(user_id, is_pinned, updated_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_category_id ON notes(category_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_user_locked ON notes(user_id, is_locked)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notes_deleted_time ON notes(is_deleted, deleted_at)")
                db.execSQL("PRAGMA foreign_keys=ON")

                db.execSQL("DROP TABLE IF EXISTS sections")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS note_links (
                        id TEXT NOT NULL PRIMARY KEY,
                        source_id TEXT NOT NULL,
                        target_title TEXT NOT NULL,
                        target_note_id TEXT,
                        created_at INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_note_links_source ON note_links(source_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_note_links_target_title ON note_links(target_title)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_note_links_target_id ON note_links(target_note_id)")
            }

            /**
             * 分区名合并进标签。
             * notes.tags 存的是**逗号分隔的纯字符串**（不是 JSON —— 实体里 tags 是 String? 而不是 List<String>，
             * 所以不走 Converters 的 Gson 序列化），这里按逗号切分再拼回去。
             * 自动创建的默认分区名为 "General"，不产生标签噪音，跳过。
             * 分区名里含逗号会破坏标签格式，用空格替换。
             */
            private fun mergeSectionsIntoTags(db: SupportSQLiteDatabase) {
                val sectionsExist = db.query(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name='sections'"
                ).use { it.moveToFirst() }
                if (!sectionsExist) return

                val sections = mutableListOf<Pair<String, String>>() // sectionId -> name
                db.query("SELECT id, name FROM sections").use { c ->
                    while (c.moveToNext()) {
                        val id = c.getString(0) ?: continue
                        val name = c.getString(1) ?: continue
                        if (name == DEFAULT_SECTION_NAME) continue
                        sections += id to name.replace(",", " ").trim()
                    }
                }
                if (sections.isEmpty()) return

                val noteRows = mutableListOf<Triple<String, String?, String?>>() // id, sectionId, tags
                db.query("SELECT id, section_id, tags FROM notes WHERE section_id IS NOT NULL AND section_id != ''").use { c ->
                    while (c.moveToNext()) {
                        val id = c.getString(0) ?: continue
                        noteRows += Triple(id, c.getString(1), c.getString(2))
                    }
                }
                if (noteRows.isEmpty()) return

                val sectionNameById = sections.toMap()
                for ((noteId, sectionId, rawTags) in noteRows) {
                    val sectionName = sectionId?.let { sectionNameById[it] } ?: continue
                    val existing = rawTags?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
                    if (existing.any { it.equals(sectionName, ignoreCase = true) }) continue
                    val merged = (existing + sectionName).distinct()
                    db.execSQL("UPDATE notes SET tags = ? WHERE id = ?", arrayOf(merged.joinToString(","), noteId))
                }
            }

            private val DEFAULT_SECTION_NAME = "General"
        }


        /**
         * 93 → 94：块级引用。
         *
         * 1. note_links 加一列 target_block_id（块级引用的目标块；整篇链接为 null）；
         * 2. 新建 blocks 表：块 id 存在库里，正文保持干净。
         *
         * 只建表建索引，**不做数据回填** —— 回填在保存笔记时按需进行
         * （见 BlockRepository.rebuildBlocks），避免在迁移事务里逐行切分几万条正文拖慢启动。
         */
        val MIGRATION_93_94 = object : Migration(93, 94) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE note_links ADD COLUMN target_block_id TEXT")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_note_links_target_block ON note_links(target_block_id)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS blocks (
                        id TEXT NOT NULL PRIMARY KEY,
                        note_id TEXT NOT NULL,
                        line_index INTEGER NOT NULL,
                        text TEXT NOT NULL,
                        content_hash TEXT NOT NULL,
                        FOREIGN KEY(note_id) REFERENCES notes(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_blocks_note ON blocks(note_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_blocks_hash ON blocks(note_id, content_hash)")
            }
        }

        /**
         * v94 → v95：新增 note_properties（笔记属性，类型化字段）。
         * 只建表建索引，不回填——属性是逐条笔记手动加的，没有可回填的历史数据。
         */
        val MIGRATION_94_95 = object : Migration(94, 95) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS note_properties (
                        id TEXT NOT NULL PRIMARY KEY,
                        note_id TEXT NOT NULL,
                        key TEXT NOT NULL,
                        value TEXT NOT NULL,
                        value_type TEXT NOT NULL DEFAULT 'text',
                        options TEXT NOT NULL DEFAULT '',
                        sort_order INTEGER NOT NULL DEFAULT 0,
                        updated_at INTEGER NOT NULL,
                        FOREIGN KEY(note_id) REFERENCES notes(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_note_properties_note ON note_properties(note_id)")
            }
        }

        /** 封面图：笔记与版本历史各加一列（可空，不动已有数据） */
        val MIGRATION_95_96 = object : Migration(95, 96) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN cover_uri TEXT")
                db.execSQL("ALTER TABLE note_revisions ADD COLUMN cover_uri TEXT")
            }
        }
    }
}


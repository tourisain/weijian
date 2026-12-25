package com.tourisain.weijian.data.database

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 封面这一列的迁移守卫。
 *
 * 加列必须同时做三件事：改实体、升版本号、写迁移 —— 少一件就等于用户的旧库升不上去
 * （Room 会直接抛异常，或者 fallbackToDestructiveMigration 把整库数据清空）。
 * 这里按源码断言，迁移写错能第一时间发现。
 */
class NoteCoverSchemaTest {

    @Test
    fun `实体里有封面列且可空`() {
        val entity = resolve("src/main/java/com/tourisain/weijian/data/database/entity/NoteEntity.kt").readText()
        val revision = resolve("src/main/java/com/tourisain/weijian/data/database/entity/NoteRevisionEntity.kt").readText()
        assertTrue(entity.contains("name = \"cover_uri\""))
        assertTrue(entity.contains("coverUri: String? = null"))
        assertTrue(revision.contains("name = \"cover_uri\""))
        assertTrue(revision.contains("coverUri: String? = null"))
    }

    @Test
    fun `数据库版本升到九十六且迁移链里有封面迁移`() {
        val db = resolve("src/main/java/com/tourisain/weijian/data/database/AppDatabase.kt").readText()
        assertTrue(db.contains("version = 96,"))
        assertTrue(db.contains("MIGRATION_95_96"))
        assertTrue(db.contains("ALTER TABLE notes ADD COLUMN cover_uri TEXT"))
        assertTrue(db.contains("ALTER TABLE note_revisions ADD COLUMN cover_uri TEXT"))
    }

    private fun resolve(path: String): File = listOf(
        File(path),
        File("app/$path"),
        File("../$path"),
        File("../app/$path")
    ).firstOrNull { it.exists() } ?: File("app/$path")
}

package com.tourisain.weijian.data.database

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AppDatabaseCoreSchemaTest {
    @Test
    fun databaseExposesAllProductionDaos() {
        val daoMethodNames = AppDatabase::class.java.declaredMethods
            .map { it.name }
            .filter { it.endsWith("Dao") }
            .sorted()

        assertEquals(
            listOf(
                "blockDao",
                "noteCategoryDao",
                "noteDao",
                "noteLinkDao",
                "notePropertyDao",
                "noteRevisionDao", "userDao"
            ).sorted(),
            daoMethodNames
        )
    }

    @Test
    fun databaseConfigurationExplicitlyConfiguresDestructiveMigrationFallback() {
        val databaseSource = resolveProjectFile("src/main/java/com/tourisain/weijian/data/database/AppDatabase.kt").readText()
        val moduleSource = resolveProjectFile("src/main/java/com/tourisain/weijian/di/AppModule.kt").readText()
        val buildSource = resolveProjectFile("app/build.gradle.kts").readText()

        assertTrue(databaseSource.contains("fallbackToDestructiveMigration()"))
        assertTrue(databaseSource.contains("exportSchema = true"))
        assertTrue(buildSource.contains("room.schemaLocation"))
        // AppModule 必须复用 AppDatabase.getDatabase()，避免出现迁移链不一致的第二套 builder
        assertTrue(moduleSource.contains("AppDatabase.getDatabase(app)"))
        assertFalse(moduleSource.contains("Room.databaseBuilder"))
    }

    @Test
    fun databaseHasSingleProductionBuilder() {
        assertFalse(resolveProjectFile("src/main/java/com/tourisain/weijian/data/database/DatabaseManager.kt").exists())
        val moduleSource = resolveProjectFile("src/main/java/com/tourisain/weijian/di/AppModule.kt").readText()
        assertFalse(moduleSource.contains("Room.databaseBuilder"))
    }

    private fun resolveProjectFile(path: String): File {
        return listOf(
            File(path),
            File("app/$path"),
            File("../$path"),
            File("../app/$path")
        )
            .firstOrNull { it.exists() }
            ?: File("app/$path")
    }
}

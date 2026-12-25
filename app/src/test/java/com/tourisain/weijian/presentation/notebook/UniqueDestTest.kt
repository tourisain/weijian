package com.tourisain.weijian.presentation.notebook

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.nio.file.Files

class UniqueDestTest {

    private val dir: File = Files.createTempDirectory("uniqueDest").toFile()

    @Test
    fun `plain name is kept when free`() {
        assertEquals("a.jpg", uniqueDest(dir, "a.jpg").name)
    }

    @Test
    fun `colliding name gets numeric suffix before extension`() {
        File(dir, "a.jpg").createNewFile()
        File(dir, "a_2.jpg").createNewFile()
        assertEquals("a_3.jpg", uniqueDest(dir, "a.jpg").name)
    }

    @Test
    fun `name without extension gets suffix appended`() {
        File(dir, "note").createNewFile()
        assertEquals("note_2", uniqueDest(dir, "note").name)
    }

    @Test
    fun `same name twice never returns an existing file`() {
        val first = uniqueDest(dir, "photo.png")
        first.createNewFile()
        val second = uniqueDest(dir, "photo.png")
        second.createNewFile()
        assertEquals("photo_2.png", second.name)
        assertEquals("photo_3.png", uniqueDest(dir, "photo.png").name)
    }
}

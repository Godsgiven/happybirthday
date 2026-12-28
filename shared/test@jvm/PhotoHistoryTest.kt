package org.bb.happybirthday.details

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.name
import kotlinx.coroutines.runBlocking
import org.bb.happybirthday.birthday.Age
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PhotoHistoryTest {
    @Test
    fun keepsLegacyAndRepeatedPhotosAcrossRestarts() = runBlocking {
        val home = createTempDirectory().toFile()
        try {
            val directory = PlatformFile(home)
            val store = DetailsStore(directory)
            assertTrue(store.photos().isEmpty())
            val original = home.resolve("image.jpg")
            ImageIO.write(BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB), "jpg", original)
            val source = home.resolve("source.jpg")
            ImageIO.write(BufferedImage(32, 32, BufferedImage.TYPE_INT_RGB), "jpg", source)
            repeat(11) { store.saveImage(PlatformFile(source), Age(4, true)) }
            val restored = DetailsStore(directory).photos()
            assertEquals((0L..11L).toList(), restored.map { it.sequence })
            assertEquals("image.jpg", restored.first().file.name)
            assertEquals(16, restored.first().load().width)
            assertEquals(32, restored.last().load().width)
            store.removeImage(restored.last())
            assertEquals(restored.dropLast(1), store.photos())
        } finally {
            home.deleteRecursively()
        }
        Unit
    }

    @Test
    fun snapshotsDifferentAgesEvenWhenAddedOnTheSameDay() = runBlocking {
        val home = createTempDirectory().toFile()
        try {
            val directory = PlatformFile(home)
            val store = DetailsStore(directory)
            val source = home.resolve("source.jpg")
            ImageIO.write(BufferedImage(32, 32, BufferedImage.TYPE_INT_RGB), "jpg", source)
            val ages = listOf(Age(0, true), Age(11, true), Age(1, false), Age(1, false, 2))
            ages.forEach { age -> store.saveImage(PlatformFile(source), age) }
            store.saveDetails(BirthdayDetails("Mia", birthday = 0L))
            assertEquals(ages, DetailsStore(directory).photos().map { it.age })
        } finally {
            home.deleteRecursively()
        }
    }

    @Test
    fun pendingAndOlderPhotosGetAnAgeOnlyOnce() = runBlocking {
        val home = createTempDirectory().toFile()
        try {
            val directory = PlatformFile(home)
            val store = DetailsStore(directory)
            val source = home.resolve("image.jpg")
            ImageIO.write(BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB), "jpg", source)
            source.copyTo(home.resolve("photo-1-2026-02-28.jpg"))
            store.saveImage(PlatformFile(source), age = null)
            val firstAge = Age(3, true)
            val saved = store.fillMissingAges(store.photos(), firstAge)
            assertEquals(listOf(0L, 1L, 2L), saved.map { it.sequence })
            val restored = DetailsStore(directory).photos()
            val afterEdit = store.fillMissingAges(restored, Age(7, true))
            assertEquals(List(3) { firstAge }, afterEdit.map { it.age })
            afterEdit.forEach { assertEquals(16, it.load().width) }
        } finally {
            home.deleteRecursively()
        }
    }
}

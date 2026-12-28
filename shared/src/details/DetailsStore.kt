package org.bb.happybirthday.details

import androidx.compose.ui.graphics.ImageBitmap
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.atomicMove
import io.github.vinceglb.filekit.compressImage
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.div
import io.github.vinceglb.filekit.exists
import io.github.vinceglb.filekit.filesDir
import io.github.vinceglb.filekit.list
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import io.github.vinceglb.filekit.readString
import io.github.vinceglb.filekit.write
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.bb.happybirthday.birthday.Age
import org.jetbrains.compose.resources.decodeToImageBitmap

internal data class BirthdayDetails(val name: String = "", val birthday: Long? = null)

internal data class BirthdayPhoto(val file: PlatformFile, val sequence: Long, val age: Age?) {
    suspend fun load(): ImageBitmap = withContext(Dispatchers.IO) {
        file.readBytes().decodeToImageBitmap()
    }
}

internal class DetailsStore(private val directory: PlatformFile = FileKit.filesDir) {
    private val details = directory / "birthday.txt"
    private val photoName = Regex("""photo-(\d+)-(?:(\d+)m|pending|\d{4}-\d{2}-\d{2})\.jpg""")

    suspend fun loadDetails(): BirthdayDetails = withContext(Dispatchers.IO) {
        if (!details.exists()) return@withContext BirthdayDetails()
        // The first line is the picker's UTC milliseconds. The remaining text is the name.
        val saved = details.readString()
        BirthdayDetails(saved.substringAfter('\n'), saved.substringBefore('\n').toLongOrNull())
    }

    suspend fun saveDetails(value: BirthdayDetails) {
        val text = "${value.birthday ?: ""}\n${value.name}"
        replace(details, "birthday.tmp", text.encodeToByteArray())
    }

    // Storing the age in the filename commits the image and its age in one atomic move.
    private fun photoFile(sequence: Long, age: Age?): PlatformFile {
        val label = age?.let { "${it.totalMonths}m" } ?: "pending"
        return directory / "photo-$sequence-$label.jpg"
    }

    suspend fun photos(): List<BirthdayPhoto> = withContext(Dispatchers.IO) {
        if (!directory.exists()) return@withContext emptyList()
        directory.list().mapNotNull { file ->
            if (file.name == "image.jpg") return@mapNotNull BirthdayPhoto(file, 0, null)
            val (number, months) = photoName.matchEntire(file.name)?.destructured ?: return@mapNotNull null
            BirthdayPhoto(file, number.toLong(), months.toIntOrNull()?.let(Age::fromMonths))
        }.sortedBy { it.sequence }
    }

    // Older versions and photos chosen before the birthday was entered lack a saved age.
    suspend fun fillMissingAges(photos: List<BirthdayPhoto>, age: Age): List<BirthdayPhoto> =
        withContext(Dispatchers.IO) {
            photos.map { photo ->
                if (photo.age != null) return@map photo
                val target = photoFile(photo.sequence, age)
                photo.file.atomicMove(target)
                photo.copy(file = target, age = age)
            }
        }

    suspend fun saveImage(source: PlatformFile, age: Age?): BirthdayPhoto = withContext(Dispatchers.IO) {
        val jpeg = FileKit.compressImage(source, quality = 90, maxWidth = 768, maxHeight = 768)
        val next = (photos().lastOrNull()?.sequence ?: 0) + 1
        val file = photoFile(next, age)
        replace(file, "image.tmp", jpeg)
        BirthdayPhoto(file, next, age)
    }

    suspend fun removeImage(photo: BirthdayPhoto) = photo.file.delete(mustExist = false)

    private suspend fun replace(target: PlatformFile, tempName: String, bytes: ByteArray) {
        val temp = directory / tempName
        temp.write(bytes)
        temp.atomicMove(target)
    }
}

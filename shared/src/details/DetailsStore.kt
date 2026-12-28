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
import io.github.vinceglb.filekit.readBytes
import io.github.vinceglb.filekit.readString
import io.github.vinceglb.filekit.write
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap

internal data class BirthdayDetails(val name: String = "", val birthday: Long? = null)

internal class DetailsStore(private val directory: PlatformFile = FileKit.filesDir) {
    private val details = directory / "birthday.txt"
    private val image = directory / "image.jpg"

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

    suspend fun loadImage(): ImageBitmap? = withContext(Dispatchers.IO) {
        if (image.exists()) image.readBytes().decodeToImageBitmap() else null
    }

    suspend fun saveImage(source: PlatformFile): ImageBitmap = withContext(Dispatchers.IO) {
        val jpeg = FileKit.compressImage(source, quality = 90, maxWidth = 768, maxHeight = 768)
        val bitmap = jpeg.decodeToImageBitmap()
        replace(image, "image.tmp", jpeg)
        bitmap
    }

    suspend fun removeImage() = image.delete(mustExist = false)

    private suspend fun replace(target: PlatformFile, tempName: String, bytes: ByteArray) {
        val temp = directory / tempName
        temp.write(bytes)
        temp.atomicMove(target)
    }
}

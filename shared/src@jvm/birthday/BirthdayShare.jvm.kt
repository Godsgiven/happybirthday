package org.bb.happybirthday.birthday

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.dialogs.openFileSaver
import io.github.vinceglb.filekit.write
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image

internal actual suspend fun shareCard(bitmap: ImageBitmap, filename: String) {
    val file = FileKit.openFileSaver(filename, defaultExtension = "png") ?: return
    withContext(Dispatchers.IO) {
        val image = Image.makeFromBitmap(bitmap.asSkiaBitmap())
        file.write(checkNotNull(image.encodeToData()).bytes)
    }
}

internal actual suspend fun shareVideo(file: PlatformFile) {
    try {
        val target = FileKit.openFileSaver("Birthday", defaultExtension = "mp4") ?: return
        target.write(file)
    } finally {
        file.delete(mustExist = false)
    }
}

package org.bb.happybirthday.birthday

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.cacheDir
import io.github.vinceglb.filekit.dialogs.shareFile
import io.github.vinceglb.filekit.div
import io.github.vinceglb.filekit.write
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image

internal actual suspend fun shareCard(bitmap: ImageBitmap, filename: String) {
    val file = FileKit.cacheDir / "$filename.png"
    withContext(Dispatchers.Default) {
        val image = Image.makeFromBitmap(bitmap.asSkiaBitmap())
        file.write(checkNotNull(image.encodeToData()).bytes)
    }
    FileKit.shareFile(file)
}

internal actual suspend fun shareVideo(file: PlatformFile) {
    FileKit.shareFile(file)
}

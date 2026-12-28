package org.bb.happybirthday.birthday

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.cacheDir
import io.github.vinceglb.filekit.dialogs.shareFile
import io.github.vinceglb.filekit.div
import io.github.vinceglb.filekit.write
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

internal actual suspend fun shareCard(bitmap: ImageBitmap, filename: String) {
    val file = FileKit.cacheDir / "$filename.png"
    withContext(Dispatchers.IO) {
        val bytes = ByteArrayOutputStream()
        check(bitmap.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, bytes))
        file.write(bytes.toByteArray())
    }
    FileKit.shareFile(file)
}

internal actual suspend fun shareVideo(file: PlatformFile) {
    FileKit.shareFile(file)
}

package org.bb.happybirthday.birthday

import androidx.compose.ui.graphics.ImageBitmap
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.cacheDir
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.div
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlin.time.Clock

internal const val VideoWidth = 720
internal const val VideoHeight = 1280
internal const val SlideSeconds = 2
// The original score has eight two-second bars followed by a two-second cadence.
internal const val MusicLoopSeconds = 16
internal const val MusicResource = "files/birthday.m4a"

internal expect suspend fun encodeVideo(
    path: String,
    count: Int,
    render: suspend (index: Int, pixels: IntArray) -> Unit,
)

internal expect suspend fun shareVideo(file: PlatformFile)

internal suspend fun createVideo(count: Int, render: suspend (Int) -> ImageBitmap) {
    val file = FileKit.cacheDir / "Birthday-${Clock.System.now().toEpochMilliseconds()}.mp4"
    try {
        withContext(Dispatchers.Default) {
            encodeVideo(file.path, count) { index, pixels ->
                render(index).readPixels(pixels)
            }
        }
        shareVideo(file)
    } catch (error: Throwable) {
        withContext(NonCancellable) { file.delete(mustExist = false) }
        throw error
    }
}

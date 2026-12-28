@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package org.bb.happybirthday.birthday

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.cacheDir
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.div
import io.github.vinceglb.filekit.exists
import io.github.vinceglb.filekit.parent
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.runBlocking
import platform.AVFoundation.AVURLAsset
import platform.AVFoundation.AVMediaTypeAudio
import platform.AVFoundation.tracksWithMediaType
import platform.CoreMedia.CMTimeGetSeconds
import platform.Foundation.NSBundle
import platform.Foundation.NSURL
import kotlin.test.Test
import kotlin.test.assertEquals

class BirthdayVideoTest {
    @Test
    fun includesFullDurationOfEndingSlide() = runBlocking {
        val file = FileKit.cacheDir / "slideshow-test.mp4"
        file.delete(mustExist = false)
        try {
            // The standalone Kotlin/Native test executable has no application resource bundle.
            val binary = PlatformFile(checkNotNull(NSBundle.mainBundle.executablePath))
            val music = generateSequence(binary.parent()) { it.parent() }
                .map { it / "shared/composeResources/$MusicResource" }
                .firstOrNull { it.exists() } ?: error("Cannot locate test music from ${binary.path}")
            encodeWithMusic(file.path, 3, NSURL.fileURLWithPath(music.path)) { _, pixels -> pixels.fill(-1) }
            val asset = AVURLAsset(NSURL.fileURLWithPath(file.path), null)
            assertEquals(6.0, CMTimeGetSeconds(asset.duration), 0.01)
            assertEquals(1, asset.tracksWithMediaType(AVMediaTypeAudio).size)
        } finally {
            file.delete(mustExist = false)
        }
    }
}

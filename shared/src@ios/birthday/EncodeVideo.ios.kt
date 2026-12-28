@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package org.bb.happybirthday.birthday

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.delete
import kotlin.coroutines.resume
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.plus
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.bb.happybirthday.resources.Res
import platform.AVFoundation.*
import platform.CoreMedia.CMTimeMake
import platform.CoreMedia.CMTimeRangeMake
import platform.CoreVideo.*
import platform.Foundation.NSURL
import platform.posix.memcpy

internal actual suspend fun encodeVideo(
    path: String,
    count: Int,
    render: suspend (index: Int, pixels: IntArray) -> Unit,
) {
    val music = checkNotNull(NSURL.URLWithString(Res.getUri(MusicResource)))
    encodeWithMusic(path, count, music, render)
}

internal suspend fun encodeWithMusic(
    path: String,
    count: Int,
    music: NSURL,
    render: suspend (index: Int, pixels: IntArray) -> Unit,
) {
    val silent = "$path.silent.mp4"
    try {
        writeFrames(silent, count, render)
        addSoundtrack(silent, path, count, music)
    } finally {
        withContext(NonCancellable) { PlatformFile(silent).delete(mustExist = false) }
    }
}

private suspend fun writeFrames(
    path: String,
    count: Int,
    render: suspend (index: Int, pixels: IntArray) -> Unit,
) {
    val writer = AVAssetWriter(NSURL.fileURLWithPath(path), AVFileTypeMPEG4, null)
    val settings = mapOf<Any?, Any?>(
        AVVideoCodecKey to AVVideoCodecTypeH264,
        AVVideoWidthKey to VideoWidth,
        AVVideoHeightKey to VideoHeight,
    )
    val input = AVAssetWriterInput(AVMediaTypeVideo, settings)
    val adaptor = AVAssetWriterInputPixelBufferAdaptor(input, null)
    writer.addInput(input)
    check(writer.startWriting())
    try {
        writer.startSessionAtSourceTime(CMTimeMake(0, 1))
        animateSlides(count, render) { pixels, tick, _ ->
            while (!input.readyForMoreMediaData) {
                check(writer.status == AVAssetWriterStatusWriting)
                delay(10)
            }
            adaptor.append(pixels, tick)
        }
        writer.endSessionAtSourceTime(CMTimeMake(count * SlideSeconds.toLong(), 1))
        input.markAsFinished()
        suspendCancellableCoroutine { continuation ->
            writer.finishWritingWithCompletionHandler { continuation.resume(Unit) }
        }
        check(writer.status == AVAssetWriterStatusCompleted)
    } finally {
        if (writer.status == AVAssetWriterStatusWriting) writer.cancelWriting()
    }
}

private fun AVAssetWriterInputPixelBufferAdaptor.append(pixels: IntArray, tick: Int) = memScoped {
    // On little-endian iOS, Compose's ARGB integers are BGRA bytes in memory.
    val ref = alloc<CVPixelBufferRefVar>()
    check(CVPixelBufferCreate(null, VideoWidth.toULong(), VideoHeight.toULong(),
        kCVPixelFormatType_32BGRA, null, ref.ptr) == kCVReturnSuccess)
    val buffer = checkNotNull(ref.value)
    try {
        check(CVPixelBufferLockBaseAddress(buffer, 0u) == kCVReturnSuccess)
        try {
            val base = checkNotNull(CVPixelBufferGetBaseAddress(buffer)).reinterpret<ByteVar>()
            val stride = CVPixelBufferGetBytesPerRow(buffer).toInt()
            pixels.usePinned { source ->
                repeat(VideoHeight) { y ->
                    memcpy(base + y * stride, source.addressOf(y * VideoWidth), (VideoWidth * 4).toULong())
                }
            }
        } finally {
            CVPixelBufferUnlockBaseAddress(buffer, 0u)
        }
        check(appendPixelBuffer(buffer, CMTimeMake(tick.toLong(), FrameRate)))
    } finally {
        CVPixelBufferRelease(buffer)
    }
}

private suspend fun addSoundtrack(silent: String, path: String, count: Int, musicUrl: NSURL) {
    val video = AVURLAsset(NSURL.fileURLWithPath(silent), null)
    val music = AVURLAsset(musicUrl, null)
    val composition = AVMutableComposition()
    val videoTrack = checkNotNull(composition.addMutableTrackWithMediaType(AVMediaTypeVideo, 0))
    val audioTrack = checkNotNull(composition.addMutableTrackWithMediaType(AVMediaTypeAudio, 0))
    val zero = CMTimeMake(0, 1)
    val duration = CMTimeMake(count * SlideSeconds.toLong(), 1)
    val picture = video.tracksWithMediaType(AVMediaTypeVideo).first() as AVAssetTrack
    check(videoTrack.insertTimeRange(CMTimeRangeMake(zero, duration), picture, zero, null))
    val score = music.tracksWithMediaType(AVMediaTypeAudio).first() as AVAssetTrack
    val ending = (count - 1) * SlideSeconds
    var offset = 0
    while (offset < ending) {
        val length = minOf(MusicLoopSeconds, ending - offset)
        val range = CMTimeRangeMake(zero, CMTimeMake(length.toLong(), 1))
        check(audioTrack.insertTimeRange(range, score, CMTimeMake(offset.toLong(), 1), null))
        offset += length
    }
    val cadence = CMTimeRangeMake(CMTimeMake(MusicLoopSeconds.toLong(), 1), CMTimeMake(SlideSeconds.toLong(), 1))
    check(audioTrack.insertTimeRange(cadence, score, CMTimeMake(offset.toLong(), 1), null))

    val export = AVAssetExportSession(composition, AVAssetExportPresetPassthrough)
    export.outputURL = NSURL.fileURLWithPath(path)
    export.outputFileType = AVFileTypeMPEG4
    suspendCancellableCoroutine { continuation ->
        continuation.invokeOnCancellation { export.cancelExport() }
        export.exportAsynchronouslyWithCompletionHandler { continuation.resume(Unit) }
    }
    check(export.status == AVAssetExportSessionStatusCompleted) { export.error.toString() }
}

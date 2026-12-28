package org.bb.happybirthday.birthday

import kotlinx.coroutines.runBlocking
import org.jcodec.common.Codec
import org.jcodec.common.io.NIOUtils
import org.jcodec.containers.mp4.demuxer.MP4Demuxer
import kotlin.io.path.createTempFile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BirthdayVideoTest {
    @Test
    fun exportsAnimatedCardsAndMusicForTheEntireVideo() = runBlocking {
        val output = createTempFile(suffix = ".mp4").toFile()
        try {
            val requested = mutableListOf<Int>()
            val count = MusicLoopSeconds / SlideSeconds + 2
            encodeVideo(output.path, count) { index, pixels ->
                requested.add(index)
                pixels.fill(0xffabcdee.toInt() + index * 100)
            }
            assertEquals((0 until count).toList(), requested)
            NIOUtils.readableChannel(output).use { channel ->
                val movie = MP4Demuxer.createMP4Demuxer(channel)
                val video = movie.videoTrack
                val audio = movie.audioTracks.single()
                assertEquals(Codec.AAC, audio.meta.codec)
                assertEquals(20.0, audio.meta.totalDuration, 0.022)
                assertEquals(20.0, video.meta.totalDuration, 0.001)
                assertTrue(video.meta.totalFrames > 2 * FrameRate)
                assertTrue(audio.nextFrame().data.hasRemaining())
            }
        } finally {
            output.delete()
        }
    }
}

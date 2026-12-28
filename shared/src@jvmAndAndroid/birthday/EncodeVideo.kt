package org.bb.happybirthday.birthday

import org.bb.happybirthday.resources.Res
import org.jcodec.codecs.h264.H264Encoder
import org.jcodec.common.AudioFormat
import org.jcodec.common.Codec
import org.jcodec.common.VideoCodecMeta
import org.jcodec.common.io.ByteBufferSeekableByteChannel
import org.jcodec.common.io.NIOUtils
import org.jcodec.common.model.ColorSpace
import org.jcodec.common.model.Packet
import org.jcodec.common.model.Packet.FrameType
import org.jcodec.common.model.Picture
import org.jcodec.common.model.Size
import org.jcodec.containers.mp4.demuxer.MP4Demuxer
import org.jcodec.containers.mp4.muxer.MP4Muxer
import org.jcodec.scale.ColorUtil
import java.io.File
import java.nio.ByteBuffer

internal actual suspend fun encodeVideo(
    path: String,
    count: Int,
    render: suspend (index: Int, pixels: IntArray) -> Unit,
) {
    NIOUtils.writableChannel(File(path)).use { channel ->
        val muxer = MP4Muxer.createMP4MuxerToChannel(channel)
        val size = Size(VideoWidth, VideoHeight)
        val meta = VideoCodecMeta.createSimpleVideoCodecMeta(size, ColorSpace.YUV420J)
        val video = muxer.addVideoTrack(Codec.H264, meta)
        val encoder = H264Encoder.createH264Encoder().apply { motionSearchRange = 2 }
        val buffer = ByteBuffer.allocate(VideoWidth * VideoHeight * 2)
        val picture = Picture.create(VideoWidth, VideoHeight, ColorSpace.RGB)
        val rgb = picture.getPlaneData(0)
        val yuv = Picture.create(VideoWidth, VideoHeight, ColorSpace.YUV420J)
        val convert = ColorUtil.getTransform(picture.color, yuv.color)
        var frame = 0L
        animateSlides(count, render) { pixels, tick, duration ->
            // JCodec represents each RGB channel as a signed byte centered on 128.
            var offset = 0
            for (argb in pixels) {
                rgb[offset++] = ((argb shr 16) - 128).toByte()
                rgb[offset++] = ((argb shr 8) - 128).toByte()
                rgb[offset++] = (argb - 128).toByte()
            }
            convert.transform(picture, yuv)
            val encoded = encoder.encodeFrame(yuv, buffer)
            val type = if (encoded.isKeyFrame) FrameType.KEY else FrameType.INTER
            val packet = Packet.createPacket(
                encoded.data, tick.toLong(), FrameRate, duration.toLong(), frame++, type, null,
            )
            video.addFrame(packet)
        }
        muxer.addSoundtrack(count)
        muxer.finish()
    }
}

private suspend fun MP4Muxer.addSoundtrack(count: Int) {
    val data = ByteBuffer.wrap(Res.readBytes(MusicResource))
    val input = ByteBufferSeekableByteChannel.readFromByteBuffer(data)
    val source = MP4Demuxer.createMP4Demuxer(input).audioTracks.single()
    val audio = addCompressedAudioTrack(Codec.AAC, AudioFormat.STEREO_48K_S16_LE)
    // Skip the AAC encoder's leading priming packet and round each cut to a packet boundary.
    source.nextFrame()
    val packets = generateSequence { source.nextFrame()?.data }.toList()
    val rate = AudioFormat.STEREO_48K_S16_LE.sampleRate
    val samples = 1024L
    fun packetAt(seconds: Int) = ((seconds * rate.toLong() + samples / 2) / samples).toInt()
    val loopPackets = packetAt(MusicLoopSeconds)
    val ending = packetAt((count - 1) * SlideSeconds)
    repeat(packetAt(count * SlideSeconds)) { frame ->
        val index = if (frame < ending) frame % loopPackets else loopPackets + (frame - ending)
        val packet = Packet.createPacket(
            packets[index].duplicate(), frame * samples, rate, samples, frame.toLong(), FrameType.KEY, null,
        )
        audio.addFrame(packet)
    }
}

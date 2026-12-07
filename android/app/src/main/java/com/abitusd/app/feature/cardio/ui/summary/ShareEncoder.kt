package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.view.Surface
import java.io.Closeable
import java.io.File
import java.nio.ByteBuffer

/** H.264 encoder fed through a canvas surface, muxed into an MP4 file. Frames come in order, one per call. */
internal class ShareEncoder(
    file: File,
    width: Int,
    height: Int,
    fps: Int,
) : Closeable {
    private val codec = MediaCodec.createEncoderByType(MIME)
    private val muxer = MediaMuxer(file.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
    private val info = MediaCodec.BufferInfo()
    private val surface: Surface
    private var track = -1
    private var muxing = false

    init {
        val format =
            MediaFormat.createVideoFormat(MIME, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, BITRATE)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }
        codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        surface = codec.createInputSurface()
        codec.start()
    }

    /** Draws one frame with [draw] and queues it; the caller paces the frames. */
    fun frame(draw: (Canvas) -> Unit) {
        val canvas = surface.lockCanvas(null)
        try {
            draw(canvas)
        } finally {
            surface.unlockCanvasAndPost(canvas)
        }
        drain(endOfStream = false)
    }

    /** Ends the stream and writes the remaining samples. */
    fun finish() {
        codec.signalEndOfInputStream()
        drain(endOfStream = true)
    }

    private fun drain(endOfStream: Boolean) {
        while (true) {
            val index = codec.dequeueOutputBuffer(info, TIMEOUT_US)
            when {
                index == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream) return
                }

                index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    track = muxer.addTrack(codec.outputFormat)
                    muxer.start()
                    muxing = true
                }

                index >= 0 -> {
                    codec.getOutputBuffer(index)?.let { write(it) }
                    codec.releaseOutputBuffer(index, false)
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) return
                }
            }
        }
    }

    private fun write(buffer: ByteBuffer) {
        val isConfig = info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0
        if (!muxing || isConfig || info.size == 0) return
        buffer.position(info.offset)
        buffer.limit(info.offset + info.size)
        muxer.writeSampleData(track, buffer, info)
    }

    override fun close() {
        runCatching { codec.stop() }
        codec.release()
        if (muxing) runCatching { muxer.stop() }
        muxer.release()
        surface.release()
    }

    private companion object {
        const val MIME = "video/avc"
        const val BITRATE = 8_000_000
        const val TIMEOUT_US = 10_000L
    }
}

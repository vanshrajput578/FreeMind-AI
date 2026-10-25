package com.jarvis.assistant.audio

import android.media.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import java.util.concurrent.atomic.AtomicInteger

class AudioPlayer {
    private var track: AudioTrack? = null
    private var job: Job? = null
    private val generation = AtomicInteger(0)
    private val queue = Channel<Pair<Int, ByteArray>>(capacity = 32)
    val levels = Channel<Float>(Channel.CONFLATED)
    fun start(scope: CoroutineScope) {
        if (track != null) return
        val min = AudioTrack.getMinBufferSize(24000, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        require(min > 0) { "24 kHz PCM playback is unsupported on this device" }
        val attrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANT).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
        val fmt = AudioFormat.Builder().setSampleRate(24000).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build()
        val t = AudioTrack(attrs, fmt, maxOf(min, 8192), AudioTrack.MODE_STREAM, AudioManager.AUDIO_SESSION_ID_GENERATE)
        check(t.state == AudioTrack.STATE_INITIALIZED) { t.release(); "Audio output initialization failed" }
        track = t; t.play()
        job = scope.launch(Dispatchers.IO) {
            for ((g, bytes) in queue) {
                if (g != generation.get()) continue
                levels.trySend(AudioUtils.pcm16Rms(bytes))
                var off = 0
                while (off < bytes.size && isActive && g == generation.get()) {
                    val n = t.write(bytes, off, bytes.size - off, AudioTrack.WRITE_BLOCKING)
                    if (n < 0) throw IllegalStateException("Audio output write failed ($n)")
                    if (n == 0) yield() else off += n
                }
            }
        }
    }
    fun enqueue(bytes: ByteArray) { queue.trySend(generation.get() to bytes) }
    fun flushAndClear() {
        generation.incrementAndGet()
        while (queue.tryReceive().isSuccess) {}
        track?.let { runCatching { it.pause(); it.flush(); it.play() } }
        levels.trySend(0f)
    }
    suspend fun stop() {
        flushAndClear(); job?.cancelAndJoin(); job = null
        track?.let { runCatching { it.pause(); it.flush(); it.stop() }; it.release() }; track = null
    }
}

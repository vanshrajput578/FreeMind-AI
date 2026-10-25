package com.jarvis.assistant.audio

import android.media.*
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.NoiseSuppressor
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import java.util.concurrent.atomic.AtomicBoolean

class AudioRecorder {
    private var record: AudioRecord? = null
    private var worker: Job? = null
    private var aec: AcousticEchoCanceler? = null
    private var ns: NoiseSuppressor? = null
    private val muted = AtomicBoolean(false)
    val chunks = Channel<ByteArray>(Channel.BUFFERED)
    val levels = Channel<Float>(Channel.CONFLATED)
    fun setMuted(value: Boolean) { muted.set(value) }
    fun start(scope: CoroutineScope) {
        check(record == null) { "Recorder already active" }
        val min = AudioRecord.getMinBufferSize(16000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        require(min > 0) { "16 kHz PCM microphone capture is unsupported on this device" }
        val r = AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION, 16000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, maxOf(min, 4096))
        check(r.state == AudioRecord.STATE_INITIALIZED) { r.release(); "Microphone initialization failed" }
        record = r
        if (AcousticEchoCanceler.isAvailable()) aec = AcousticEchoCanceler.create(r.audioSessionId)?.apply { enabled = true }
        if (NoiseSuppressor.isAvailable()) ns = NoiseSuppressor.create(r.audioSessionId)?.apply { enabled = true }
        r.startRecording()
        worker = scope.launch(Dispatchers.IO) {
            val frame = ByteArray(AudioUtils.chunkSize())
            var used = 0
            try {
                while (isActive) {
                    val n = r.read(frame, used, frame.size - used, AudioRecord.READ_BLOCKING)
                    if (n < 0) throw IllegalStateException("Microphone read failed ($n)")
                    used += n
                    if (used == frame.size) {
                        levels.trySend(AudioUtils.pcm16Rms(frame))
                        if (!muted.get()) chunks.send(frame.copyOf())
                        used = 0
                    }
                }
            } finally { }
        }
    }
    suspend fun stop() {
        worker?.cancelAndJoin(); worker = null
        record?.let { runCatching { if (it.recordingState == AudioRecord.RECORDSTATE_RECORDING) it.stop() }; it.release() }
        record = null
        aec?.release(); aec = null; ns?.release(); ns = null
        while (chunks.tryReceive().isSuccess) {}
    }
}

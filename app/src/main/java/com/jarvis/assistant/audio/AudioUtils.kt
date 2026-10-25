package com.jarvis.assistant.audio

import kotlin.math.sqrt

object AudioUtils {
    fun pcm16Rms(bytes: ByteArray, length: Int = bytes.size): Float {
        val n = (length.coerceIn(0, bytes.size) / 2)
        if (n == 0) return 0f
        var sum = 0.0
        for (i in 0 until n) {
            val sample = ((bytes[i * 2 + 1].toInt() shl 8) or (bytes[i * 2].toInt() and 0xff)).toShort().toInt()
            sum += sample.toDouble() * sample.toDouble()
        }
        return (sqrt(sum / n) / 32768.0).toFloat().coerceIn(0f, 1f)
    }
    fun chunkSize(sampleRate: Int = 16000, milliseconds: Int = 40) = sampleRate * milliseconds / 1000 * 2
}

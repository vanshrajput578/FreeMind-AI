package com.jarvis.assistant

import com.jarvis.assistant.audio.AudioUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class AudioUtilsTest {
    @Test fun silenceHasZeroRms() { assertEquals(0f, AudioUtils.pcm16Rms(ByteArray(128)), 0.0001f) }
    @Test fun chunkIsFortyMillisecondsAt16KhzPcm16() { assertEquals(1280, AudioUtils.chunkSize()) }
    @Test fun fullScalePositiveSampleIsNormalized() {
        val bytes = byteArrayOf(0xff.toByte(), 0x7f)
        assertEquals(32767f / 32768f, AudioUtils.pcm16Rms(bytes), 0.0001f)
    }
}

package io.github.nailik.androidresampler.unity

import io.github.nailik.androidresampler.Resampler
import io.github.nailik.androidresampler.ResamplerConfiguration
import io.github.nailik.androidresampler.data.ResamplerChannel
import io.github.nailik.androidresampler.data.ResamplerQuality
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * Unity-friendly static bridge API. Unity can call these via AndroidJavaClass/AndroidJavaObject.
 * Manages multiple resampler instances keyed by a Long handle.
 */
object UnityResamplerBridge {

    private val nextId = AtomicLong(1L)
    private val instances = ConcurrentHashMap<Long, Resampler>()

    @JvmStatic
    fun create(
        qualityIndex: Int,
        inputChannelCount: Int,
        inputSampleRate: Int,
        outputChannelCount: Int,
        outputSampleRate: Int
    ): Long {
        val quality = ResamplerQuality.values().getOrElse(qualityIndex) { ResamplerQuality.MEDIUM }
        val inputChannel = toChannel(inputChannelCount)
        val outputChannel = toChannel(outputChannelCount)
        val configuration = ResamplerConfiguration(
            quality = quality,
            inputChannel = inputChannel,
            inputSampleRate = inputSampleRate,
            outputChannel = outputChannel,
            outputSampleRate = outputSampleRate
        )
        val resampler = Resampler(configuration)
        val id = nextId.getAndIncrement()
        instances[id] = resampler
        return id
    }

    @JvmStatic
    fun process(handle: Long, inputPcm16Le: ByteArray): ByteArray {
        val instance = instances[handle]
            ?: error("Resampler handle not found: $handle")
        return instance.resample(inputPcm16Le)
    }

    @JvmStatic
    fun dispose(handle: Long) {
        val instance = instances.remove(handle) ?: return
        instance.dispose()
    }

    private fun toChannel(count: Int): ResamplerChannel {
        return when (count) {
            1 -> ResamplerChannel.MONO
            2 -> ResamplerChannel.STEREO
            else -> error("Unsupported channel count: $count")
        }
    }
}








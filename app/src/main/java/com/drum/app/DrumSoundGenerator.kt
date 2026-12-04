package com.drum.app

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.PI
import kotlin.random.Random

/**
 * Membuat suara drum secara sintetis (tanpa file audio eksternal)
 * dan memutarnya langsung lewat AudioTrack.
 */
object DrumSoundGenerator {
    private const val SAMPLE_RATE = 44100

    enum class DrumType { KICK, SNARE, HIHAT_CLOSED, HIHAT_OPEN, TOM_LOW, TOM_HIGH, CRASH, CLAP }

    private val cache = HashMap<DrumType, ShortArray>()

    fun play(type: DrumType) {
        val samples = cache.getOrPut(type) { generate(type) }
        playSamples(samples)
    }

    private fun playSamples(samples: ShortArray) {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minBuf, samples.size * 2))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(samples, 0, samples.size)
        track.setNotificationMarkerPosition(samples.size)
        track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
            override fun onMarkerReached(t: AudioTrack?) {
                try { t?.stop(); t?.release() } catch (_: Exception) {}
            }
            override fun onPeriodicNotification(t: AudioTrack?) {}
        })
        track.play()
    }

    private fun generate(type: DrumType): ShortArray {
        return when (type) {
            DrumType.KICK -> synthKick()
            DrumType.SNARE -> synthSnare()
            DrumType.HIHAT_CLOSED -> synthHiHat(durationMs = 60, decay = 35.0)
            DrumType.HIHAT_OPEN -> synthHiHat(durationMs = 300, decay = 8.0)
            DrumType.TOM_LOW -> synthTom(freqStart = 180.0, freqEnd = 90.0, durationMs = 300)
            DrumType.TOM_HIGH -> synthTom(freqStart = 260.0, freqEnd = 140.0, durationMs = 250)
            DrumType.CRASH -> synthHiHat(durationMs = 900, decay = 3.0)
            DrumType.CLAP -> synthClap()
        }
    }

    private fun synthKick(): ShortArray {
        val durationMs = 350
        val n = SAMPLE_RATE * durationMs / 1000
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 150.0 * exp(-t * 18.0) + 40.0
            val env = exp(-t * 9.0)
            val sample = sin(2.0 * PI * freq * t) * env
            out[i] = (sample * Short.MAX_VALUE * 0.9).toInt().toShort()
        }
        return out
    }

    private fun synthSnare(): ShortArray {
        val durationMs = 200
        val n = SAMPLE_RATE * durationMs / 1000
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 22.0)
            val tone = sin(2.0 * PI * 180.0 * t) * 0.3
            val noise = (Random.nextDouble(-1.0, 1.0)) * 0.7
            val sample = (tone + noise) * env
            out[i] = (sample * Short.MAX_VALUE * 0.8).toInt().toShort()
        }
        return out
    }

    private fun synthHiHat(durationMs: Int, decay: Double): ShortArray {
        val n = SAMPLE_RATE * durationMs / 1000
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * decay)
            val noise = Random.nextDouble(-1.0, 1.0)
            val sample = noise * env
            out[i] = (sample * Short.MAX_VALUE * 0.5).toInt().toShort()
        }
        return out
    }

    private fun synthTom(freqStart: Double, freqEnd: Double, durationMs: Int): ShortArray {
        val n = SAMPLE_RATE * durationMs / 1000
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / n
            val freq = freqStart + (freqEnd - freqStart) * progress
            val env = exp(-t * 6.0)
            val sample = sin(2.0 * PI * freq * t) * env
            out[i] = (sample * Short.MAX_VALUE * 0.85).toInt().toShort()
        }
        return out
    }

    private fun synthClap(): ShortArray {
        val durationMs = 180
        val n = SAMPLE_RATE * durationMs / 1000
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val burstEnv = if ((i / (SAMPLE_RATE / 100)) % 3 == 0) 1.0 else 0.6
            val env = exp(-t * 14.0) * burstEnv
            val noise = Random.nextDouble(-1.0, 1.0)
            val sample = noise * env
            out[i] = (sample * Short.MAX_VALUE * 0.6).toInt().toShort()
        }
        return out
    }
}

package com.peaceplace.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class PeaceAudio {

    @Volatile private var running = false
    @Volatile var isMuted: Boolean = false
    @Volatile private var sparkleTimer = 0f
    private var workerThread: Thread? = null

    private val sampleRate = 22050

    // Peaceful Ghibli-style dreamy chords & pentatonic notes (Hz)
    private val chords = arrayOf(
        doubleArrayOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
        doubleArrayOf(196.00, 246.94, 293.66, 329.63), // G6
        doubleArrayOf(164.81, 196.00, 246.94, 293.66), // Em7
        doubleArrayOf(220.00, 261.63, 329.63, 392.00), // Am7
        doubleArrayOf(146.83, 174.61, 220.00, 261.63), // Dm7
        doubleArrayOf(196.00, 261.63, 293.66, 392.00), // G7sus4
        doubleArrayOf(130.81, 196.00, 246.94, 329.63), // Cmaj7
        doubleArrayOf(130.81, 196.00, 261.63, 329.63)  // C add9
    )

    private val melodyNotes = doubleArrayOf(
        523.25, 659.25, 587.33, 523.25, 440.00, 523.25, 587.33, 659.25,
        783.99, 659.25, 587.33, 523.25, 440.00, 392.00, 440.00, 523.25
    )

    fun triggerSparkle() {
        sparkleTimer = 1.0f
    }

    fun start() {
        if (running) return
        running = true
        workerThread = thread(start = true, isDaemon = true, name = "PeaceMusic") {
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf * 2, sampleRate / 2))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()

                val chunkSamples = 512
                val buffer = ShortArray(chunkSamples)
                val delayLen = (sampleRate * 0.32).toInt()
                val delayBuf = DoubleArray(delayLen)
                var delayIdx = 0

                val beatSamples = (sampleRate * 0.72).toInt() // calm ~83 BPM quarter note
                var totalSample = 0L

                while (running) {
                    for (i in 0 until chunkSamples) {
                        if (isMuted) {
                            buffer[i] = 0
                            totalSample++
                            continue
                        }

                        val t = totalSample.toDouble() / sampleRate
                        val stepIndex = (totalSample / beatSamples).toInt()
                        val sampleInBeat = (totalSample % beatSamples).toDouble() / sampleRate

                        val chordIdx = (stepIndex / 2) % chords.size
                        val chord = chords[chordIdx]
                        val chordLocalT = ((totalSample % (beatSamples * 2)).toDouble()) / sampleRate

                        // Warm soft pad + gentle harp arpeggio
                        val padEnv = (1.0 - exp(-chordLocalT * 4.0)) * exp(-chordLocalT * 0.65)
                        var padSum = 0.0
                        for (c in chord.indices) {
                            val arpStart = c * 0.14
                            if (chordLocalT > arpStart) {
                                val dt = chordLocalT - arpStart
                                val arpEnv = (1.0 - exp(-dt * 28.0)) * exp(-dt * 1.4)
                                val freq = chord[c]
                                padSum += (sin(2.0 * PI * freq * t) + 0.18 * sin(4.0 * PI * freq * t)) * arpEnv * 0.18
                            }
                        }
                        padSum += sin(2.0 * PI * chord[0] * 0.5 * t) * padEnv * 0.16

                        // Delicate anime music-box / flute melody
                        val melNote = melodyNotes[stepIndex % melodyNotes.size]
                        val melEnv = (1.0 - exp(-sampleInBeat * 30.0)) * exp(-sampleInBeat * 2.3)
                        val melody = (sin(2.0 * PI * melNote * t) + 0.12 * sin(4.0 * PI * melNote * t)) * melEnv * 0.22

                        // Sparkle chime when learning something or leveling up
                        var chime = 0.0
                        if (sparkleTimer > 0.001f) {
                            val spFreq = if (sparkleTimer > 0.65f) 1046.5 else if (sparkleTimer > 0.35f) 1318.5 else 1567.98
                            chime = sin(2.0 * PI * spFreq * t) * sparkleTimer * 0.20
                            sparkleTimer = (sparkleTimer - 0.00009f).coerceAtLeast(0f)
                        }

                        val dry = padSum + melody + chime
                        val delayed = delayBuf[delayIdx]
                        delayBuf[delayIdx] = dry + delayed * 0.32
                        delayIdx = (delayIdx + 1) % delayLen

                        val mixed = (dry * 0.78 + delayed * 0.35) * 20000.0
                        buffer[i] = mixed.coerceIn(-29000.0, 29000.0).toInt().toShort()
                        totalSample++
                    }
                    track.write(buffer, 0, chunkSamples)
                }
            } catch (_: Exception) {
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {}
            }
        }
    }

    fun stop() {
        running = false
        workerThread = null
    }
}

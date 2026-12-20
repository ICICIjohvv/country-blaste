package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

class SoundEngine(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile var sfxEnabled = true
    @Volatile var voiceEnabled = true
    @Volatile var vibEnabled = true
    @Volatile var musicEnabled = true

    private val sampleRate = 22050
    private val pentatonic = floatArrayOf(523f, 659f, 784f, 1047f, 1319f, 1568f, 2093f)

    @Volatile private var tts: TextToSpeech? = null
    @Volatile private var ttsReady = false
    @Volatile private var ttsInitStarted = false

    private var musicJob: Job? = null
    private val activeMusicTrack = AtomicReference<AudioTrack?>(null)
    private val pcmCache = ConcurrentHashMap<String, ShortArray>()
    private val voiceCache = ConcurrentHashMap<String, Voice?>()
    private val activeSfxCount = AtomicInteger(0)
    @Volatile private var lastTickMs = 0L

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Throwable) {
        null
    }

    // Precomputed 32-beat chord arpeggio PCM loop so background music uses near-zero CPU during gameplay.
    private val precomputedMusicBeats: Array<ShortArray> by lazy {
        val chords = arrayOf(
            floatArrayOf(261.63f, 329.63f, 392.00f),
            floatArrayOf(220.00f, 261.63f, 329.63f),
            floatArrayOf(174.61f, 220.00f, 261.63f),
            floatArrayOf(196.00f, 246.94f, 293.66f)
        )
        val arp = intArrayOf(0, 1, 2, 1, 2, 1, 2, 1)
        val stepSamples = (sampleRate * 0.30f).toInt()
        Array(32) { step ->
            val chord = chords[(step ushr 3) and 3]
            val beat = step and 7
            val arpFreq = chord[arp[beat]] * 2f
            val bassFreq = chord[0] / 2f
            val buf = ShortArray(stepSamples)
            for (i in 0 until stepSamples) {
                val t = i.toFloat() / sampleRate
                val env = exp(-t * 5.2f)
                var v = triangle(arpFreq, t) * 0.032f * env
                if (beat == 0) {
                    v += triangle(bassFreq, t) * 0.055f * exp(-t * 2.5f)
                }
                if (beat == 4) {
                    v += sin(2f * PI.toFloat() * chord[2] * 4f * t) * 0.016f * exp(-t * 6f)
                }
                buf[i] = (v.coerceIn(-0.9f, 0.9f) * Short.MAX_VALUE).toInt().toShort()
            }
            buf
        }
    }

    init {
        scope.launch {
            delay(450L)
            ensureTtsInit()
        }
    }

    private fun ensureTtsInit() {
        if (ttsInitStarted) return
        ttsInitStarted = true
        try {
            tts = TextToSpeech(appContext) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                if (ttsReady) {
                    voiceCache.clear()
                }
            }
        } catch (_: Throwable) {
            ttsReady = false
        }
    }

    fun buzz(ms: Long) {
        if (!vibEnabled) return
        val v = vibrator ?: return
        scope.launch {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(ms)
                }
            } catch (_: Throwable) {
            }
        }
    }

    fun buzzPattern(timings: LongArray) {
        if (!vibEnabled) return
        val v = vibrator ?: return
        scope.launch {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createWaveform(timings, -1))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(timings, -1)
                }
            } catch (_: Throwable) {
            }
        }
    }

    private fun localeFor(lang: String): Locale = when (lang) {
        "hi" -> Locale("hi", "IN")
        "es" -> Locale("es", "ES")
        "fr" -> Locale("fr", "FR")
        else -> Locale.US
    }

    private fun pickBestMaleVoice(engine: TextToSpeech, lang: String): Pair<Voice?, Boolean> {
        val locale = localeFor(lang)
        val cached = voiceCache[lang]
        if (cached != null) return cached to isKnownMaleName(cached.name)

        val voices = try {
            engine.voices?.toList().orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
        if (voices.isEmpty()) return null to false

        val langMatches = voices.filter { v ->
            v.locale?.language?.equals(locale.language, ignoreCase = true) == true
        }
        val pool = langMatches.ifEmpty { voices }

        var best: Voice? = null
        var bestScore = Int.MIN_VALUE
        for (v in pool) {
            var score = 0
            val name = v.name.lowercase(Locale.ROOT)
            val features = v.features.orEmpty().joinToString(" ").lowercase(Locale.ROOT)

            val isFemale = isKnownFemaleName(name) || features.contains("female")
            val isMale = !isFemale && (isKnownMaleName(name) || features.contains("male"))

            if (isMale) {
                score += 300
            }
            if (isFemale) {
                score -= 300
            }
            if (v.locale?.country?.equals(locale.country, ignoreCase = true) == true) {
                score += 60
            }
            if (!v.isNetworkConnectionRequired) {
                score += 50 // Zero network delay on mobile
            }
            if (v.quality >= Voice.QUALITY_VERY_HIGH) score += 25
            else if (v.quality >= Voice.QUALITY_HIGH) score += 15
            if (v.latency <= Voice.LATENCY_NORMAL) score += 10

            if (score > bestScore) {
                bestScore = score
                best = v
            }
        }

        if (best != null) {
            voiceCache[lang] = best
        }
        val confirmedMale = best != null && !isKnownFemaleName(best.name) && isKnownMaleName(best.name)
        return best to confirmedMale
    }

    private fun isKnownMaleName(raw: String): Boolean {
        val n = raw.lowercase(Locale.ROOT)
        if (isKnownFemaleName(n)) return false
        val maleTokens = arrayOf(
            "baritone", "iol", "iom", "tpd", "rjs", "gbd", "hid", "hie",
            "eef", "esd", "esf", "frd", "frb", "end", "ene", "aub",
            "david", "daniel", "mark", "george", "alex", "fred", "guy", "ryan",
            "rishi", "hemant", "prabhat", "madhav", "kunal", "ravi",
            "jorge", "diego", "pablo", "thomas", "henri", "stefan",
            "en-us-x-tpd", "en-us-x-iol", "en-us-x-iom", "en-gb-x-gbd", "en-gb-x-rjs",
            "en-au-x-aud", "hi-in-x-hid", "hi-in-x-hie"
        )
        val hasExactMaleWord = Regex("\\bmale\\b|\\bpaul\\b").containsMatchIn(n)
        return hasExactMaleWord || maleTokens.any { n.contains(it) }
    }

    private fun isKnownFemaleName(raw: String): Boolean {
        val n = raw.lowercase(Locale.ROOT)
        val femaleTokens = arrayOf(
            "female", "tpf", "iob", "sfb", "hif", "hia", "hic", "fra", "frc", "esa", "esb",
            "zoe", "zira", "samantha", "susan", "aria", "jenny", "heera", "kalpana",
            "lekha", "swara", "monica", "paulina", "amelie", "julie", "hazel", "karen",
            "elena", "lucia", "carmen", "aditi", "raveena"
        )
        return femaleTokens.any { n.contains(it) }
    }

    /**
     * Heavy Tekken-style arena announcer voice:
     * 1) Selects a real local male voice when available.
     * 2) Keeps pitch in the natural deep baritone sweet-spot (0.76–0.82) to avoid robotic TTS artifacts.
     * 3) Pairs speech with a warm cinematic sub-bass arena boom.
     */
    fun say(text: String, lang: String, heavy: Boolean = false) {
        if (!voiceEnabled) return
        if (heavy) announcerBoom()

        scope.launch {
            if (!ttsInitStarted) {
                ensureTtsInit()
                delay(220L)
            }
            val engine = tts ?: return@launch
            if (!ttsReady) return@launch
            if (heavy) delay(35L) // Let arena boom hit right before the voice enters

            try {
                val locale = localeFor(lang)
                val (maleVoice, isMale) = pickBestMaleVoice(engine, lang)
                if (maleVoice != null) {
                    engine.voice = maleVoice
                } else {
                    engine.language = locale
                }

                // Natural deep baritone without robotic phase-vocoder distortion (<0.70 sounds metallic on Android)
                val pitch = when {
                    heavy && isMale -> 0.80f
                    heavy -> 0.75f
                    isMale -> 0.88f
                    else -> 0.84f
                }
                val rate = if (heavy) 0.90f else 0.96f
                engine.setPitch(pitch)
                engine.setSpeechRate(rate)

                val deliveredText = if (heavy) formatTekkenDelivery(text) else text
                engine.speak(deliveredText, TextToSpeech.QUEUE_FLUSH, null, "cb_${System.nanoTime()}")
            } catch (_: Throwable) {
            }
        }
    }

    private fun formatTekkenDelivery(raw: String): String {
        val clean = raw.trim()
        if (clean.isEmpty()) return clean
        return if (clean.endsWith("!") || clean.endsWith(".")) clean else "$clean!"
    }

    fun stopVoice() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun startMusic() {
        if (!musicEnabled || musicJob?.isActive == true) return

        // Stream precomputed PCM slices through ONE persistent AudioTrack in small 50ms chunks for instant stop & zero CPU churn.
        musicJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val beats = precomputedMusicBeats
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val chunkSamples = sampleRate / 20 // ~50ms chunks
                val bufSizeBytes = maxOf(minBuf * 2, beats[0].size * 2)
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
                    .setBufferSizeInBytes(bufSizeBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                activeMusicTrack.set(track)
                track.play()
                var step = 0
                while (isActive && musicEnabled) {
                    val beatBuf = beats[step and 31]
                    var offset = 0
                    while (offset < beatBuf.size && isActive && musicEnabled) {
                        val len = min(chunkSamples, beatBuf.size - offset)
                        val written = track.write(beatBuf, offset, len)
                        if (written <= 0) break
                        offset += written
                    }
                    step++
                }
            } catch (_: Throwable) {
            } finally {
                activeMusicTrack.compareAndSet(track, null)
                try {
                    track?.pause()
                    track?.flush()
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
        val t = activeMusicTrack.getAndSet(null)
        if (t != null) {
            try {
                t.pause()
                t.flush()
                t.stop()
                t.release()
            } catch (_: Exception) {
            }
        }
    }

    fun click() = playCachedSynth("click", 0.045f) { t ->
        square(700f, t) * 0.05f * exp(-t * 45f)
    }

    fun pick() = playCachedSynth("pick", 0.08f) { t ->
        val f = 420f * 1.95f.pow(t / 0.08f)
        sin(2f * PI.toFloat() * f * t) * 0.14f * exp(-t * 20f)
    }

    fun tick() {
        val now = SystemClock.uptimeMillis()
        if (now - lastTickMs < 48L) return
        lastTickMs = now
        playCachedSynth("tick", 0.03f) { t ->
            triangle(1600f, t) * 0.05f * exp(-t * 65f)
        }
    }

    fun bad() = playCachedSynth("bad", 0.20f) { t ->
        val f1 = 210f * 0.52f.pow(t / 0.14f)
        val f2 = 150f * 0.48f.pow(t / 0.20f)
        (square(f1, t) * 0.08f + sin(2f * PI.toFloat() * f2 * t) * 0.18f) * exp(-t * 10f)
    }

    fun place() = playCachedSynth("place", 0.14f) { t ->
        val f = 230f * 0.3f.pow(t / 0.13f)
        (sin(2f * PI.toFloat() * f * t) * 0.42f * exp(-t * 18f)) +
            (square(950f, t) * 0.04f * exp(-t * 60f))
    }

    fun refill() = playCachedSynth("refill", 0.30f) { t ->
        var v = (Random.nextFloat() * 2f - 1f) * 0.05f * exp(-t * 8f)
        for (i in 0..2) {
            val dt = t - (0.08f + i * 0.06f)
            if (dt >= 0f) {
                v += sin(2f * PI.toFloat() * (520f + i * 150f) * dt) * 0.09f * exp(-dt * 22f)
            }
        }
        v
    }

    fun clear(lines: Int, combo: Int) = playCachedSynth("clr_${min(lines, 4)}_${min(combo, 8)}", 0.45f) { t ->
        val shift = 2f.pow(min(combo, 12) / 12f)
        var v = sin(2f * PI.toFloat() * (110f * 0.36f.pow(min(t / 0.32f, 1f))) * t) * 0.32f * exp(-t * 10f)
        val cnt = min(lines + 3, 7)
        for (i in 0 until cnt) {
            val dt = t - (0.03f + i * 0.045f)
            if (dt >= 0f) {
                v += triangle(pentatonic[i] * shift, dt) * 0.11f * exp(-dt * 12f)
            }
        }
        v
    }

    fun bomb() = playCachedSynth("bomb", 0.55f) { t ->
        val f = 85f * 0.33f.pow(t / 0.55f)
        val noise = (Random.nextFloat() * 2f - 1f) * 0.24f * exp(-t * 4.5f)
        noise + saw(f, t) * 0.28f * exp(-t * 5f)
    }

    fun power() = playCachedSynth("power", 0.32f) { t ->
        var v = 0f
        val freqs = floatArrayOf(440f, 660f, 880f)
        freqs.forEachIndexed { i, f ->
            val dt = t - i * 0.075f
            if (dt >= 0f) v += triangle(f, dt) * 0.14f * exp(-dt * 14f)
        }
        v
    }

    fun startFanfare() = playCachedSynth("start", 0.65f) { t ->
        val freqs = floatArrayOf(392f, 494f, 587f, 784f, 988f)
        var v = sin(2f * PI.toFloat() * (98f * (1f + t)) * t) * 0.18f * exp(-t * 4f)
        freqs.forEachIndexed { i, f ->
            val dt = t - i * 0.075f
            if (dt >= 0f) v += triangle(f, dt) * 0.12f * exp(-dt * 8f)
        }
        v
    }

    // Warm cinematic Tekken-arena bass drop behind announcer speech (clean sine + warm punch, zero harsh square buzz)
    fun announcerBoom() = playCachedSynth("ann_boom", 0.34f) { t ->
        val subFreq = 92f * 0.42f.pow(min(t / 0.26f, 1f))
        val punch = sin(2f * PI.toFloat() * subFreq * t) * 0.42f * exp(-t * 8.5f)
        val warmth = sin(2f * PI.toFloat() * (subFreq * 0.5f) * t) * 0.26f * exp(-t * 6.5f)
        val hit = (Random.nextFloat() * 2f - 1f) * 0.09f * exp(-t * 42f)
        punch + warmth + hit
    }

    fun gameOver() = playCachedSynth("gameover", 0.75f) { t ->
        val f = 320f * 0.18f.pow(t / 0.75f)
        saw(f, t) * 0.18f * exp(-t * 3.2f)
    }

    fun stamp() = playCachedSynth("stamp", 0.35f) { t ->
        var v = square(300f * 0.53f.pow(min(t / 0.08f, 1f)), t) * 0.12f * exp(-t * 25f)
        if (t > 0.08f) v += triangle(880f, t - 0.08f) * 0.12f * exp(-(t - 0.08f) * 14f)
        if (t > 0.16f) v += triangle(1320f, t - 0.16f) * 0.10f * exp(-(t - 0.16f) * 12f)
        v
    }

    fun good() = playCachedSynth("good", 0.28f) { t ->
        var v = triangle(784f, t) * 0.14f * exp(-t * 14f)
        if (t > 0.09f) v += triangle(1047f, t - 0.09f) * 0.14f * exp(-(t - 0.09f) * 12f)
        v
    }

    fun bestFanfare() = playCachedSynth("best", 0.55f) { t ->
        val freqs = floatArrayOf(523f, 659f, 784f, 1047f, 1319f)
        var v = 0f
        freqs.forEachIndexed { i, f ->
            val dt = t - i * 0.08f
            if (dt >= 0f) v += triangle(f, dt) * 0.13f * exp(-dt * 10f)
        }
        v
    }

    private inline fun playCachedSynth(key: String, durationSec: Float, crossinline gen: (Float) -> Float) {
        if (!sfxEnabled && key != "ann_boom") return
        if (activeSfxCount.get() >= 4) return
        scope.launch {
            val buf = pcmCache[key] ?: run {
                val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
                val created = ShortArray(count)
                for (i in 0 until count) {
                    val t = i.toFloat() / sampleRate
                    val s = gen(t).coerceIn(-0.92f, 0.92f)
                    created[i] = (s * Short.MAX_VALUE).toInt().toShort()
                }
                if (pcmCache.size < 36) {
                    pcmCache.putIfAbsent(key, created)
                }
                created
            }
            playPcm(buf)
        }
    }

    private fun playPcm(samples: ShortArray) {
        if (activeSfxCount.incrementAndGet() > 4) {
            activeSfxCount.decrementAndGet()
            return
        }
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBuf, samples.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            val ms = (samples.size * 1000L / sampleRate) + 40L
            scope.launch {
                try {
                    delay(ms)
                    track.stop()
                    track.release()
                } catch (_: Exception) {
                } finally {
                    activeSfxCount.decrementAndGet()
                }
            }
        } catch (_: Throwable) {
            activeSfxCount.decrementAndGet()
        }
    }

    private fun square(freq: Float, t: Float): Float =
        if (sin(2f * PI.toFloat() * freq * t) >= 0f) 1f else -1f

    private fun triangle(freq: Float, t: Float): Float {
        val phase = (freq * t) % 1f
        return 4f * abs(phase - 0.5f) - 1f
    }

    private fun saw(freq: Float, t: Float): Float {
        val phase = (freq * t) % 1f
        return 2f * phase - 1f
    }

    fun release() {
        stopMusic()
        pcmCache.clear()
        voiceCache.clear()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
    }
}

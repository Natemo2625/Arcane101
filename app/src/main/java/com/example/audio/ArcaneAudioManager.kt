package com.example.audio

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.example.model.MagicSchool
import com.example.model.SpellKind
import com.example.model.SpiralZone
import com.example.settings.GameSettingsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

enum class AudioChannel {
    SPELL_SFX,
    DIALOGUE
}

object ArcaneAudioManager {
    private const val SAMPLE_RATE = 22050
    private const val BUFFER_SAMPLES = 1024
    private const val TABLE_SIZE = 2048
    private const val PREF_NAME = "arcane_audio_prefs"
    private const val KEY_MUTED = "audio_muted"

    private val sinTable = FloatArray(TABLE_SIZE) { i ->
        sin(2.0 * PI * i / TABLE_SIZE).toFloat()
    }

    private data class DialogueGrain(
        val freqHz: Float,
        val endFreqHz: Float,
        val delaySamples: Int,
        val durationSamples: Int,
        val amplitude: Float,
        val timbre: SynthTimbre,
        val channel: AudioChannel = AudioChannel.DIALOGUE,
        val noiseMix: Float = 0f,
        val attack: Float = 0.08f,
        val release: Float = 0.32f
    )

    private data class ActiveVoice(
        var freqHz: Float,
        val endFreqHz: Float,
        var phase: Float = 0f,
        var ageSamples: Int = 0,
        val durationSamples: Int,
        val amplitude: Float,
        val timbre: SynthTimbre,
        val channel: AudioChannel = AudioChannel.DIALOGUE,
        val noiseMix: Float = 0f,
        val attack: Float = 0.08f,
        val release: Float = 0.32f
    )

    private val lock = ReentrantLock()
    private val wakeCondition = lock.newCondition()
    private var initialized = false
    private var prefs: SharedPreferences? = null
    private var workerThread: Thread? = null

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    @Volatile private var appInForeground = true
    @Volatile private var desiredScore: MusicScore = ArcaneMusicThemes.resolveSceneScore(
        inAuthOrMenu = true,
        inDuel = false,
        duelIsBoss = false,
        duelIsPvp = false,
        zone = SpiralZone.WIZARD_COMMONS,
        equippedCastleId = "castle_dorm"
    )

    private val pendingGrains = ConcurrentLinkedQueue<DialogueGrain>()

    fun init(context: Context) {
        synchronized(this) {
            if (initialized) return
            initialized = true
            val appCtx = context.applicationContext
            GameSettingsManager.init(appCtx)
            val sp = appCtx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            prefs = sp
            _isMuted.value = GameSettingsManager.current.masterMuted
            GameSettingsManager.registerAudioMuteCallback { muted ->
                syncMutedState(muted)
            }
            startAudioLoop()
        }
    }

    fun toggleMute() {
        setMuted(!_isMuted.value)
    }

    fun setMuted(muted: Boolean) {
        GameSettingsManager.setMasterMuted(muted)
        syncMutedState(muted)
    }

    private fun syncMutedState(muted: Boolean) {
        _isMuted.value = muted
        prefs?.edit()?.putBoolean(KEY_MUTED, muted)?.apply()
        if (muted) {
            pendingGrains.clear()
        }
        lock.withLock {
            wakeCondition.signalAll()
        }
    }

    fun setAppForeground(inForeground: Boolean) {
        appInForeground = inForeground
        if (!inForeground) {
            pendingGrains.clear()
        }
        lock.withLock {
            wakeCondition.signalAll()
        }
    }

    fun setSceneMusic(
        inAuthOrMenu: Boolean,
        inDuel: Boolean,
        duelIsBoss: Boolean,
        duelIsPvp: Boolean,
        zone: SpiralZone,
        equippedCastleId: String
    ) {
        val next = ArcaneMusicThemes.resolveSceneScore(
            inAuthOrMenu = inAuthOrMenu,
            inDuel = inDuel,
            duelIsBoss = duelIsBoss,
            duelIsPvp = duelIsPvp,
            zone = zone,
            equippedCastleId = equippedCastleId
        )
        if (next.id != desiredScore.id) {
            desiredScore = next
        }
    }

    fun playDialogueSpeech(
        school: MagicSchool,
        text: String,
        isMentor: Boolean = false
    ) {
        if (_isMuted.value || !appInForeground || text.isBlank()) return
        val basePitch = if (isMentor) 0.94f else ArcaneMusicThemes.pitchBiasForSchool(school)
        val timbre = when {
            isMentor -> SynthTimbre.FLUTE
            school == MagicSchool.ICE -> SynthTimbre.BELL
            school == MagicSchool.DEATH -> SynthTimbre.ORGAN
            school == MagicSchool.FIRE -> SynthTimbre.BRASS
            school == MagicSchool.STORM -> SynthTimbre.SYNTH_ELECTRIC
            school == MagicSchool.LIFE -> SynthTimbre.FLUTE
            school == MagicSchool.MYTH -> SynthTimbre.LUTE
            else -> SynthTimbre.HARP
        }

        val scale = intArrayOf(0, 2, 4, 7, 9, 12, 7, 4)
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        val syllableCount = words.size.coerceIn(5, 8)
        val hashSeed = abs(text.hashCode())
        var cursorSamples = 0

        for (i in 0 until syllableCount) {
            val word = words[i % words.size]
            val idx = abs(word.hashCode() + hashSeed + i * 7) % scale.size
            val midi = 64 + scale[idx]
            val startFreq = midiToFreq(midi) * basePitch
            val bend = if (i == syllableCount - 1 && text.trim().endsWith("?")) 1.12f
            else if (i % 2 == 0) 1.04f else 0.96f
            val durMs = (54 + (word.length.coerceAtMost(7) * 6))
            val durSamples = (SAMPLE_RATE * durMs) / 1000
            val gapSamples = (SAMPLE_RATE * (durMs + 28)) / 1000

            pendingGrains.add(
                DialogueGrain(
                    freqHz = startFreq,
                    endFreqHz = startFreq * bend,
                    delaySamples = cursorSamples,
                    durationSamples = durSamples,
                    amplitude = 0.24f,
                    timbre = timbre,
                    channel = AudioChannel.DIALOGUE
                )
            )
            cursorSamples += gapSamples
        }
    }

    fun playDialogueAdvance(school: MagicSchool) {
        if (_isMuted.value || !appInForeground) return
        val bias = ArcaneMusicThemes.pitchBiasForSchool(school)
        val rootFreq = midiToFreq(69) * bias
        pendingGrains.add(
            DialogueGrain(
                freqHz = rootFreq,
                endFreqHz = rootFreq * 1.02f,
                delaySamples = 0,
                durationSamples = (SAMPLE_RATE * 65) / 1000,
                amplitude = 0.20f,
                timbre = SynthTimbre.BELL,
                channel = AudioChannel.DIALOGUE
            )
        )
        pendingGrains.add(
            DialogueGrain(
                freqHz = rootFreq * 1.25f,
                endFreqHz = rootFreq * 1.26f,
                delaySamples = (SAMPLE_RATE * 45) / 1000,
                durationSamples = (SAMPLE_RATE * 95) / 1000,
                amplitude = 0.22f,
                timbre = SynthTimbre.HARP,
                channel = AudioChannel.DIALOGUE
            )
        )
    }

    fun playSampleSfx(school: MagicSchool = MagicSchool.FIRE) {
        playSpellCastSound(
            spellId = "fire_cat",
            school = school,
            spellKind = SpellKind.DAMAGE,
            pipCost = 3,
            fizzled = false
        )
    }

    fun playSampleDialogue(school: MagicSchool = MagicSchool.BALANCE) {
        playDialogueSpeech(school = school, text = "Greetings young wizard!", isMentor = false)
    }

    private fun queueGrain(
        freqHz: Float,
        endFreqHz: Float,
        delayMs: Int,
        durationMs: Int,
        amplitude: Float,
        timbre: SynthTimbre,
        noiseMix: Float = 0f,
        attack: Float = 0.06f,
        release: Float = 0.35f,
        channel: AudioChannel = AudioChannel.SPELL_SFX
    ) {
        pendingGrains.add(
            DialogueGrain(
                freqHz = freqHz.coerceAtLeast(35f),
                endFreqHz = endFreqHz.coerceAtLeast(35f),
                delaySamples = ((SAMPLE_RATE * delayMs) / 1000).coerceAtLeast(0),
                durationSamples = ((SAMPLE_RATE * durationMs) / 1000).coerceAtLeast(180),
                amplitude = amplitude.coerceIn(0.02f, 0.45f),
                timbre = timbre,
                channel = channel,
                noiseMix = noiseMix.coerceIn(0f, 0.95f),
                attack = attack.coerceIn(0.01f, 0.45f),
                release = release.coerceIn(0.05f, 0.85f)
            )
        )
    }

    fun playSpellCastSound(
        spellId: String,
        school: MagicSchool,
        spellKind: SpellKind,
        pipCost: Int,
        fizzled: Boolean
    ) {
        if (_isMuted.value || !appInForeground || spellId == "pass" || spellId.isBlank()) return
        val bias = ArcaneMusicThemes.pitchBiasForSchool(school)
        val castTimbre = when (school) {
            MagicSchool.FIRE -> SynthTimbre.BRASS
            MagicSchool.ICE -> SynthTimbre.BELL
            MagicSchool.STORM -> SynthTimbre.SYNTH_ELECTRIC
            MagicSchool.MYTH -> SynthTimbre.LUTE
            MagicSchool.LIFE -> SynthTimbre.FLUTE
            MagicSchool.DEATH -> SynthTimbre.DARK_CHOIR
            MagicSchool.BALANCE -> SynthTimbre.OUD
        }

        if (fizzled) {
            queueGrain(310f * bias, 420f * bias, delayMs = 0, durationMs = 150, amplitude = 0.20f, timbre = castTimbre, noiseMix = 0.28f, attack = 0.08f, release = 0.40f)
            queueGrain(360f * bias, 150f * bias, delayMs = 135, durationMs = 190, amplitude = 0.22f, timbre = SynthTimbre.OUD, noiseMix = 0.42f, attack = 0.04f, release = 0.60f)
            return
        }

        val baseMidi = when (school) {
            MagicSchool.FIRE -> 62
            MagicSchool.ICE -> 72
            MagicSchool.STORM -> 67
            MagicSchool.MYTH -> 64
            MagicSchool.LIFE -> 69
            MagicSchool.DEATH -> 57
            MagicSchool.BALANCE -> 65
        }
        val intervals = when {
            spellKind == SpellKind.HEAL || spellKind == SpellKind.HOT -> intArrayOf(0, 4, 7, 11)
            spellKind == SpellKind.BLADE || spellKind == SpellKind.SHIELD -> intArrayOf(0, 7, 12)
            school == MagicSchool.DEATH -> intArrayOf(0, 3, 6, 11)
            school == MagicSchool.BALANCE -> intArrayOf(0, 1, 5, 7)
            else -> intArrayOf(0, 4, 7, 12)
        }
        intervals.forEachIndexed { idx, semi ->
            val f = midiToFreq(baseMidi + semi) * bias
            queueGrain(
                freqHz = f,
                endFreqHz = f * if (school == MagicSchool.DEATH) 0.96f else 1.05f,
                delayMs = idx * 55,
                durationMs = 160 + idx * 15,
                amplitude = 0.17f,
                timbre = castTimbre,
                noiseMix = if (idx == 0) 0.22f else 0.08f,
                attack = 0.05f,
                release = 0.42f
            )
        }

        val noiseColor = when (school) {
            MagicSchool.FIRE -> 0.46f
            MagicSchool.STORM -> 0.54f
            MagicSchool.ICE -> 0.30f
            MagicSchool.DEATH -> 0.36f
            else -> 0.22f
        }
        val sweepStart = when (school) {
            MagicSchool.STORM -> 420f
            MagicSchool.ICE -> 880f
            MagicSchool.DEATH -> 185f
            else -> 260f
        } * bias
        val sweepEnd = if (spellKind.isFriendlySupport) sweepStart * 1.45f else sweepStart * 1.85f
        queueGrain(
            freqHz = sweepStart,
            endFreqHz = sweepEnd,
            delayMs = 160,
            durationMs = if (pipCost >= 5) 460 else 340,
            amplitude = 0.18f,
            timbre = if (school == MagicSchool.LIFE) SynthTimbre.HARP else castTimbre,
            noiseMix = noiseColor,
            attack = 0.18f,
            release = 0.48f
        )

        if (pipCost >= 6) {
            queueGrain(
                freqHz = 98f * bias,
                endFreqHz = 130f * bias,
                delayMs = 110,
                durationMs = 420,
                amplitude = 0.22f,
                timbre = SynthTimbre.ORGAN,
                noiseMix = 0.12f,
                attack = 0.15f,
                release = 0.55f
            )
        }
    }

    fun playSpellImpactSound(
        spellId: String,
        school: MagicSchool,
        spellKind: SpellKind,
        isHeal: Boolean,
        fizzled: Boolean
    ) {
        if (_isMuted.value || !appInForeground || spellId == "pass" || spellId.isBlank()) return
        val bias = ArcaneMusicThemes.pitchBiasForSchool(school)

        if (fizzled) {
            queueGrain(230f, 75f, delayMs = 0, durationMs = 240, amplitude = 0.24f, timbre = SynthTimbre.OUD, noiseMix = 0.55f, attack = 0.02f, release = 0.65f)
            return
        }

        if (isHeal || spellKind == SpellKind.HEAL || spellKind == SpellKind.HOT) {
            val chord = intArrayOf(0, 4, 7, 11, 14)
            chord.forEachIndexed { i, s ->
                val f = midiToFreq(69 + s)
                queueGrain(f, f * 1.015f, delayMs = i * 48, durationMs = 280, amplitude = 0.19f, timbre = if (i % 2 == 0) SynthTimbre.HARP else SynthTimbre.BELL, attack = 0.03f, release = 0.62f)
            }
            return
        }

        when (spellKind) {
            SpellKind.BLADE -> {
                val f = midiToFreq(72) * bias
                queueGrain(f * 0.8f, f * 1.5f, delayMs = 0, durationMs = 190, amplitude = 0.22f, timbre = SynthTimbre.BELL, noiseMix = 0.16f, attack = 0.02f, release = 0.55f)
                queueGrain(f * 1.5f, f * 1.52f, delayMs = 60, durationMs = 260, amplitude = 0.18f, timbre = SynthTimbre.HARP, attack = 0.03f, release = 0.65f)
                return
            }
            SpellKind.SHIELD -> {
                val f = midiToFreq(60) * bias
                queueGrain(f * 1.2f, f, delayMs = 0, durationMs = 220, amplitude = 0.25f, timbre = SynthTimbre.ORGAN, noiseMix = 0.12f, attack = 0.02f, release = 0.60f)
                queueGrain(f * 2.0f, f * 1.98f, delayMs = 30, durationMs = 300, amplitude = 0.20f, timbre = SynthTimbre.BELL, attack = 0.02f, release = 0.68f)
                return
            }
            SpellKind.TRAP, SpellKind.WEAKNESS -> {
                val f = midiToFreq(58) * bias
                queueGrain(f * 1.35f, f * 0.72f, delayMs = 0, durationMs = 160, amplitude = 0.24f, timbre = SynthTimbre.MARIMBA, noiseMix = 0.20f, attack = 0.01f, release = 0.50f)
                queueGrain(f, f * 0.94f, delayMs = 55, durationMs = 250, amplitude = 0.20f, timbre = SynthTimbre.DARK_CHOIR, attack = 0.04f, release = 0.62f)
                return
            }
            else -> Unit
        }

        queueGrain(138f, 44f, delayMs = 0, durationMs = 250, amplitude = 0.34f, timbre = SynthTimbre.MARIMBA, noiseMix = 0.25f, attack = 0.01f, release = 0.72f)
        when (school) {
            MagicSchool.FIRE -> {
                queueGrain(280f, 110f, delayMs = 10, durationMs = 310, amplitude = 0.28f, timbre = SynthTimbre.BRASS, noiseMix = 0.62f, attack = 0.02f, release = 0.68f)
            }
            MagicSchool.ICE -> {
                queueGrain(1320f, 920f, delayMs = 0, durationMs = 210, amplitude = 0.22f, timbre = SynthTimbre.BELL, noiseMix = 0.34f, attack = 0.01f, release = 0.58f)
                queueGrain(1760f, 1480f, delayMs = 45, durationMs = 220, amplitude = 0.18f, timbre = SynthTimbre.MUSIC_BOX, attack = 0.01f, release = 0.62f)
            }
            MagicSchool.STORM -> {
                queueGrain(740f, 120f, delayMs = 0, durationMs = 290, amplitude = 0.30f, timbre = SynthTimbre.SYNTH_ELECTRIC, noiseMix = 0.72f, attack = 0.01f, release = 0.68f)
            }
            MagicSchool.MYTH -> {
                queueGrain(196f, 92f, delayMs = 15, durationMs = 280, amplitude = 0.26f, timbre = SynthTimbre.BRASS, noiseMix = 0.35f, attack = 0.02f, release = 0.65f)
            }
            MagicSchool.LIFE -> {
                queueGrain(520f, 780f, delayMs = 15, durationMs = 240, amplitude = 0.22f, timbre = SynthTimbre.HARP, noiseMix = 0.20f, attack = 0.02f, release = 0.62f)
            }
            MagicSchool.DEATH -> {
                queueGrain(185f, 98f, delayMs = 10, durationMs = 320, amplitude = 0.26f, timbre = SynthTimbre.DARK_CHOIR, noiseMix = 0.45f, attack = 0.03f, release = 0.70f)
            }
            MagicSchool.BALANCE -> {
                queueGrain(660f, 440f, delayMs = 0, durationMs = 250, amplitude = 0.24f, timbre = SynthTimbre.BELL, noiseMix = 0.32f, attack = 0.02f, release = 0.64f)
            }
        }

        if (spellKind == SpellKind.AOE_DAMAGE) {
            queueGrain(120f, 42f, delayMs = 140, durationMs = 280, amplitude = 0.26f, timbre = SynthTimbre.ORGAN, noiseMix = 0.48f, attack = 0.02f, release = 0.70f)
        }
        if (spellKind == SpellKind.DRAIN) {
            queueGrain(440f, 880f, delayMs = 165, durationMs = 260, amplitude = 0.21f, timbre = SynthTimbre.FLUTE, attack = 0.04f, release = 0.60f)
            queueGrain(660f, 990f, delayMs = 225, durationMs = 240, amplitude = 0.18f, timbre = SynthTimbre.BELL, attack = 0.04f, release = 0.60f)
        }

        // Signature acoustic flourishes for iconic named spells
        when (spellId.lowercase().removePrefix("tc_")) {
            "hephaestus" -> {
                queueGrain(1040f, 1020f, delayMs = 20, durationMs = 150, amplitude = 0.22f, timbre = SynthTimbre.BELL, attack = 0.01f, release = 0.70f)
                queueGrain(1280f, 1260f, delayMs = 140, durationMs = 180, amplitude = 0.20f, timbre = SynthTimbre.BELL, attack = 0.01f, release = 0.70f)
            }
            "item_chronos_strike" -> {
                for (tick in 0..3) {
                    queueGrain(if (tick % 2 == 0) 1420f else 1080f, 1080f, delayMs = tick * 55, durationMs = 70, amplitude = 0.18f, timbre = SynthTimbre.MUSIC_BOX, attack = 0.01f, release = 0.45f)
                }
            }
            "snow_angel", "seraph" -> {
                queueGrain(988f, 1318f, delayMs = 40, durationMs = 240, amplitude = 0.19f, timbre = SynthTimbre.HARP, attack = 0.02f, release = 0.65f)
            }
            "orthrus", "sabertooth", "fire_cat" -> {
                queueGrain(390f, 240f, delayMs = 25, durationMs = 220, amplitude = 0.22f, timbre = SynthTimbre.BRASS, noiseMix = 0.30f, attack = 0.03f, release = 0.60f)
            }
            "ra", "item_helios_nova", "item_astral_cataclysm" -> {
                queueGrain(523f, 784f, delayMs = 30, durationMs = 320, amplitude = 0.22f, timbre = SynthTimbre.BRASS, attack = 0.04f, release = 0.68f)
            }
        }
    }

    private fun startAudioLoop() {
        workerThread = Thread({
            var track: AudioTrack? = null
            var activeScore = desiredScore
            var crossfadeGain = 0f
            var fadingOut = false

            var stepIndex = 0
            var sampleInStep = 0
            var notePhase = 0f
            var arpPhase = 0f
            var bassPhase = 0f
            val padPhases = FloatArray(4)
            var percPhase = 0f
            var noiseState = 0x13579BDF

            val delayedGrains = mutableListOf<DialogueGrain>()
            val activeVoices = mutableListOf<ActiveVoice>()
            val pcmBuffer = ShortArray(BUFFER_SAMPLES)

            try {
                while (!Thread.currentThread().isInterrupted) {
                    val shouldPlay = !_isMuted.value && appInForeground
                    if (!shouldPlay) {
                        track?.let { t ->
                            try {
                                if (t.playState == AudioTrack.PLAYSTATE_PLAYING) {
                                    t.pause()
                                    t.flush()
                                }
                            } catch (_: Exception) {
                            }
                        }
                        activeVoices.clear()
                        delayedGrains.clear()
                        crossfadeGain = 0f
                        lock.withLock {
                            while (_isMuted.value || !appInForeground) {
                                wakeCondition.await(400L, TimeUnit.MILLISECONDS)
                            }
                        }
                        continue
                    }

                    if (track == null) {
                        val minBufBytes = AudioTrack.getMinBufferSize(
                            SAMPLE_RATE,
                            AudioFormat.CHANNEL_OUT_MONO,
                            AudioFormat.ENCODING_PCM_16BIT
                        ).coerceAtLeast(BUFFER_SAMPLES * 4)
                        track = AudioTrack.Builder()
                            .setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_GAME)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                    .build()
                            )
                            .setAudioFormat(
                                AudioFormat.Builder()
                                    .setSampleRate(SAMPLE_RATE)
                                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                    .build()
                            )
                            .setBufferSizeInBytes(minBufBytes)
                            .setTransferMode(AudioTrack.MODE_STREAM)
                            .build()
                    }
                    if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
                        track.play()
                    }

                    // Drain newly queued dialogue syllables & spell SFX
                    while (true) {
                        val g = pendingGrains.poll() ?: break
                        if (delayedGrains.size < 64) {
                            delayedGrains.add(g)
                        }
                    }

                    val target = desiredScore
                    if (target.id != activeScore.id && !fadingOut) {
                        fadingOut = true
                    }

                    val stepSeconds = 60f / (activeScore.bpm * 2f) // 8th-note steps
                    val samplesPerStep = (SAMPLE_RATE * stepSeconds).toInt().coerceAtLeast(1800)

                    for (i in 0 until BUFFER_SAMPLES) {
                        // Crossfade gain ramp
                        if (fadingOut) {
                            crossfadeGain -= 1f / (SAMPLE_RATE * 0.28f)
                            if (crossfadeGain <= 0f) {
                                crossfadeGain = 0f
                                fadingOut = false
                                activeScore = desiredScore
                                stepIndex = 0
                                sampleInStep = 0
                            }
                        } else if (crossfadeGain < 1f) {
                            crossfadeGain = min(1f, crossfadeGain + 1f / (SAMPLE_RATE * 0.42f))
                        }

                        if (sampleInStep >= samplesPerStep) {
                            sampleInStep = 0
                            stepIndex = (stepIndex + 1) % activeScore.melodyOffsets.size
                        }

                        val stepPos = sampleInStep.toFloat() / samplesPerStep.toFloat()
                        val chordIdx = (stepIndex / 8) % activeScore.chordProgression.size
                        val chord = activeScore.chordProgression[chordIdx]

                        // 1. Melody Voice
                        val melOffset = activeScore.melodyOffsets[stepIndex]
                        var melSample = 0f
                        if (melOffset > -900) {
                            val freq = midiToFreq(activeScore.rootMidi + melOffset)
                            notePhase = advancePhase(notePhase, freq)
                            val env = adsrEnvelope(stepPos, attack = 0.06f, release = 0.30f)
                            melSample = sampleTimbre(activeScore.melodyTimbre, notePhase) * env * 0.34f
                        }

                        // 2. Arpeggio Voice
                        val arpToneOffset = chord[activeScore.arpPattern[stepIndex % activeScore.arpPattern.size] % chord.size]
                        val arpFreq = midiToFreq(activeScore.rootMidi + arpToneOffset)
                        arpPhase = advancePhase(arpPhase, arpFreq)
                        val arpEnv = exp(-stepPos * 4.5f)
                        val arpSample = sampleTimbre(SynthTimbre.HARP, arpPhase) * arpEnv * 0.16f

                        // 3. Soft Chord Pad Voice
                        val padEnv = 0.85f + 0.15f * sin(2.0 * PI * (stepIndex + stepPos) / 8.0).toFloat()
                        var padSum = 0f
                        val padVoices = chord.size.coerceAtMost(4)
                        for (c in 0 until padVoices) {
                            val pFreq = midiToFreq(activeScore.rootMidi - 12 + chord[c])
                            padPhases[c] = advancePhase(padPhases[c], pFreq)
                            padSum += sampleTimbre(activeScore.padTimbre, padPhases[c])
                        }
                        val padSample = (padSum / padVoices) * padEnv * 0.19f

                        // 4. Bass Voice
                        val bassStep = (stepIndex / 4) % activeScore.bassOffsets.size
                        val bassOffset = activeScore.bassOffsets[bassStep]
                        var bassSample = 0f
                        if (bassOffset > -900) {
                            val bFreq = midiToFreq(activeScore.rootMidi + bassOffset)
                            bassPhase = advancePhase(bassPhase, bFreq)
                            val bassPhasePos = ((stepIndex % 4) + stepPos) / 4f
                            val bEnv = adsrEnvelope(bassPhasePos, attack = 0.03f, release = 0.35f)
                            bassSample = (fastSin(bassPhase) * 0.8f + fastSin(bassPhase * 2f) * 0.2f) * bEnv * 0.24f
                        }

                        // 5. Noise generator (shared for percussion & spell SFX) + Light Percussion Pulse
                        noiseState = noiseState * 1664525 + 1013904223
                        val white = ((noiseState ushr 16) and 0xFFFF) / 32768f - 1f
                        var percSample = 0f
                        if (activeScore.percussionFlavor > 0) {
                            when (activeScore.percussionFlavor) {
                                1 -> { // March drum / soft hi-hat on 8ths
                                    if (stepIndex % 4 == 0) {
                                        val kickFreq = 95f - stepPos * 55f
                                        percPhase = advancePhase(percPhase, kickFreq)
                                        percSample = fastSin(percPhase) * exp(-stepPos * 9f) * 0.22f
                                    } else if (stepIndex % 2 == 1) {
                                        percSample = white * exp(-stepPos * 16f) * 0.06f
                                    }
                                }
                                2 -> { // Forge anvil chime on beats 2 & 6
                                    if (stepIndex % 4 == 2) {
                                        percPhase = advancePhase(percPhase, 420f)
                                        percSample = (fastSin(percPhase) + fastSin(percPhase * 2.71f) * 0.5f) *
                                            exp(-stepPos * 8f) * 0.10f
                                    }
                                }
                                3 -> { // Clockwork / astral tick
                                    percPhase = advancePhase(percPhase, if (stepIndex % 2 == 0) 1320f else 980f)
                                    percSample = fastSin(percPhase) * exp(-stepPos * 20f) * 0.07f
                                }
                            }
                        }

                        val cfg = GameSettingsManager.current
                        val masterVol = if (cfg.masterMuted) 0f else cfg.masterVolume
                        val bgmMix = (melSample + arpSample + padSample + bassSample + percSample) *
                            crossfadeGain * 0.32f * masterVol * cfg.musicVolume

                        // 6. Dialogue Speech / Chime Mixer
                        if (delayedGrains.isNotEmpty()) {
                            val iter = delayedGrains.listIterator()
                            while (iter.hasNext()) {
                                val g = iter.next()
                                if (g.delaySamples <= 0) {
                                    activeVoices.add(
                                        ActiveVoice(
                                            freqHz = g.freqHz,
                                            endFreqHz = g.endFreqHz,
                                            durationSamples = g.durationSamples,
                                            amplitude = g.amplitude,
                                            timbre = g.timbre,
                                            channel = g.channel,
                                            noiseMix = g.noiseMix,
                                            attack = g.attack,
                                            release = g.release
                                        )
                                    )
                                    iter.remove()
                                } else {
                                    iter.set(g.copy(delaySamples = g.delaySamples - 1))
                                }
                            }
                        }

                        var sfxMix = 0f
                        if (activeVoices.isNotEmpty()) {
                            val vIter = activeVoices.iterator()
                            while (vIter.hasNext()) {
                                val v = vIter.next()
                                val progress = v.ageSamples.toFloat() / v.durationSamples.coerceAtLeast(1)
                                if (progress >= 1f) {
                                    vIter.remove()
                                    continue
                                }
                                val curFreq = v.freqHz + (v.endFreqHz - v.freqHz) * progress
                                v.phase = advancePhase(v.phase, curFreq)
                                val env = adsrEnvelope(progress, attack = v.attack, release = v.release)
                                val tone = sampleTimbre(v.timbre, v.phase)
                                val sample = if (v.noiseMix > 0f) {
                                    tone * (1f - v.noiseMix) + white * v.noiseMix
                                } else tone
                                val channelVol = if (v.channel == AudioChannel.SPELL_SFX) {
                                    cfg.spellSfxVolume
                                } else {
                                    cfg.dialogueVolume
                                }
                                sfxMix += sample * env * v.amplitude * masterVol * channelVol
                                v.ageSamples++
                            }
                        }

                        val mixed = tanh((bgmMix + sfxMix).toDouble()).toFloat()
                        pcmBuffer[i] = (mixed.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
                        sampleInStep++
                    }

                    track.write(pcmBuffer, 0, BUFFER_SAMPLES)
                }
            } catch (e: InterruptedException) {
                // Clean exit
            } catch (e: Exception) {
                Log.w("ArcaneAudio", "Audio engine stopped: ${e.message}")
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }, "ArcaneAudioThread").apply {
            isDaemon = true
            priority = Thread.NORM_PRIORITY
            start()
        }
    }

    private fun advancePhase(phase: Float, freqHz: Float): Float {
        var next = phase + freqHz / SAMPLE_RATE
        if (next >= 1f) next -= next.toInt()
        return next
    }

    private fun fastSin(normPhase: Float): Float {
        val wrapped = normPhase - normPhase.toInt()
        val p = if (wrapped < 0f) wrapped + 1f else wrapped
        val idx = (p * TABLE_SIZE).toInt() and (TABLE_SIZE - 1)
        return sinTable[idx]
    }

    private fun sampleTimbre(timbre: SynthTimbre, p: Float): Float = when (timbre) {
        SynthTimbre.HARP -> fastSin(p) * 0.72f + fastSin(p * 2f) * 0.22f + fastSin(p * 3f) * 0.06f
        SynthTimbre.FLUTE -> fastSin(p) * 0.88f + fastSin(p * 2f) * 0.12f
        SynthTimbre.BELL -> fastSin(p) * 0.65f + fastSin(p * 2f) * 0.20f + fastSin(p * 3f) * 0.15f
        SynthTimbre.STRINGS -> fastSin(p) * 0.56f + fastSin(p * 2f) * 0.28f + fastSin(p * 3f) * 0.16f
        SynthTimbre.BRASS -> fastSin(p) * 0.50f + fastSin(p * 2f) * 0.30f + fastSin(p * 3f) * 0.14f + fastSin(p * 4f) * 0.06f
        SynthTimbre.LUTE -> fastSin(p) * 0.60f + fastSin(p * 2f) * 0.28f + fastSin(p * 4f) * 0.12f
        SynthTimbre.ORGAN -> fastSin(p) * 0.45f + fastSin(p * 2f) * 0.35f + fastSin(p * 4f) * 0.20f
        SynthTimbre.SYNTH_ELECTRIC -> fastSin(p) * 0.52f + fastSin(p * 2f) * 0.26f + fastSin(p * 3f) * 0.22f
        SynthTimbre.DARK_CHOIR -> fastSin(p) * 0.62f + fastSin(p * 2f) * 0.28f + fastSin(p * 5f) * 0.10f
        SynthTimbre.MUSIC_BOX -> fastSin(p) * 0.74f + fastSin(p * 3f) * 0.26f
        SynthTimbre.OUD -> fastSin(p) * 0.54f + fastSin(p * 2f) * 0.32f + fastSin(p * 5f) * 0.14f
        SynthTimbre.MARIMBA -> fastSin(p) * 0.80f + fastSin(p * 4f) * 0.20f
    }

    private fun adsrEnvelope(progress: Float, attack: Float, release: Float): Float = when {
        progress < attack -> (progress / attack).coerceIn(0f, 1f)
        progress > 1f - release -> ((1f - progress) / release).coerceIn(0f, 1f)
        else -> 1f
    }

    private fun midiToFreq(midi: Int): Float = (440.0 * 2.0.pow((midi - 69) / 12.0)).toFloat()
}

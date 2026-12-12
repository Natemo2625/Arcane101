package com.example.settings

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class GraphicsPreset(
    val label: String,
    val description: String,
    val shaderQuality: Int,
    val shadowsEnabled: Boolean,
    val horizonDetail: Int,
    val targetFps: Int
) {
    LOW(
        label = "Low",
        description = "Fast shaders, no ground shadows, minimal horizon, 30 FPS",
        shaderQuality = 0,
        shadowsEnabled = false,
        horizonDetail = 0,
        targetFps = 30
    ),
    MEDIUM(
        label = "Medium",
        description = "Balanced materials & ground shadows, standard scenery, 45 FPS",
        shaderQuality = 1,
        shadowsEnabled = true,
        horizonDetail = 1,
        targetFps = 45
    ),
    HIGH(
        label = "High",
        description = "Full PBR + clouds & shadows, standard horizon, 60 FPS",
        shaderQuality = 2,
        shadowsEnabled = true,
        horizonDetail = 1,
        targetFps = 60
    ),
    ULTRA(
        label = "Ultra",
        description = "Full PBR + drifting clouds, full islands & shadows, 60 FPS",
        shaderQuality = 2,
        shadowsEnabled = true,
        horizonDetail = 2,
        targetFps = 60
    )
}

enum class TouchControlsMode(val label: String) {
    AUTO("Auto (Hide when Keyboard or Controller active)"),
    ALWAYS("Always Show On-Screen Joysticks"),
    HIDE("Hide On-Screen Joysticks");

    companion object {
        fun fromName(raw: String?): TouchControlsMode =
            entries.firstOrNull { it.name == raw } ?: AUTO
    }
}

data class GameSettings(
    val masterMuted: Boolean = false,
    val masterVolume: Float = 0.85f,
    val musicVolume: Float = 0.75f,
    val spellSfxVolume: Float = 0.90f,
    val dialogueVolume: Float = 0.85f,
    val shaderQuality: Int = 2,
    val shadowsEnabled: Boolean = true,
    val horizonDetail: Int = 2,
    val targetFps: Int = 60,
    val cameraSensitivity: Float = 1.0f,
    val invertCameraY: Boolean = false,
    val touchControlsMode: TouchControlsMode = TouchControlsMode.AUTO
) {
    val activePreset: GraphicsPreset?
        get() = GraphicsPreset.entries.firstOrNull {
            it.shaderQuality == shaderQuality &&
                it.shadowsEnabled == shadowsEnabled &&
                it.horizonDetail == horizonDetail &&
                it.targetFps == targetFps
        }
}

object GameSettingsManager {
    private const val PREF_NAME = "arcane_game_settings"
    private const val LEGACY_AUDIO_PREF = "arcane_audio_prefs"
    private const val LEGACY_KEY_MUTED = "audio_muted"

    private const val KEY_MASTER_MUTED = "master_muted"
    private const val KEY_MASTER_VOL = "master_vol"
    private const val KEY_MUSIC_VOL = "music_vol"
    private const val KEY_SFX_VOL = "sfx_vol"
    private const val KEY_DIALOGUE_VOL = "dialogue_vol"
    private const val KEY_SHADER_QUALITY = "shader_quality"
    private const val KEY_SHADOWS = "shadows_enabled"
    private const val KEY_HORIZON_DETAIL = "horizon_detail"
    private const val KEY_TARGET_FPS = "target_fps"
    private const val KEY_CAM_SENS = "cam_sensitivity"
    private const val KEY_INVERT_Y = "invert_cam_y"
    private const val KEY_TOUCH_MODE = "touch_controls_mode"

    private var initialized = false
    private var prefs: SharedPreferences? = null
    private var onMuteChangedListener: ((Boolean) -> Unit)? = null

    private val _settings = MutableStateFlow(GameSettings())
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    @Volatile
    var current: GameSettings = GameSettings()
        private set

    fun init(context: Context) {
        synchronized(this) {
            if (initialized) return
            initialized = true
            val appCtx = context.applicationContext
            val sp = appCtx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            prefs = sp

            val legacyAudio = appCtx.getSharedPreferences(LEGACY_AUDIO_PREF, Context.MODE_PRIVATE)
            val muted = if (sp.contains(KEY_MASTER_MUTED)) {
                sp.getBoolean(KEY_MASTER_MUTED, false)
            } else {
                legacyAudio.getBoolean(LEGACY_KEY_MUTED, false)
            }

            val loaded = GameSettings(
                masterMuted = muted,
                masterVolume = clampVolume(sp.getFloat(KEY_MASTER_VOL, 0.85f)),
                musicVolume = clampVolume(sp.getFloat(KEY_MUSIC_VOL, 0.75f)),
                spellSfxVolume = clampVolume(sp.getFloat(KEY_SFX_VOL, 0.90f)),
                dialogueVolume = clampVolume(sp.getFloat(KEY_DIALOGUE_VOL, 0.85f)),
                shaderQuality = clampShaderQuality(sp.getInt(KEY_SHADER_QUALITY, 2)),
                shadowsEnabled = sp.getBoolean(KEY_SHADOWS, true),
                horizonDetail = clampHorizonDetail(sp.getInt(KEY_HORIZON_DETAIL, 2)),
                targetFps = normalizeTargetFps(sp.getInt(KEY_TARGET_FPS, 60)),
                cameraSensitivity = clampSensitivity(sp.getFloat(KEY_CAM_SENS, 1.0f)),
                invertCameraY = sp.getBoolean(KEY_INVERT_Y, false),
                touchControlsMode = TouchControlsMode.fromName(sp.getString(KEY_TOUCH_MODE, null))
            )
            current = loaded
            _settings.value = loaded
        }
    }

    fun registerAudioMuteCallback(listener: (Boolean) -> Unit) {
        onMuteChangedListener = listener
        listener(current.masterMuted)
    }

    fun setMasterMuted(muted: Boolean) {
        updateAndPersist { it.copy(masterMuted = muted) }
        onMuteChangedListener?.invoke(muted)
    }

    fun toggleMasterMuted() {
        setMasterMuted(!current.masterMuted)
    }

    fun setMasterVolume(volume: Float) {
        updateAndPersist { it.copy(masterVolume = clampVolume(volume)) }
    }

    fun setMusicVolume(volume: Float) {
        updateAndPersist { it.copy(musicVolume = clampVolume(volume)) }
    }

    fun setSpellSfxVolume(volume: Float) {
        updateAndPersist { it.copy(spellSfxVolume = clampVolume(volume)) }
    }

    fun setDialogueVolume(volume: Float) {
        updateAndPersist { it.copy(dialogueVolume = clampVolume(volume)) }
    }

    fun applyGraphicsPreset(preset: GraphicsPreset) {
        updateAndPersist {
            it.copy(
                shaderQuality = preset.shaderQuality,
                shadowsEnabled = preset.shadowsEnabled,
                horizonDetail = preset.horizonDetail,
                targetFps = preset.targetFps
            )
        }
    }

    fun setShaderQuality(quality: Int) {
        updateAndPersist { it.copy(shaderQuality = clampShaderQuality(quality)) }
    }

    fun setShadowsEnabled(enabled: Boolean) {
        updateAndPersist { it.copy(shadowsEnabled = enabled) }
    }

    fun setHorizonDetail(detail: Int) {
        updateAndPersist { it.copy(horizonDetail = clampHorizonDetail(detail)) }
    }

    fun setTargetFps(fps: Int) {
        updateAndPersist { it.copy(targetFps = normalizeTargetFps(fps)) }
    }

    fun setCameraSensitivity(sensitivity: Float) {
        updateAndPersist { it.copy(cameraSensitivity = clampSensitivity(sensitivity)) }
    }

    fun setInvertCameraY(invert: Boolean) {
        updateAndPersist { it.copy(invertCameraY = invert) }
    }

    fun setTouchControlsMode(mode: TouchControlsMode) {
        updateAndPersist { it.copy(touchControlsMode = mode) }
    }

    fun resetDefaults() {
        val defaults = GameSettings()
        current = defaults
        _settings.value = defaults
        persist(defaults)
        onMuteChangedListener?.invoke(defaults.masterMuted)
    }

    fun clampVolume(v: Float): Float = v.coerceIn(0f, 1f)

    fun clampShaderQuality(q: Int): Int = q.coerceIn(0, 2)

    fun clampHorizonDetail(d: Int): Int = d.coerceIn(0, 2)

    fun normalizeTargetFps(fps: Int): Int = when {
        fps <= 35 -> 30
        fps <= 52 -> 45
        else -> 60
    }

    fun clampSensitivity(s: Float): Float = s.coerceIn(0.4f, 2.0f)

    private inline fun updateAndPersist(transform: (GameSettings) -> GameSettings) {
        val next = transform(current)
        current = next
        _settings.update { next }
        persist(next)
    }

    private fun persist(s: GameSettings) {
        prefs?.edit()?.apply {
            putBoolean(KEY_MASTER_MUTED, s.masterMuted)
            putFloat(KEY_MASTER_VOL, s.masterVolume)
            putFloat(KEY_MUSIC_VOL, s.musicVolume)
            putFloat(KEY_SFX_VOL, s.spellSfxVolume)
            putFloat(KEY_DIALOGUE_VOL, s.dialogueVolume)
            putInt(KEY_SHADER_QUALITY, s.shaderQuality)
            putBoolean(KEY_SHADOWS, s.shadowsEnabled)
            putInt(KEY_HORIZON_DETAIL, s.horizonDetail)
            putInt(KEY_TARGET_FPS, s.targetFps)
            putFloat(KEY_CAM_SENS, s.cameraSensitivity)
            putBoolean(KEY_INVERT_Y, s.invertCameraY)
            putString(KEY_TOUCH_MODE, s.touchControlsMode.name)
            apply()
        }
    }
}

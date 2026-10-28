package com.forma.app.core.audio

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

enum class SoundscapeType(val displayName: String, val description: String) {
    NONE("Silence", "Silent mindful awareness"),
    SINGING_BOWL("Tibetan Bowl", "Resonant singing bowl harmony"),
    RAIN_BROWN_NOISE("Soft Rain", "Warm window rain and soft ambient texture"),
    BINAURAL_ALPHA("Alpha Waves", "10 Hz binaural flow state"),
    BAMBOO_WATER("Gentle Stream", "Water flowing peacefully over stones")
}

@Singleton
class ZenSoundscapeEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val acousticEngine: AcousticSoundscapeEngine
) {
    constructor(context: Context) : this(context, AcousticSoundscapeEngine(context))
    @Volatile
    var activeSoundscape: SoundscapeType = SoundscapeType.NONE
        private set

    fun setVolume(volume: Float) {
        acousticEngine.setVolume(volume)
    }

    fun startSoundscape(type: SoundscapeType) {
        if (type == activeSoundscape && acousticEngine.isPlaying.value) return
        activeSoundscape = type

        val track = when (type) {
            SoundscapeType.NONE -> SoundscapeTrack.SILENT
            SoundscapeType.SINGING_BOWL -> SoundscapeTrack.SINGING_BOWL
            SoundscapeType.RAIN_BROWN_NOISE -> SoundscapeTrack.RAIN_WINDOW
            SoundscapeType.BINAURAL_ALPHA -> SoundscapeTrack.BINAURAL_ALPHA
            SoundscapeType.BAMBOO_WATER -> SoundscapeTrack.STREAM
        }
        acousticEngine.play(track)
    }

    fun stopSoundscape() {
        activeSoundscape = SoundscapeType.NONE
        acousticEngine.stop()
    }

    fun playSingingBowlChime(durationSeconds: Float = 3.5f) {
        ZenFeedbackManager.playTibetanBowl(context)
    }
}

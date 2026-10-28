package com.forma.app.core.audio

import javax.inject.Inject
import javax.inject.Singleton

enum class AmbientSound(val displayName: String, val icon: String, val description: String) {
    OFF("Silent Flow", "volume_off", "Peaceful stillness"),
    RAIN("Rain on Window", "grain", "Soft, close, warm window rainfall"),
    KYOTO_BELL("Tibetan Bowl", "notifications_active", "Resonant singing bowl harmony"),
    ZEN_DRONE("Quiet Room Tone", "spa", "Low, spacious, tranquil hum"),
    FOREST_STREAM("Forest Stream", "water", "Gentle bubbling mountain creek"),
    BROWN_NOISE("Fireplace Glow", "air", "Warm timber crackle & gentle embers"),
    WHITE_NOISE("Alpha Waves", "graphic_eq", "10 Hz binaural flow state")
}

@Singleton
class AmbientSoundManager @Inject constructor(
    private val acousticEngine: AcousticSoundscapeEngine
) {
    private var currentSound: AmbientSound = AmbientSound.OFF

    fun play(sound: AmbientSound) {
        if (sound == currentSound && acousticEngine.isPlaying.value) return
        currentSound = sound

        val track = when (sound) {
            AmbientSound.OFF -> SoundscapeTrack.SILENT
            AmbientSound.RAIN -> SoundscapeTrack.RAIN_WINDOW
            AmbientSound.KYOTO_BELL -> SoundscapeTrack.SINGING_BOWL
            AmbientSound.ZEN_DRONE -> SoundscapeTrack.DEEP_ROOM
            AmbientSound.FOREST_STREAM -> SoundscapeTrack.STREAM
            AmbientSound.BROWN_NOISE -> SoundscapeTrack.ZEN_CAMPFIRE
            AmbientSound.WHITE_NOISE -> SoundscapeTrack.BINAURAL_ALPHA
        }
        acousticEngine.play(track)
    }

    fun stop() {
        currentSound = AmbientSound.OFF
        acousticEngine.stop()
    }

    fun setVolume(volume: Float) {
        acousticEngine.setVolume(volume)
    }
}

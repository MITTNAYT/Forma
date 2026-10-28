package com.forma.app.core.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.Uri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Random
import javax.inject.Inject
import javax.inject.Singleton

enum class SoundscapeTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: String,
    val bedResourceName: String?,
    val defaultAccentName: String?,
    val isBinaural: Boolean = false,
    val binauralMode: BinauralMode? = null
) {
    SILENT("silent", "Silent Stillness", "Quiet mindful focus", "volume_off", null, null),
    RAIN_WINDOW("rain_window", "Rain on Window", "Soft, close, warm window rainfall", "grain", "bed_rain_window", "accent_thunder_far"),
    FOREST_DAWN("forest_dawn", "Forest at Dawn", "Distant birds & light wind in leaves", "spa", "bed_forest_dawn", "accent_chimes"),
    DEEP_ROOM("deep_room", "Quiet Room Tone", "Low, spacious, tranquil hum", "air", "bed_deep_room", null),
    STREAM("stream", "Gentle Stream", "Water flowing peacefully over stones", "water", "bed_stream", null),
    SINGING_BOWL("singing_bowl", "Tibetan Singing Bowl", "Resonant singing bowl strikes", "notifications_active", "bed_deep_room", "accent_bowl_strikes"),
    ZEN_CAMPFIRE("zen_campfire", "Fireplace Glow", "Warm embers & gentle hearth crackle", "local_fire_department", "bed_deep_room", "accent_fire"),
    BINAURAL_ALPHA("binaural_alpha", "Alpha Flow Waves", "10 Hz binaural flow state", "graphic_eq", "bed_deep_room", null, true, BinauralMode.ALPHA),
    BINAURAL_THETA("binaural_theta", "Theta Meditation", "6 Hz restorative inner peace", "spa", "bed_deep_room", null, true, BinauralMode.THETA)
}

@Singleton
class AcousticSoundscapeEngine @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val scope = CoroutineScope(Dispatchers.Main)

    private var bedPlayer: ExoPlayer? = null
    private var accentPlayer: ExoPlayer? = null
    private val binauralEngine = BinauralBeatsEngine()

    private val _currentTrack = MutableStateFlow(SoundscapeTrack.SILENT)
    val currentTrack: StateFlow<SoundscapeTrack> = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _volume = MutableStateFlow(0.75f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    private val _bedVolume = MutableStateFlow(0.8f)
    val bedVolume: StateFlow<Float> = _bedVolume.asStateFlow()

    private val _accentVolume = MutableStateFlow(0.4f)
    val accentVolume: StateFlow<Float> = _accentVolume.asStateFlow()

    private var accentTriggerJob: Job? = null
    private var becomingNoisyReceiver: BroadcastReceiver? = null
    private val random = Random()

    init {
        registerBecomingNoisyReceiver()
    }

    fun isAvailable(track: SoundscapeTrack): Boolean {
        if (track == SoundscapeTrack.SILENT) return true

        val bedId = track.bedResourceName?.let { getRawResId(it) } ?: 0
        val accentId = track.defaultAccentName?.let { getRawResId(it) } ?: 0

        // If the track needs a bed, that bed resource must exist
        if (track.bedResourceName != null && bedId == 0) {
            // For binaural, if room tone is absent, can still check availability
            return false
        }

        // If the track is purely an accent track (like singing bowl or campfire), that accent must exist
        if (track.bedResourceName == null && track.defaultAccentName != null && accentId == 0) {
            return false
        }

        return true
    }

    fun setVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _volume.value = clamped
        bedPlayer?.volume = clamped * _bedVolume.value
        accentPlayer?.volume = clamped * _accentVolume.value
    }

    fun setBedVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _bedVolume.value = clamped
        bedPlayer?.volume = _volume.value * clamped
    }

    fun setAccentVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _accentVolume.value = clamped
        accentPlayer?.volume = _volume.value * clamped
    }

    fun play(track: SoundscapeTrack) {
        if (track == _currentTrack.value && _isPlaying.value) return
        stop()

        _currentTrack.value = track
        if (track == SoundscapeTrack.SILENT) {
            _isPlaying.value = false
            return
        }

        if (!isAvailable(track)) {
            // Cannot play without bundled assets; remain disabled safely
            _isPlaying.value = false
            return
        }

        val mediaAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()

        // 1. Bed Layer (Ambient loop)
        track.bedResourceName?.let { bedName ->
            val resId = getRawResId(bedName)
            if (resId != 0) {
                val player = ExoPlayer.Builder(context)
                    .setAudioAttributes(mediaAttributes, true)
                    .build().apply {
                        repeatMode = Player.REPEAT_MODE_ALL
                        volume = _volume.value * _bedVolume.value
                        val mediaItem = MediaItem.fromUri(Uri.parse("android.resource://${context.packageName}/$resId"))
                        setMediaItem(mediaItem)
                        prepare()
                        play()
                    }
                bedPlayer = player
            }
        }

        // 2. Accent Layer (Singing bowl, wind chimes, distant thunder, crackle)
        track.defaultAccentName?.let { accentName ->
            val accentId = getRawResId(accentName)
            if (accentId != 0) {
                val player = ExoPlayer.Builder(context)
                    .setAudioAttributes(mediaAttributes, false)
                    .build().apply {
                        volume = _volume.value * _accentVolume.value
                        val mediaItem = MediaItem.fromUri(Uri.parse("android.resource://${context.packageName}/$accentId"))
                        setMediaItem(mediaItem)
                        prepare()
                        play()
                    }
                accentPlayer = player

                // Random interval accent triggers for organic variety
                accentTriggerJob = scope.launch(Dispatchers.Default) {
                    while (isActive) {
                        val intervalMs = (15_000L + random.nextInt(25_000)).toLong()
                        delay(intervalMs)
                        if (isActive && _isPlaying.value) {
                            scope.launch(Dispatchers.Main) {
                                try {
                                    player.seekTo(0)
                                    player.prepare()
                                    player.play()
                                } catch (_: Exception) {}
                            }
                        }
                    }
                }
            }
        }

        // 3. Binaural Beat Layer (Mixed quietly under the ambient bed)
        if (track.isBinaural && track.binauralMode != null) {
            binauralEngine.start(track.binauralMode, volume = _volume.value * 0.25f)
        }

        _isPlaying.value = true
    }

    fun stop() {
        _isPlaying.value = false
        accentTriggerJob?.cancel()
        accentTriggerJob = null

        binauralEngine.stop()

        bedPlayer?.let { player ->
            scope.launch {
                try {
                    // Smooth 300ms fadeout
                    for (i in 10 downTo 0) {
                        player.volume = (_volume.value * (i / 10f))
                        delay(30)
                    }
                    player.stop()
                    player.release()
                } catch (_: Exception) {
                    player.release()
                }
            }
        }
        bedPlayer = null

        accentPlayer?.let { player ->
            try {
                player.stop()
                player.release()
            } catch (_: Exception) {}
        }
        accentPlayer = null
    }

    private fun getRawResId(resourceName: String): Int {
        return context.resources.getIdentifier(resourceName, "raw", context.packageName)
    }

    private fun registerBecomingNoisyReceiver() {
        try {
            val filter = IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(c: Context?, intent: Intent?) {
                    if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                        stop()
                    }
                }
            }
            context.registerReceiver(receiver, filter)
            becomingNoisyReceiver = receiver
        } catch (_: Exception) {}
    }
}

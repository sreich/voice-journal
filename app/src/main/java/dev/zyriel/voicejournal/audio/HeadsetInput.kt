package dev.zyriel.voicejournal.audio

import android.annotation.SuppressLint
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaRecorder

/**
 * Chooses a headset microphone for [AudioRecorder]. Without a preferred
 * device the platform records from the built-in mic even while a Bluetooth
 * headset is connected, so the recording never picks up the headset.
 */
object HeadsetInput {

    /**
     * Input device types worth preferring over the built-in mic, best first:
     * LE Audio, classic Bluetooth SCO, then wired and USB headsets.
     * TYPE_BLE_HEADSET only exists from API 31; on older devices no input
     * reports it, so listing it is harmless.
     */
    @SuppressLint("InlinedApi")
    private val PRIORITY = listOf(
        AudioDeviceInfo.TYPE_BLE_HEADSET,
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
        AudioDeviceInfo.TYPE_WIRED_HEADSET,
        AudioDeviceInfo.TYPE_USB_HEADSET,
    )

    /** Index in [types] of the preferred headset input, or null to use the built-in mic. */
    fun pickIndex(types: List<Int>): Int? {
        for (wanted in PRIORITY) {
            val i = types.indexOf(wanted)
            if (i >= 0) return i
        }
        return null
    }

    /** The headset input to record from, or null when none is connected. */
    fun find(audioManager: AudioManager): AudioDeviceInfo? {
        val inputs = audioManager.getDevices(AudioManager.GET_DEVICES_INPUTS)
        return pickIndex(inputs.map { it.type })?.let { inputs[it] }
    }

    /**
     * The AudioRecord source for [headsetType] (null for the built-in mic).
     * The built-in mic keeps VOICE_RECOGNITION. On a Pixel 10 Pro XL with
     * Galaxy Buds3 Pro over LE Audio, VOICE_RECOGNITION returned a slow DC
     * drift instead of speech and VOICE_COMMUNICATION returned zeros; only
     * UNPROCESSED and CAMCORDER (and one run each, see the PR) produced
     * transcribable speech, so an LE Audio headset gets UNPROCESSED where
     * the device supports it, else CAMCORDER.
     */
    fun audioSource(headsetType: Int?, unprocessedSupported: Boolean): Int = when {
        headsetType != AudioDeviceInfo.TYPE_BLE_HEADSET -> MediaRecorder.AudioSource.VOICE_RECOGNITION
        unprocessedSupported -> MediaRecorder.AudioSource.UNPROCESSED
        else -> MediaRecorder.AudioSource.CAMCORDER
    }

    /** True for a classic Bluetooth SCO input, which also needs a communication device. */
    fun isScoInput(device: AudioDeviceInfo): Boolean =
        device.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
}

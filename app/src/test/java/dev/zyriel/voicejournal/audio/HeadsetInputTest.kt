package dev.zyriel.voicejournal.audio

import android.media.AudioDeviceInfo
import android.media.MediaRecorder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HeadsetInputTest {

    private val builtin = AudioDeviceInfo.TYPE_BUILTIN_MIC
    private val ble = AudioDeviceInfo.TYPE_BLE_HEADSET
    private val sco = AudioDeviceInfo.TYPE_BLUETOOTH_SCO
    private val wired = AudioDeviceInfo.TYPE_WIRED_HEADSET
    private val usb = AudioDeviceInfo.TYPE_USB_HEADSET

    @Test fun builtInOnlyKeepsTheBuiltInMic() {
        assertNull(HeadsetInput.pickIndex(listOf(builtin)))
    }

    @Test fun noInputsKeepsTheBuiltInMic() {
        assertNull(HeadsetInput.pickIndex(emptyList()))
    }

    @Test fun leAudioBeatsEverything() {
        assertEquals(2, HeadsetInput.pickIndex(listOf(builtin, wired, ble, sco)))
    }

    @Test fun scoBeatsWiredAndUsb() {
        assertEquals(3, HeadsetInput.pickIndex(listOf(builtin, wired, usb, sco)))
    }

    @Test fun wiredBeatsUsb() {
        assertEquals(1, HeadsetInput.pickIndex(listOf(usb, wired)))
    }

    @Test fun usbHeadsetIsUsedWhenAlone() {
        assertEquals(1, HeadsetInput.pickIndex(listOf(builtin, usb)))
    }

    @Test fun unrelatedTypesAreIgnored() {
        assertNull(HeadsetInput.pickIndex(listOf(AudioDeviceInfo.TYPE_TELEPHONY, AudioDeviceInfo.TYPE_FM_TUNER)))
    }

    @Test fun builtInMicKeepsVoiceRecognition() {
        assertEquals(MediaRecorder.AudioSource.VOICE_RECOGNITION, HeadsetInput.audioSource(null, true))
    }

    @Test fun nonLeAudioHeadsetsKeepVoiceRecognition() {
        assertEquals(MediaRecorder.AudioSource.VOICE_RECOGNITION, HeadsetInput.audioSource(sco, true))
        assertEquals(MediaRecorder.AudioSource.VOICE_RECOGNITION, HeadsetInput.audioSource(wired, false))
    }

    @Test fun leAudioUsesUnprocessedWhenSupported() {
        assertEquals(MediaRecorder.AudioSource.UNPROCESSED, HeadsetInput.audioSource(ble, true))
    }

    @Test fun leAudioFallsBackToCamcorder() {
        assertEquals(MediaRecorder.AudioSource.CAMCORDER, HeadsetInput.audioSource(ble, false))
    }
}

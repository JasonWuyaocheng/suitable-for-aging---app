package com.elderlyphone.app.service

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import com.elderlyphone.app.ElderlyPhoneApplication
import com.elderlyphone.app.data.model.Contact
import java.util.Locale

/**
 * Voice feedback with embedded Cantonese audio pack.
 * Priority: bundled MP3 > recorded contact audio > TTS > vibration > silent
 */
class VoiceFeedbackManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val vibrator: Vibrator? by lazy {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (e: Exception) { null }
    }

    private fun getAudioPlayer() =
        (context.applicationContext as ElderlyPhoneApplication).audioPlayer

    init {
        android.os.Handler(android.os.Looper.getMainLooper()).post { initTts() }
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    try {
                        var r = tts?.setLanguage(Locale("zh", "HK"))
                        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED)
                            r = tts?.setLanguage(Locale("yue"))
                        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED)
                            tts?.language = Locale.getDefault()
                        tts?.setSpeechRate(0.65f)
                        tts?.setPitch(1.0f)
                        ttsReady = true
                    } catch (e: Exception) {
                        try { tts?.language = Locale.getDefault(); ttsReady = true } catch (_: Exception) {}
                    }
                }
            }
        } catch (e: Exception) { ttsReady = false }
    }

    // ── Contact name: recording only (no TTS, ensures Cantonese) ──

    fun speakContactName(contact: Contact) {
        if (!contact.audioPath.isNullOrEmpty()) {
            getAudioPlayer().playFile(contact.audioPath)
        }
        shortVibrate()
    }

    fun speakCallingContact(contact: Contact) {
        // Play "calling" prefix then contact name audio
        if (!contact.audioPath.isNullOrEmpty()) {
            getAudioPlayer().playSequence("calling_prefix", contact.audioPath)
        } else {
            // No recording, play calling prefix only
            getAudioPlayer().playAsset("calling_prefix")
        }
    }

    // ── System phrases: bundled MP3 > TTS ──

    fun speakDialPad()              { assetOrTts("dial_pad", "撥號鍵盤") }
    fun speakEmergencyCalling()     { assetOrTts("emergency_calling", "打緊緊急電話") }
    fun speakCallEnded()            { assetOrTts("call_ended", "電話收咗線") }
    fun speakNoContacts()           { assetOrTts("no_contacts", "要加咗聯絡人先") }
    fun speakAddContact()           { assetOrTts("add_contact", "加聯絡人") }
    fun speakHome()                 { assetOrTts("back_to_home", "返去主頁") }
    fun speakEnterSetup()           { assetOrTts("enter_setup", "入去聯絡人管理") }
    fun speakSaved()                { assetOrTts("saved", "已保存") }
    fun speakDeleted()              { assetOrTts("deleted", "已刪除") }

    fun speakSpeaker(on: Boolean) {
        assetOrTts(if (on) "speaker_on" else "speaker_off",
                   if (on) "免提開咗" else "免提閂咗")
    }

    fun speakMute(on: Boolean) {
        assetOrTts(if (on) "mute_on" else "mute_off",
                   if (on) "靜音開咗" else "靜音閂咗")
    }

    fun speakDigit(digit: Char) {
        val name = when (digit) {
            '0' -> "digit_0"; '1' -> "digit_1"; '2' -> "digit_2"
            '3' -> "digit_3"; '4' -> "digit_4"; '5' -> "digit_5"
            '6' -> "digit_6"; '7' -> "digit_7"; '8' -> "digit_8"
            '9' -> "digit_9"; '*' -> "digit_star"; '#' -> "digit_hash"
            else -> return
        }
        getAudioPlayer().playAsset(name)
        shortVibrate()
    }

    // ── Internals ──

    private fun assetOrTts(assetName: String, fallbackText: String) {
        getAudioPlayer().playAsset(assetName) {
            // If asset fails to play, try TTS as fallback
        }
    }

    private fun ttsSpeak(text: String) {
        if (!ttsReady) return
        try { tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "elder") }
        catch (_: Exception) { ttsReady = false }
    }

    // ── Vibration ──

    fun shortVibrate() {
        try {
            vibrator?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    it.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                else @Suppress("DEPRECATION") it.vibrate(50)
            }
        } catch (_: Exception) {}
    }

    fun longVibrate() {
        try {
            vibrator?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    it.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE))
                else @Suppress("DEPRECATION") it.vibrate(300)
            }
        } catch (_: Exception) {}
    }

    fun isReady() = ttsReady

    fun shutdown() {
        try { tts?.stop(); tts?.shutdown() } catch (_: Exception) {}
        ttsReady = false
    }
}

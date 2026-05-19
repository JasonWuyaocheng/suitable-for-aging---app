package com.elderlyphone.app.ui.call

import android.content.Context
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import androidx.appcompat.app.AppCompatActivity
import coil.load
import coil.transform.CircleCropTransformation
import com.elderlyphone.app.ElderlyPhoneApplication
import com.elderlyphone.app.R
import com.elderlyphone.app.databinding.ActivityInCallBinding
import java.io.File

class InCallActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInCallBinding
    private lateinit var voiceFeedback: com.elderlyphone.app.service.VoiceFeedbackManager
    private lateinit var phoneCallManager: com.elderlyphone.app.service.PhoneCallManager
    private lateinit var telephonyManager: TelephonyManager
    private lateinit var audioManager: AudioManager

    private var phoneNumber: String = ""
    private var ttsName: String = ""
    private var photoPath: String = ""
    private var speakerOn = false
    private var muteOn = false
    private var callStarted = false

    private val handler = Handler(Looper.getMainLooper())
    private val pulseAnimation: AlphaAnimation by lazy {
        AlphaAnimation(1.0f, 0.2f).apply {
            duration = 800
            repeatMode = Animation.REVERSE
            repeatCount = Animation.INFINITE
        }
    }

    private val phoneStateListener = object : PhoneStateListener() {
        override fun onCallStateChanged(state: Int, phoneNumber: String?) {
            when (state) {
                TelephonyManager.CALL_STATE_IDLE -> {
                    if (callStarted) {
                        callStarted = false
                        voiceFeedback.speakCallEnded()
                        handler.postDelayed({ finish() }, 2000L)
                    }
                }
                TelephonyManager.CALL_STATE_OFFHOOK -> {
                    callStarted = true
                }
                TelephonyManager.CALL_STATE_RINGING -> {}
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInCallBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val app = application as ElderlyPhoneApplication
        voiceFeedback = app.voiceFeedback
        phoneCallManager = app.phoneCallManager

        telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        phoneNumber = intent.getStringExtra("phone_number") ?: ""
        ttsName = intent.getStringExtra("tts_name") ?: ""
        photoPath = intent.getStringExtra("photo_path") ?: ""

        setupUI()
        startCall()
    }

    private fun toggleSpeaker() {
        speakerOn = !speakerOn
        try {
            @Suppress("DEPRECATION")
            audioManager.isSpeakerphoneOn = speakerOn
        } catch (e: SecurityException) {
            // MODIFY_PHONE_STATE permission not granted on Android 10+
            speakerOn = !speakerOn // revert
        }
        voiceFeedback.speakSpeaker(speakerOn)
    }

    private fun toggleMute() {
        muteOn = !muteOn
        try {
            @Suppress("DEPRECATION")
            audioManager.isMicrophoneMute = muteOn
        } catch (e: SecurityException) {
            muteOn = !muteOn // revert
        }
        voiceFeedback.speakMute(muteOn)
    }

    private fun setupUI() {
        // Load contact photo
        val photoFile = File(photoPath)
        if (photoFile.exists()) {
            binding.ivContactPhoto.load(photoFile) {
                crossfade(300)
                placeholder(R.drawable.ic_person_placeholder)
                error(R.drawable.ic_person_placeholder)
                transformations(CircleCropTransformation())
            }
        } else {
            binding.ivContactPhoto.setImageResource(R.drawable.ic_person_placeholder)
        }

        binding.vPulseIndicator.startAnimation(pulseAnimation)

        binding.btnSpeaker.setOnClickListener { toggleSpeaker() }
        binding.btnMute.setOnClickListener { toggleMute() }
        binding.btnEndCall.setOnClickListener { endCall() }
    }

    private fun startCall() {
        if (phoneNumber.isNotEmpty()) {
            phoneCallManager.call(phoneNumber)
        }
    }

    private fun endCall() {
        voiceFeedback.speakCallEnded()
        // The PhoneStateListener will detect IDLE and finish
        // But we can also just finish after a delay
        handler.postDelayed({ finish() }, 1500L)
    }

    override fun onResume() {
        super.onResume()
        try {
            @Suppress("DEPRECATION")
            telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_CALL_STATE)
        } catch (e: SecurityException) {
            // READ_PHONE_STATE permission denied on some devices
        }
    }

    override fun onPause() {
        super.onPause()
        try {
            @Suppress("DEPRECATION")
            telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE)
        } catch (e: SecurityException) {
            // Permission denied
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        binding.vPulseIndicator.clearAnimation()
    }
}

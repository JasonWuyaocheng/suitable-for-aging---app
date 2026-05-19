package com.elderlyphone.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.elderlyphone.app.ui.dialpad.DialPadFragment
import com.elderlyphone.app.ui.home.HomeFragment

class MainActivity : AppCompatActivity() {

    private lateinit var voiceFeedback: com.elderlyphone.app.service.VoiceFeedbackManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        voiceFeedback = (application as ElderlyPhoneApplication).voiceFeedback

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HomeFragment())
                .commit()
        }
    }

    fun showDialPad() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, DialPadFragment())
            .addToBackStack("dial_pad")
            .commit()
    }

    fun showHome() {
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack()
        }
        voiceFeedback.speakHome()
    }

    override fun onBackPressed() {
        if (supportFragmentManager.backStackEntryCount > 0) {
            // If on dial pad or other fragments, go back to home
            supportFragmentManager.popBackStack()
            voiceFeedback.speakHome()
        }
        // If on home screen, do nothing - trap the user in the app
        // The user can only exit via home button or setup screen
    }
}

package com.elderlyphone.app

import android.app.Application
import com.elderlyphone.app.data.local.AppDatabase
import com.elderlyphone.app.data.repository.ContactRepository
import com.elderlyphone.app.service.PhoneCallManager
import com.elderlyphone.app.service.VoiceFeedbackManager
import com.elderlyphone.app.util.AudioPlayer
import com.elderlyphone.app.util.AudioRecorder

class ElderlyPhoneApplication : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { ContactRepository(database.contactDao()) }
    val voiceFeedback by lazy { VoiceFeedbackManager(this) }
    val phoneCallManager by lazy { PhoneCallManager(this) }
    val audioPlayer by lazy { AudioPlayer(this) }
    val audioRecorder by lazy { AudioRecorder(this) }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: ElderlyPhoneApplication
            private set
    }
}

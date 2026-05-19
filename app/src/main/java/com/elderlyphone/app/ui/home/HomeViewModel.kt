package com.elderlyphone.app.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import com.elderlyphone.app.ElderlyPhoneApplication
import com.elderlyphone.app.data.model.Contact

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ElderlyPhoneApplication
    private val repository = app.repository

    val contacts: LiveData<List<Contact>> = repository.allContacts.asLiveData()

    private val _navigateToCall = MutableLiveData<Contact?>()
    val navigateToCall: LiveData<Contact?> = _navigateToCall

    private val _navigateToDialPad = MutableLiveData(false)
    val navigateToDialPad: LiveData<Boolean> = _navigateToDialPad

    private val _navigateToSetup = MutableLiveData(false)
    val navigateToSetup: LiveData<Boolean> = _navigateToSetup

    private val _navigateToAddContact = MutableLiveData(false)
    val navigateToAddContact: LiveData<Boolean> = _navigateToAddContact

    private val _emergencyTriggered = MutableLiveData(false)
    val emergencyTriggered: LiveData<Boolean> = _emergencyTriggered

    private var lastTappedId: Long = -1L
    private var lastTapTime: Long = 0L

    fun onContactTapped(contact: Contact) {
        val now = System.currentTimeMillis()
        app.voiceFeedback.speakContactName(contact)

        if (contact.id == lastTappedId && (now - lastTapTime) < 3000L) {
            // Second tap within 3 seconds -> CALL
            lastTappedId = -1L
            lastTapTime = 0L
            app.voiceFeedback.speakCallingContact(contact)
            _navigateToCall.value = contact
        } else {
            // First tap or different contact
            lastTappedId = contact.id
            lastTapTime = now
        }
    }

    fun onDialPadClicked() {
        app.voiceFeedback.speakDialPad()
        _navigateToDialPad.value = true
    }

    fun onAddContactClicked() {
        app.voiceFeedback.speakAddContact()
        _navigateToAddContact.value = true
    }

    fun onEmergencyLongPressed() {
        app.voiceFeedback.speakEmergencyCalling()
        app.voiceFeedback.longVibrate()
        app.phoneCallManager.emergencyCall()
        _emergencyTriggered.value = true
    }

    fun onEmptyAreaLongPressed() {
        app.voiceFeedback.speakEnterSetup()
        _navigateToSetup.value = true
    }

    fun resetNavigateToCall() {
        _navigateToCall.value = null
    }

    fun resetNavigateToDialPad() {
        _navigateToDialPad.value = false
    }

    fun resetNavigateToSetup() {
        _navigateToSetup.value = false
    }

    fun resetNavigateToAddContact() {
        _navigateToAddContact.value = false
    }

    fun resetEmergencyTriggered() {
        _emergencyTriggered.value = false
    }
}

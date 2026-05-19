package com.elderlyphone.app.ui.setup

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.elderlyphone.app.ElderlyPhoneApplication
import com.elderlyphone.app.data.model.Contact
import kotlinx.coroutines.launch

class SetupViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ElderlyPhoneApplication
    private val repository = app.repository

    val contacts = repository.allContacts.asLiveData()

    private val _editingContact = MutableLiveData<Contact?>()
    val editingContact = _editingContact

    private val _saved = MutableLiveData(false)
    val saved = _saved

    private val _deleted = MutableLiveData(false)
    val deleted = _deleted

    private var currentPhotoPath: String? = null
    private var currentAudioPath: String? = null

    fun setPhotoPath(path: String) {
        currentPhotoPath = path
    }

    fun setAudioPath(path: String?) {
        currentAudioPath = path
    }

    fun startNewContact() {
        _editingContact.value = null
        currentPhotoPath = null
        currentAudioPath = null
    }

    fun startEditContact(contact: Contact) {
        _editingContact.value = contact
        currentPhotoPath = contact.photoPath
        currentAudioPath = contact.audioPath
    }

    fun saveContact(phone: String, ttsName: String, isFrequent: Boolean) {
        val photoPath = currentPhotoPath ?: return
        viewModelScope.launch {
            val existing = _editingContact.value
            val maxOrder = repository.getMaxDisplayOrder() ?: 0
            if (existing != null) {
                repository.update(
                    existing.copy(
                        photoPath = photoPath,
                        phoneNumber = phone,
                        ttsName = ttsName,
                        isFrequent = isFrequent,
                        audioPath = currentAudioPath
                    )
                )
            } else {
                repository.insert(
                    Contact(
                        photoPath = photoPath,
                        phoneNumber = phone,
                        ttsName = ttsName,
                        isFrequent = isFrequent,
                        audioPath = currentAudioPath,
                        displayOrder = maxOrder + 1
                    )
                )
            }
            _saved.postValue(true)
        }
    }

    fun deleteContact() {
        val contact = _editingContact.value ?: return
        viewModelScope.launch {
            repository.deleteWithPhoto(contact)
            _deleted.postValue(true)
        }
    }

    fun getPhotoPath(): String? = currentPhotoPath
    fun getAudioPath(): String? = currentAudioPath

    fun resetSaved() { _saved.value = false }
    fun resetDeleted() { _deleted.value = false }
}

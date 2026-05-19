package com.elderlyphone.app.data.repository

import com.elderlyphone.app.data.local.ContactDao
import com.elderlyphone.app.data.model.Contact
import kotlinx.coroutines.flow.Flow
import java.io.File

class ContactRepository(private val dao: ContactDao) {

    val allContacts: Flow<List<Contact>> = dao.observeAll()
    val frequentContacts: Flow<List<Contact>> = dao.observeFrequent()

    suspend fun getById(id: Long) = dao.getById(id)

    suspend fun insert(contact: Contact) = dao.insert(contact)

    suspend fun update(contact: Contact) = dao.update(contact)

    suspend fun deleteWithPhoto(contact: Contact) {
        dao.delete(contact)
        try { File(contact.photoPath).delete() } catch (_: Exception) {}
        contact.audioPath?.let { try { File(it).delete() } catch (_: Exception) {} }
    }

    suspend fun count() = dao.count()

    suspend fun getMaxDisplayOrder() = dao.getMaxDisplayOrder()
}

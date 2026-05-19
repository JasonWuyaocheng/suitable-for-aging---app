package com.elderlyphone.app.data.local

import com.elderlyphone.app.data.model.Contact
import kotlinx.coroutines.flow.Flow

@androidx.room.Dao
interface ContactDao {

    @androidx.room.Query("SELECT * FROM contacts ORDER BY display_order ASC, created_at DESC")
    fun observeAll(): Flow<List<Contact>>

    @androidx.room.Query("SELECT * FROM contacts WHERE is_frequent = 1 ORDER BY display_order ASC")
    fun observeFrequent(): Flow<List<Contact>>

    @androidx.room.Query("SELECT * FROM contacts WHERE id = :id")
    suspend fun getById(id: Long): Contact?

    @androidx.room.Insert
    suspend fun insert(contact: Contact): Long

    @androidx.room.Update
    suspend fun update(contact: Contact)

    @androidx.room.Delete
    suspend fun delete(contact: Contact)

    @androidx.room.Query("SELECT COUNT(*) FROM contacts")
    suspend fun count(): Int

    @androidx.room.Query("SELECT MAX(display_order) FROM contacts")
    suspend fun getMaxDisplayOrder(): Int?
}

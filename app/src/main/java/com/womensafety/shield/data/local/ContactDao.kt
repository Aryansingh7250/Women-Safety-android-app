package com.womensafety.shield.data.local

import androidx.room.*
import com.womensafety.shield.data.model.TrustedContact
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    @Query("SELECT * FROM trusted_contacts ORDER BY isPrimary DESC, name ASC")
    fun getAllContacts(): Flow<List<TrustedContact>>
    
    @Query("SELECT * FROM trusted_contacts ORDER BY isPrimary DESC, name ASC")
    suspend fun getAllContactsList(): List<TrustedContact>

    @Query("SELECT * FROM trusted_contacts WHERE id = :id")
    suspend fun getContactById(id: Int): TrustedContact?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: TrustedContact)

    @Update
    suspend fun updateContact(contact: TrustedContact)

    @Delete
    suspend fun deleteContact(contact: TrustedContact)

    @Query("DELETE FROM trusted_contacts")
    suspend fun deleteAllContacts()

    @Query("SELECT COUNT(*) FROM trusted_contacts")
    suspend fun getContactCount(): Int
}

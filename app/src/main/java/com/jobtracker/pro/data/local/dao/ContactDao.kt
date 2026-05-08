package com.jobtracker.pro.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jobtracker.pro.data.local.entity.ContactEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data-access object for [ContactEntity].
 */
@Dao
interface ContactDao {

    @Query("SELECT * FROM contacts WHERE application_id = :applicationId ORDER BY created_at_millis DESC")
    fun getContactsForApplication(applicationId: Long): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contacts ORDER BY name ASC")
    fun getAllContacts(): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ContactEntity): Long

    @Update
    suspend fun update(entity: ContactEntity)

    @Delete
    suspend fun delete(entity: ContactEntity)
}

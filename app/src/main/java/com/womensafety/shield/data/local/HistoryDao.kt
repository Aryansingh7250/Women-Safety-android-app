package com.womensafety.shield.data.local

import androidx.room.*
import com.womensafety.shield.data.model.SOSHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Query("SELECT * FROM sos_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<SOSHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: SOSHistory)

    @Delete
    suspend fun deleteHistory(history: SOSHistory)

    @Query("DELETE FROM sos_history")
    suspend fun deleteAllHistory()

    @Query("SELECT * FROM sos_history WHERE id = :id")
    suspend fun getHistoryById(id: Int): SOSHistory?
}

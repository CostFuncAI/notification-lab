package com.notificationlab.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for notification history entries.
 */
@Dao
interface HistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: HistoryEntity): Long

    @Query("SELECT * FROM notification_history ORDER BY sentAt DESC")
    fun getAll(): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM notification_history WHERE id = :id")
    suspend fun getById(id: Long): HistoryEntity?

    @Query("DELETE FROM notification_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM notification_history")
    suspend fun deleteAll()

    @Query("DELETE FROM notification_history WHERE sentAt < :timestamp")
    suspend fun deleteOlderThan(timestamp: Long)

    @Query(
        """
        SELECT * FROM notification_history
        WHERE configJson LIKE '%' || :query || '%'
        ORDER BY sentAt DESC
        """,
    )
    fun search(query: String): Flow<List<HistoryEntity>>

    @Query("SELECT COUNT(*) FROM notification_history")
    suspend fun getCount(): Int
}

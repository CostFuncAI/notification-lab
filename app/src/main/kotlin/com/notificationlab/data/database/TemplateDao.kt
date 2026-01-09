package com.notificationlab.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for user-created notification templates.
 */
@Dao
interface TemplateDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(template: TemplateEntity): Long

    @Update
    suspend fun update(template: TemplateEntity)

    @Query("DELETE FROM user_templates WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM user_templates ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<TemplateEntity>>

    @Query("SELECT * FROM user_templates WHERE id = :id")
    suspend fun getById(id: Long): TemplateEntity?

    @Query("SELECT COUNT(*) FROM user_templates")
    suspend fun getCount(): Int

    @Query(
        """
        SELECT * FROM user_templates
        WHERE name LIKE '%' || :query || '%'
           OR description LIKE '%' || :query || '%'
        ORDER BY updatedAt DESC
        """,
    )
    fun search(query: String): Flow<List<TemplateEntity>>
}

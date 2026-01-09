package com.notificationlab.data.repository

import com.notificationlab.data.database.HistoryDao
import com.notificationlab.data.database.HistoryEntity
import com.notificationlab.data.model.HistoryEntry
import com.notificationlab.data.model.NotificationConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository interface for notification history operations.
 */
interface HistoryRepository {

    /**
     * Returns a Flow of all history entries, ordered by most recent first.
     */
    fun getAllHistory(): Flow<List<HistoryEntry>>

    /**
     * Adds a new history entry for a sent notification.
     *
     * @param config The notification configuration that was sent
     * @param wasSuccessful Whether the notification was sent successfully
     * @param errorMessage Error message if sending failed
     * @return The ID of the inserted entry
     */
    suspend fun addEntry(
        config: NotificationConfig,
        wasSuccessful: Boolean,
        errorMessage: String? = null,
    ): Long

    /**
     * Deletes a single history entry by ID.
     */
    suspend fun deleteEntry(id: Long)

    /**
     * Clears all history entries.
     */
    suspend fun clearAll()

    /**
     * Deletes history entries older than the specified number of days.
     *
     * @param olderThanDays Number of days to retain (default 30)
     */
    suspend fun cleanOldEntries(olderThanDays: Int = 30)

    /**
     * Searches history entries by title or text content.
     */
    fun searchHistory(query: String): Flow<List<HistoryEntry>>

    /**
     * Gets the total count of history entries.
     */
    suspend fun getCount(): Int
}

/**
 * Implementation of [HistoryRepository] using Room database.
 */
@Singleton
class HistoryRepositoryImpl @Inject constructor(
    private val historyDao: HistoryDao,
) : HistoryRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override fun getAllHistory(): Flow<List<HistoryEntry>> {
        return historyDao.getAll().map { entities ->
            entities.mapNotNull { entity ->
                entityToDomain(entity)
            }
        }
    }

    override suspend fun addEntry(
        config: NotificationConfig,
        wasSuccessful: Boolean,
        errorMessage: String?,
    ): Long {
        val entity = HistoryEntity(
            configJson = json.encodeToString(config),
            sentAt = System.currentTimeMillis(),
            wasSuccessful = wasSuccessful,
            errorMessage = errorMessage,
        )
        return historyDao.insert(entity)
    }

    override suspend fun deleteEntry(id: Long) {
        historyDao.deleteById(id)
    }

    override suspend fun clearAll() {
        historyDao.deleteAll()
    }

    override suspend fun cleanOldEntries(olderThanDays: Int) {
        val cutoffTimestamp = System.currentTimeMillis() -
            TimeUnit.DAYS.toMillis(olderThanDays.toLong())
        historyDao.deleteOlderThan(cutoffTimestamp)
    }

    override fun searchHistory(query: String): Flow<List<HistoryEntry>> {
        return historyDao.search(query).map { entities ->
            entities.mapNotNull { entity ->
                entityToDomain(entity)
            }
        }
    }

    override suspend fun getCount(): Int {
        return historyDao.getCount()
    }

    private fun entityToDomain(entity: HistoryEntity): HistoryEntry? {
        return try {
            val config = json.decodeFromString<NotificationConfig>(entity.configJson)
            HistoryEntry(
                id = entity.id,
                config = config,
                sentAt = entity.sentAt,
                wasSuccessful = entity.wasSuccessful,
                errorMessage = entity.errorMessage,
            )
        } catch (e: Exception) {
            // Log error and skip invalid entries
            null
        }
    }
}

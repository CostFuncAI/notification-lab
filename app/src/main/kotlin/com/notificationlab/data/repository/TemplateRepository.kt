package com.notificationlab.data.repository

import com.notificationlab.data.database.TemplateDao
import com.notificationlab.data.database.TemplateEntity
import com.notificationlab.data.model.NotificationConfig
import com.notificationlab.data.model.Template
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository interface for notification template operations.
 */
interface TemplateRepository {

    /**
     * Returns a Flow of all templates, ordered by most recently updated.
     */
    fun getAllTemplates(): Flow<List<Template>>

    /**
     * Saves a new template with the given configuration.
     *
     * @param name Template name
     * @param description Template description
     * @param config The notification configuration to save
     * @return The ID of the inserted template
     */
    suspend fun saveTemplate(
        name: String,
        description: String,
        config: NotificationConfig,
    ): Long

    /**
     * Updates an existing template.
     *
     * @param id Template ID to update
     * @param name New template name
     * @param description New template description
     * @param config New notification configuration
     */
    suspend fun updateTemplate(
        id: Long,
        name: String,
        description: String,
        config: NotificationConfig,
    )

    /**
     * Deletes a template by ID.
     */
    suspend fun deleteTemplate(id: Long)

    /**
     * Gets a single template by ID.
     *
     * @return The template, or null if not found
     */
    suspend fun getTemplate(id: Long): Template?

    /**
     * Searches templates by name or description.
     */
    fun searchTemplates(query: String): Flow<List<Template>>

    /**
     * Gets the total count of templates.
     */
    suspend fun getCount(): Int
}

/**
 * Implementation of [TemplateRepository] using Room database.
 */
@Singleton
class TemplateRepositoryImpl @Inject constructor(
    private val templateDao: TemplateDao,
) : TemplateRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override fun getAllTemplates(): Flow<List<Template>> {
        return templateDao.getAll().map { entities ->
            entities.mapNotNull { entity ->
                entityToDomain(entity)
            }
        }
    }

    override suspend fun saveTemplate(
        name: String,
        description: String,
        config: NotificationConfig,
    ): Long {
        val now = System.currentTimeMillis()
        val entity = TemplateEntity(
            name = name,
            description = description,
            configJson = json.encodeToString(config),
            createdAt = now,
            updatedAt = now,
        )
        return templateDao.insert(entity)
    }

    override suspend fun updateTemplate(
        id: Long,
        name: String,
        description: String,
        config: NotificationConfig,
    ) {
        val existing = templateDao.getById(id) ?: return
        val updated = existing.copy(
            name = name,
            description = description,
            configJson = json.encodeToString(config),
            updatedAt = System.currentTimeMillis(),
        )
        templateDao.update(updated)
    }

    override suspend fun deleteTemplate(id: Long) {
        templateDao.deleteById(id)
    }

    override suspend fun getTemplate(id: Long): Template? {
        return templateDao.getById(id)?.let { entityToDomain(it) }
    }

    override fun searchTemplates(query: String): Flow<List<Template>> {
        return templateDao.search(query).map { entities ->
            entities.mapNotNull { entity ->
                entityToDomain(entity)
            }
        }
    }

    override suspend fun getCount(): Int {
        return templateDao.getCount()
    }

    private fun entityToDomain(entity: TemplateEntity): Template? {
        return try {
            val config = json.decodeFromString<NotificationConfig>(entity.configJson)
            Template(
                id = entity.id,
                name = entity.name,
                description = entity.description,
                config = config,
                createdAt = entity.createdAt,
                updatedAt = entity.updatedAt,
            )
        } catch (e: Exception) {
            // Log error and skip invalid entries
            null
        }
    }
}

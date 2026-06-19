package com.axiora.app.core.engine

import com.axiora.app.data.local.dao.PersonDao
import com.axiora.app.data.local.dao.ProjectDao
import com.axiora.app.data.local.dao.MeetingDao
import com.axiora.app.data.local.entity.PersonEntity
import com.axiora.app.domain.models.ContextSnapshot
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EntityResolver @Inject constructor(
    private val personDao: PersonDao,
    private val projectDao: ProjectDao,
    private val meetingDao: MeetingDao
) {

    suspend fun resolveContact(nameOrPronoun: String, context: ContextSnapshot): PersonEntity? {
        val lowerName = nameOrPronoun.lowercase()
        
        // 1. Check Pronouns against context
        if (lowerName in listOf("him", "he", "his")) {
            // Find recent male contact in context (Mock resolution)
            val recentId = context.currentContacts.firstOrNull()
            if (recentId != null) {
                return personDao.getAll().find { it.id == recentId }
            }
        }
        
        if (lowerName in listOf("her", "she")) {
            val recentId = context.currentContacts.firstOrNull()
            if (recentId != null) {
                return personDao.getAll().find { it.id == recentId }
            }
        }

        // 2. Exact or fuzzy match from Database
        val allPersons = personDao.getAll()
        return allPersons.find { it.name.lowercase().contains(lowerName) }
    }

    suspend fun resolveProject(projectName: String): String? {
        val allProjects = projectDao.getAll()
        return allProjects.find { it.name.lowercase().contains(projectName.lowercase()) }?.id
    }

    suspend fun resolveMeeting(meetingReference: String, context: ContextSnapshot): String? {
        if (meetingReference.lowercase() == "that meeting" || meetingReference.lowercase() == "this meeting") {
            return context.activeMeeting?.title // In a real implementation we'd link by ID
        }
        return null
    }
}

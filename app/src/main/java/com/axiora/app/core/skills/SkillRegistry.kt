package com.axiora.app.core.skills

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SkillRegistry @Inject constructor(
    private val skills: Set<@JvmSuppressWildcards Skill>
) {
    fun getSkill(id: String): Skill? {
        return skills.find { it.id == id }
    }

    fun getAllSkills(): List<Skill> {
        return skills.toList()
    }
}

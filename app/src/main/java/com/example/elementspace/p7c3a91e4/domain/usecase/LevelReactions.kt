package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.domain.model.LearningLevel
import com.example.elementspace.p7c3a91e4.domain.model.Reaction
import com.example.elementspace.p7c3a91e4.domain.model.SchoolStage

/**
 * The reactions an element's card lists at each learning level. Beginner: junior-school and hand-animated
 * ones, topped up to three from the next level when the element has that many. School: junior and senior.
 * University: everything. A level that would be empty falls through to the next one, so no element loses
 * its list, but the reaction mechanisms stay at university (QA #37, q37-1: before v1.121.0 every
 * hand-animated reaction counted as beginner, so all the mechanisms showed at 入门 too).
 */
object LevelReactions {
    /** A reaction mechanism (the OpenStax ones): hand-animated and taught at no school stage. */
    fun isMechanism(reaction: Reaction): Boolean = reaction.stages.isEmpty() && !reaction.schematic

    fun forLevel(all: List<Reaction>, level: LearningLevel): List<Reaction> {
        if (level == LearningLevel.UNIVERSITY) return all
        val pool = all.filterNot(::isMechanism).ifEmpty { all }
        val school = pool.filter { it.stages.isNotEmpty() }
        if (level == LearningLevel.SCHOOL) return school.ifEmpty { pool }
        val junior = pool.filter { SchoolStage.JUNIOR in it.stages || !it.schematic }
        return (junior + (school + pool).filter { it !in junior }).take(maxOf(junior.size, 3))
    }
}

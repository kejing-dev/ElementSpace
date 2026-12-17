package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.BundledElementRepository
import com.example.elementspace.p7c3a91e4.data.repository.BundledReactionRepository
import com.example.elementspace.p7c3a91e4.domain.model.LearningLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** QA #37 (q37-1): the reaction mechanisms are university cards; 入门 and 中学 never list them. */
class LevelReactionsTest {
    private val repo = BundledReactionRepository()
    private val symbols = BundledElementRepository().elements().map { it.symbol }

    private fun at(symbol: String, level: LearningLevel) = LevelReactions.forLevel(repo.forSymbol(symbol), level)

    @Test
    fun `bromine lists six reactions at school, none of them mechanisms at beginner, and all of them at university`() {
        val all = repo.forSymbol("Br")
        assertEquals(6, at("Br", LearningLevel.SCHOOL).size)
        assertTrue(at("Br", LearningLevel.BASIC).isNotEmpty())
        assertTrue(at("Br", LearningLevel.BASIC).none(LevelReactions::isMechanism))
        assertEquals(all, at("Br", LearningLevel.UNIVERSITY))
        assertTrue("mech_halohydrin" in all.filter(LevelReactions::isMechanism).map { it.id })
    }

    @Test
    fun `no element lists a mechanism below university, and every element keeps a list at every level`() {
        symbols.forEach { symbol ->
            val all = repo.forSymbol(symbol)
            if (all.isEmpty()) return@forEach
            listOf(LearningLevel.BASIC, LearningLevel.SCHOOL).forEach { level ->
                val shown = LevelReactions.forLevel(all, level)
                assertTrue("$symbol $level is empty", shown.isNotEmpty())
                assertTrue("$symbol $level ${shown.filter(LevelReactions::isMechanism).map { it.id }}", shown.none(LevelReactions::isMechanism))
            }
            assertEquals(all, at(symbol, LearningLevel.UNIVERSITY))
        }
    }

    @Test
    fun `the mechanisms are the thirty-five mech_ reactions`() {
        val mechanisms = repo.all().filter(LevelReactions::isMechanism).map { it.id }.toSet()
        assertEquals(repo.all().map { it.id }.filter { it.startsWith("mech_") }.toSet(), mechanisms)
        assertEquals(35, mechanisms.size)
    }
}

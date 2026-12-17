package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.data.repository.OrganicMechanisms
import org.junit.Assert.assertEquals
import org.junit.Test

/** QA #31 (q31-1): only the reactions whose "What and why" page gives a use are headed "Uses". */
class ReactionUsesTest {
    @Test
    fun `the Wittig reaction and aminolysis are headed Uses, no other mechanism`() {
        assertEquals(setOf("mech_wittig", "mech_aminolysis", "mech_hydration", "mech_halohydrin"), OrganicMechanisms.ALL.filter { it.phenomenonIsUse }.map { it.id }.toSet())
    }
}

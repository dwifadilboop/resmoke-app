package com.example

import com.example.data.SeedContent
import com.example.util.ContentSafetyFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun contentSafetyFilter_allowsSupportiveIndonesianComments() {
        val result = ContentSafetyFilter.checkText("Semangat terus ya! Kamu pasti bisa berhenti vape minggu ini.")
        assertTrue(result.isClean)
    }

    @Test
    fun contentSafetyFilter_blocksInsultsLeetspeakAndSara() {
        assertFalse(ContentSafetyFilter.checkText("Dasar bodoh kamu!").isClean)
        assertFalse(ContentSafetyFilter.checkText("dasar b0d0hhh b4ngs4t").isClean)
        assertFalse(ContentSafetyFilter.checkText("dasar kafir tidak berguna").isClean)
        assertFalse(ContentSafetyFilter.checkText("Kamu bohong banget sih").isClean)
        assertFalse(ContentSafetyFilter.checkText("dasar pembohong").isClean)
    }

    @Test
    fun seedContent_hasYearlyStatsMascotOptionsAndAllExerciseTiers() {
        assertEquals(7, SeedContent.yearlySmokingStats.size)
        assertTrue(SeedContent.mascotColors.size >= 6)
        assertTrue(SeedContent.mascotAccessories.any { it.id == "cap" })
        assertTrue(SeedContent.exerciseMissions.any { it.tier.name == "LIGHT" })
        assertTrue(SeedContent.exerciseMissions.any { it.tier.name == "MODERATE" })
        assertTrue(SeedContent.exerciseMissions.any { it.tier.name == "INTENSE" })
    }
}

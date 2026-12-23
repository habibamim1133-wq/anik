package com.example

import com.example.domain.NutritionCatalog
import com.example.domain.RpgEngine
import com.example.domain.VTaperCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RpgEngineTest {

    @Test
    fun levelAndRankScaleProperlyWithXp() {
        assertEquals(1, RpgEngine.levelForXp(0))
        assertEquals("E", RpgEngine.rankForXp(0).code)
        assertEquals("C", RpgEngine.rankForXp(1500).code)
        assertEquals("A", RpgEngine.rankForXp(5000).code)
        assertEquals("SS", RpgEngine.rankForXp(13500).code)
        assertEquals(4, RpgEngine.evolutionForRank("SS").stage)
    }

    @Test
    fun vTaperRatioCalculatesCorrectly() {
        assertEquals(1.5, RpgEngine.computeVTaperRatio(120.0, 80.0), 0.01)
        assertEquals(0.0, RpgEngine.computeVTaperRatio(120.0, 0.0), 0.01)
    }

    @Test
    fun macroTargetsAndBdFoodsArePopulated() {
        val targets = NutritionCatalog.calculateTargets(70.0, 176.0, 22, "BEGINNER", 74.0)
        assertTrue(targets.calories in 1800..3600)
        assertTrue(targets.proteinG >= 120)
        assertTrue(NutritionCatalog.bdFoods.size >= 10)
        assertTrue(VTaperCatalog.exercises.size >= 25)
        assertEquals(7, VTaperCatalog.weeklyProgram.size)
    }
}

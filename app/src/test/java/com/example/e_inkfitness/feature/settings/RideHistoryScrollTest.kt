package com.example.e_inkfitness.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class RideHistoryScrollTest {

    @Test
    fun partlyVisibleRow_isNotCounted() {
        // Three full rows and a quarter of the fourth
        assertEquals(3, fullRowsPerPage(viewportHeight = 325, rowHeights = listOf(100, 100, 100, 100)))
    }

    @Test
    fun exactFit_countsEveryRow() {
        assertEquals(4, fullRowsPerPage(viewportHeight = 400, rowHeights = listOf(100, 100, 100, 100)))
    }

    @Test
    fun unevenRows_useTheTallest() {
        assertEquals(2, fullRowsPerPage(viewportHeight = 325, rowHeights = listOf(100, 130, 100)))
    }

    @Test
    fun alwaysScrollsAtLeastOneRow() {
        assertEquals(1, fullRowsPerPage(viewportHeight = 0, rowHeights = emptyList()))
        assertEquals(1, fullRowsPerPage(viewportHeight = 80, rowHeights = listOf(100)))
    }
}

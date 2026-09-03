package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SortDirectionTest {

    // Note: The issue description contains an outdated 'Current Code' snippet
    // stating that toggle() is in SortOption. The actual codebase defines toggle()
    // inside the SortDirection enum. We write code and tests against the actual
    // source code implementation.

    @Test
    fun toggle_ascending_returnsDescending() {
        val result = SortDirection.ASCENDING.toggle()
        assertEquals(SortDirection.DESCENDING, result)
    }

    @Test
    fun toggle_descending_returnsAscending() {
        val result = SortDirection.DESCENDING.toggle()
        assertEquals(SortDirection.ASCENDING, result)
    }
}

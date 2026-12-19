package com.wenodh.wenova.data

import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteOrderingTest {
    @Test fun savedOrderWinsAndNewFavoritesFollowCatalogOrder() {
        assertEquals(listOf("pkg.c", "pkg.a", "pkg.b"), orderedFavoritePackages(
            setOf("pkg.a", "pkg.b", "pkg.c"), listOf("pkg.c", "pkg.c", "stale"), listOf("pkg.a", "pkg.b")
        ))
    }
    @Test fun ignoresStalePackagesAndKeepsUnlistedFavorites() {
        assertEquals(listOf("pkg.b", "pkg.a"), orderedFavoritePackages(
            setOf("pkg.a", "pkg.b"), listOf("stale", "pkg.b"), emptyList()
        ))
    }
    @Test fun moveItemReordersWithinBounds() {
        assertEquals(listOf("b", "a", "c"), moveItem(listOf("a", "b", "c"), 0, 1))
        assertEquals(listOf("a", "c", "b"), moveItem(listOf("a", "b", "c"), 1, 1))
    }
    @Test fun moveItemClampsAtEdgesAndHandlesInvalidIndex() {
        val values = listOf("a", "b")
        assertEquals(values, moveItem(values, 0, -1))
        assertEquals(values, moveItem(values, 8, 1))
    }
}

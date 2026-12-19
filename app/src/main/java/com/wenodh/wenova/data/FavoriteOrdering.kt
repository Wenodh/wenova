package com.wenodh.wenova.data

/** Orders installed favourites by saved order, then by app-catalogue order. */
fun orderedFavoritePackages(favorites: Set<String>, savedOrder: List<String>, fallbackOrder: List<String>): List<String> {
    val ordered = (savedOrder + fallbackOrder).filter { it in favorites }.distinct()
    return ordered + (favorites - ordered.toSet()).sorted()
}

/** Returns a copy with the item at [index] moved by [offset], clamped to valid bounds. */
fun <T> moveItem(items: List<T>, index: Int, offset: Int): List<T> {
    if (index !in items.indices || offset == 0) return items
    val target = (index + offset).coerceIn(items.indices)
    if (target == index) return items
    return items.toMutableList().also { list ->
        val item = list.removeAt(index)
        list.add(target, item)
    }
}

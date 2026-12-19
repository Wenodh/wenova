package com.wenodh.wenova.data

/** Offline predictive T9 matching with deterministic relevance ranking. */
object T9Engine {
    private val digitByLetter = mapOf(
        'A' to '2', 'B' to '2', 'C' to '2', 'D' to '3', 'E' to '3', 'F' to '3',
        'G' to '4', 'H' to '4', 'I' to '4', 'J' to '5', 'K' to '5', 'L' to '5',
        'M' to '6', 'N' to '6', 'O' to '6', 'P' to '7', 'Q' to '7', 'R' to '7', 'S' to '7',
        'T' to '8', 'U' to '8', 'V' to '8', 'W' to '9', 'X' to '9', 'Y' to '9', 'Z' to '9'
    )

    fun encode(value: String): String = value.uppercase()
        .filter { it in 'A'..'Z' }.mapNotNull(digitByLetter::get).joinToString("")

    /** Encodes each word separately and keeps spaces as the T9 0 separator. */
    fun encodeWords(value: String): String = value.uppercase()
        .split(Regex("[^A-Z]+"))
        .filter(String::isNotBlank)
        .joinToString("0") { word -> encode(word) }

    /** Lower scores are better; null means no match. */
    fun score(label: String, digits: String): Int? {
        if (digits.isEmpty()) return 0
        if (digits.any { it !in '0'..'9' }) return null
        val full = encodeWords(label)
        val words = label.split(Regex("[^A-Za-z]+"))
            .filter(String::isNotBlank).map(::encode)
        return when {
            full == digits -> 0
            full.startsWith(digits) -> 1
            words.any { it.startsWith(digits) } -> 2
            full.contains(digits) || words.any { it.contains(digits) } -> 3
            isInOrderMatch(full, digits) -> 4
            else -> null
        }
    }

    private fun isInOrderMatch(value: String, query: String): Boolean {
        var queryIndex = 0
        value.forEach { digit ->
            if (queryIndex < query.length && digit == query[queryIndex]) queryIndex++
        }
        return queryIndex == query.length
    }

    fun matches(label: String, digits: String): Boolean = score(label, digits) != null

    fun <T> filter(items: List<T>, digits: String, label: (T) -> String): List<T> {
        if (digits.isEmpty()) return items
        return items.withIndex().mapNotNull { item ->
            score(label(item.value), digits)?.let { Triple(item.index, item.value, it) }
        }.sortedWith(
            compareBy<Triple<Int, T, Int>> { it.third }
                .thenBy { label(it.second).lowercase() }
                .thenBy { it.first }
        ).map { it.second }
    }

    fun filter(apps: List<InstalledApp>, digits: String): List<InstalledApp> =
        filter(apps, digits, InstalledApp::label)
}

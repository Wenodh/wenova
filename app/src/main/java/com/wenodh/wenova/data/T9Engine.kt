package com.wenodh.wenova.data

/**
 * Offline T9 matching for installed-app labels.
 *
 * A sequence can match the beginning of the full label or the beginning
 * of any individual word, so "4663" can find "Good..." and "Phone".
 */
object T9Engine {
    private val digitByLetter = mapOf(
        'A' to '2', 'B' to '2', 'C' to '2',
        'D' to '3', 'E' to '3', 'F' to '3',
        'G' to '4', 'H' to '4', 'I' to '4',
        'J' to '5', 'K' to '5', 'L' to '5',
        'M' to '6', 'N' to '6', 'O' to '6',
        'P' to '7', 'Q' to '7', 'R' to '7', 'S' to '7',
        'T' to '8', 'U' to '8', 'V' to '8',
        'W' to '9', 'X' to '9', 'Y' to '9', 'Z' to '9'
    )

    fun encode(value: String): String = value.uppercase()
        .filter { it in 'A'..'Z' }
        .mapNotNull(digitByLetter::get)
        .joinToString("")

    fun matches(label: String, digits: String): Boolean {
        if (digits.isEmpty()) return true
        if (digits.any { it !in '0'..'9' }) return false
        val words = label.split(Regex("[^A-Za-z]+")).filter(String::isNotBlank)
        return encode(label).startsWith(digits) || words.any { encode(it).startsWith(digits) }
    }

    fun <T> filter(items: List<T>, digits: String, label: (T) -> String): List<T> =
        if (digits.isEmpty()) items else items.filter { matches(label(it), digits) }

    fun filter(apps: List<InstalledApp>, digits: String): List<InstalledApp> =
        filter(apps, digits, InstalledApp::label)
}

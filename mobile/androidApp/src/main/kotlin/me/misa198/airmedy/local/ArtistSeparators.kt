package me.misa198.airmedy.local

val DefaultArtistSeparators: List<String> = listOf(",", "&")

internal fun splitArtistNames(value: String, separators: List<String>): List<String> {
    val delimiters = separators.map(String::trim).filter(String::isNotEmpty)
        .distinct()
        .sortedByDescending(String::length)
    if (delimiters.isEmpty()) return listOf(value.trim()).filter(String::isNotEmpty)
    val pattern = delimiters.joinToString("|") { Regex.escape(it) }
    return value.split(Regex(pattern))
        .map(String::trim)
        .filter(String::isNotEmpty)
        .distinctBy { it.lowercase() }
}

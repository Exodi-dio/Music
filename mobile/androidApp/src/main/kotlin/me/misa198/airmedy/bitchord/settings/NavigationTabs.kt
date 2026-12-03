package me.misa198.airmedy.bitchord.settings

internal object NavigationTabs {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val RADIO = "radio"
    const val LIBRARY = "library"
    const val SEARCH = "search"

    val known = listOf(HOME, EXPLORE, RADIO, LIBRARY, SEARCH)
    val default = known
}

internal fun validatedNavigationTabs(saved: List<String>): List<String> =
    saved.filter { it in NavigationTabs.known }.distinct().ifEmpty { NavigationTabs.default }

internal fun navigationTabVisibility(ids: List<String>, id: String, visible: Boolean): List<String> {
    if (id !in NavigationTabs.known) return ids
    if (visible) return (ids + id).distinct()
    val updated = ids - id
    // Settings remains reachable from the top bar, but at least one music page
    // must always remain visible as the app's landing destination.
    return updated.ifEmpty { ids }
}

internal fun moveNavigationTab(ids: List<String>, id: String, delta: Int): List<String> {
    val from = ids.indexOf(id)
    if (from < 0 || delta == 0) return ids
    val to = (from + delta).coerceIn(ids.indices)
    if (from == to) return ids
    return ids.toMutableList().apply { add(to, removeAt(from)) }
}

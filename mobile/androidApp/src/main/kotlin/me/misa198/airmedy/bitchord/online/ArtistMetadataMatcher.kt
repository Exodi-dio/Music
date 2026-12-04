package me.misa198.airmedy.bitchord.online

import java.text.Normalizer
import java.util.Locale

/** BitChord's catalogue-evidence rules, anchored to Music's local track tags. */
internal object ArtistMetadataMatcher {
    fun nameKey(name: String): String = Normalizer.normalize(
        name.lowercase(Locale.ROOT).replace('$', 's'),
        Normalizer.Form.NFD,
    ).filter(Char::isLetterOrDigit)

    fun titleKey(title: String): String? = nameKey(
        title.substringBefore(" (").substringBefore(" [")
            .removeSuffix(" - Single").removeSuffix(" - EP"),
    ).takeIf { it.length >= 4 }

    fun titleKeys(titles: Collection<String>): Set<String> = titles.mapNotNullTo(HashSet(), ::titleKey)

    fun sharesTitle(localTitles: Collection<String>, onlineTitles: Collection<String>): Boolean {
        val local = titleKeys(localTitles)
        if (local.isEmpty()) return false
        return onlineTitles.any { titleKey(it) in local }
    }
}

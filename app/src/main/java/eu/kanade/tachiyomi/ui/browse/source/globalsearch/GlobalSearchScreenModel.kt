package eu.kanade.tachiyomi.ui.browse.source.globalsearch

import eu.kanade.tachiyomi.source.Source

class GlobalSearchScreenModel(
    initialQuery: String = "",
    initialExtensionFilter: String? = null,
) : SearchScreenModel(State(searchQuery = initialQuery)) {

    init {
        extensionFilter = initialExtensionFilter
        if (initialQuery.isNotBlank() || !initialExtensionFilter.isNullOrBlank()) {
            if (extensionFilter != null) {
                // we're going to use custom extension filter instead
                setSourceFilter(SourceFilter.All)
            }
            search()
        }

        // KMK -->
        shouldPinnedSourcesHidden()
        // KMK <--
    }

    // KMK -->
    /** Set when the search was started from the Kodi source list: only the ticked sources are searched. */
    private val onlySources: Set<Long>? = eu.kanade.presentation.kodi.KodiNav.pendingSearchSources
        .also { eu.kanade.presentation.kodi.KodiNav.pendingSearchSources = null }
    // KMK <--

    override fun getEnabledSources(): List<Source> {
        // KMK -->
        onlySources?.let { ids -> return super.getEnabledSources().filter { it.id in ids } }
        // KMK <--
        return super.getEnabledSources()
            .filter { state.value.sourceFilter != SourceFilter.PinnedOnly || "${it.id}" in pinnedSources }
    }
}

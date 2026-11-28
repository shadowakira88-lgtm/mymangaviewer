package eu.kanade.presentation.kodi

// KMK -->
/** One-shot hand-over between the Kodi home menu and the library screen. */
object KodiNav {
    /** Category (group) that the library should open directly, set by the home menu. */
    @Volatile
    var pendingCategoryId: Long? = null

    /** Sources the next global search must use (set by the Kodi source list, read once by the search). */
    @Volatile
    var pendingSearchSources: Set<Long>? = null
}
// KMK <--

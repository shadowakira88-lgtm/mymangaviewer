package eu.kanade.presentation.kodi

import androidx.compose.runtime.Composable
import eu.kanade.tachiyomi.source.Source
import eu.kanade.tachiyomi.ui.browse.source.globalsearch.SearchItemResult
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.manga.model.asMangaCover
import tachiyomi.i18n.MR
import tachiyomi.i18n.kmk.KMR
import tachiyomi.presentation.core.i18n.stringResource

// KMK -->
/**
 * Kodi page for search results (global search and migrate search): progress and Back on the left, every manga
 * found on the right with its source under the title. Sources still searching are one line each.
 */
@Composable
fun KodiSearchResultsPage(
    title: String,
    items: Map<Source, SearchItemResult>,
    progress: Int,
    total: Int,
    onPick: (Manga) -> Unit,
    onOpen: ((Manga) -> Unit)?,
    onBack: () -> Unit,
) {
    val searching = stringResource(KMR.strings.kodi_migrate_searching)
    val noResult = stringResource(KMR.strings.kodi_migrate_no_result)
    val rows = buildList {
        items.forEach { (source, result) ->
            when (result) {
                is SearchItemResult.Success -> result.result.forEach { m ->
                    add(
                        KodiListItem(
                            title = m.title,
                            subtitle = source.name,
                            cover = m.asMangaCover(),
                            onLongClick = onOpen?.let { open -> { open(m) } },
                        ) { onPick(m) },
                    )
                }
                is SearchItemResult.Loading -> add(KodiListItem("${source.name} - $searching") {})
                else -> Unit
            }
        }
    }
    KodiListPage(
        title = "$title  ($progress/$total)",
        headerActions = listOf(KodiListItem(stringResource(MR.strings.action_cancel)) { onBack() }),
        items = rows.ifEmpty { listOf(KodiListItem(if (progress < total) searching else noResult) {}) },
    )
}
// KMK <--

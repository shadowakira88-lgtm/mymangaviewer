package eu.kanade.presentation.kodi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.presentation.util.Screen
import eu.kanade.tachiyomi.data.download.DownloadManager
import eu.kanade.tachiyomi.data.download.model.Download
import eu.kanade.tachiyomi.ui.manga.MangaScreen
import tachiyomi.domain.chapter.interactor.GetChaptersByMangaId
import tachiyomi.domain.manga.interactor.GetLibraryManga
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.manga.model.asMangaCover
import tachiyomi.domain.storage.service.StorageManager
import tachiyomi.i18n.kmk.KMR
import tachiyomi.presentation.core.i18n.stringResource
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

// KMK -->
/**
 * Queues every chapter of [manga] for download (chapters already downloaded are skipped by the downloader).
 * Returns -1 when no storage folder is set yet (downloads cannot be saved anywhere).
 */
suspend fun queueMangaDownload(manga: Manga): Int {
    if (Injekt.get<StorageManager>().getDownloadsDirectory() == null) return -1
    val chapters = Injekt.get<GetChaptersByMangaId>().await(manga.id).sortedBy { it.chapterNumber }
    if (chapters.isNotEmpty()) Injekt.get<DownloadManager>().downloadChapters(manga, chapters)
    return chapters.size
}

/** Text progress bar, e.g. "■■■■■□□□□□  52%". */
private fun bar(percent: Int): String {
    val filled = (percent.coerceIn(0, 100) + 5) / 10
    return "\u25A0".repeat(filled) + "\u25A1".repeat(10 - filled) + "  $percent%"
}

/**
 * Download list: one line per manga (not per chapter). Manga being downloaded show a progress bar under the title;
 * manga that are fully downloaded show how many chapters can be read offline.
 */
object KodiDownloadScreen : Screen() {
    @Suppress("unused")
    private fun readResolve(): Any = KodiDownloadScreen

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val manager = remember { Injekt.get<DownloadManager>() }
        val queue by manager.queueState.collectAsState()
        val running by manager.isDownloaderRunning.collectAsState(false)
        // page progress is not always pushed through the queue flow, so refresh once a second
        val tick by produceState(0) {
            while (true) {
                kotlinx.coroutines.delay(1000)
                value++
            }
        }
        val library by produceState(emptyList<Manga>()) {
            value = Injekt.get<GetLibraryManga>().await().map { it.manga }
        }
        val offlineLabel = stringResource(KMR.strings.kodi_download_offline)
        val waitingLabel = stringResource(KMR.strings.kodi_download_waiting)
        val items = remember(queue, tick, library) {
            val queued = queue.groupBy { it.manga.id }
            val active = queued.values.map { downloads ->
                val manga = downloads.first().manga
                val done = manager.getDownloadCount(manga)
                val total = done + downloads.size
                val current = downloads.firstOrNull { it.status == Download.State.DOWNLOADING }
                val partial = (current?.progress ?: 0) / 100f
                val percent = if (total == 0) 0 else ((done + partial) * 100 / total).toInt()
                KodiListItem(
                    title = manga.title,
                    subtitle = bar(percent) + "   $done/$total" + if (current == null) "  $waitingLabel" else "",
                    cover = manga.asMangaCover(),
                    onLongClick = { manager.cancelQueuedDownloads(downloads) },
                ) { navigator.push(MangaScreen(manga.id)) }
            }
            val finished = library
                .filter { it.id !in queued.keys }
                .mapNotNull { manga ->
                    val count = manager.getDownloadCount(manga)
                    if (count == 0) {
                        null
                    } else {
                        KodiListItem(
                            title = manga.title,
                            subtitle = "$count $offlineLabel",
                            cover = manga.asMangaCover(),
                        ) { navigator.push(MangaScreen(manga.id)) }
                    }
                }
                .sortedBy { it.title.lowercase() }
            active + finished
        }
        KodiListPage(
            title = stringResource(KMR.strings.latest_download),
            headerActions = listOf(
                if (running) {
                    KodiListItem(stringResource(KMR.strings.kodi_download_pause)) { manager.pauseDownloads() }
                } else {
                    KodiListItem(stringResource(KMR.strings.kodi_download_start)) { manager.startDownloads() }
                },
                KodiListItem(stringResource(KMR.strings.kodi_download_clear)) { manager.clearQueue() },
            ),
            items = items.ifEmpty { listOf(KodiListItem(stringResource(KMR.strings.kodi_empty_list)) {}) },
        )
    }
}
// KMK <--

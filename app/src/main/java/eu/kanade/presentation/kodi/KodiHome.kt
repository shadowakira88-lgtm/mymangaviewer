package eu.kanade.presentation.kodi

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.presentation.manga.components.MangaCover
import tachiyomi.domain.manga.model.MangaCover as DomainMangaCover

// KMK -->
private val QuartzBlue = KodiTheme.Accent
private val QuartzBorder = KodiTheme.Focus
private val QuartzDim = KodiTheme.Text2

data class KodiMenuAction(val title: String, val onMenu: (() -> Unit)? = null, val onClick: () -> Unit)

data class KodiMenuEntry(
    val title: String,
    val actions: List<KodiMenuAction>,
)

data class KodiPoster(val mangaId: Long, val cover: DomainMangaCover)

/**
 * First page, modelled after the Kodi "Quartz" home: a row of posters on top and a horizontal menu
 * below it. The sub-entries of the highlighted menu item are listed right under it.
 * D-pad moves, A opens.
 */
@Composable
fun KodiHome(
    menu: List<KodiMenuEntry>,
    posters: List<KodiPoster>,
    onClickPoster: (Long) -> Unit,
    updateLabel: String,
    onUpdateAll: () -> Unit,
) {
    // Landscape = VR layout (menu across, sub-items under it). Portrait = menu from top to bottom,
    // a tap opens the sub-menu on a new page.
    if (isKodiPortrait()) {
        KodiPortraitHome(menu, updateLabel, onUpdateAll)
    } else {
        KodiLandscapeHome(menu, posters, onClickPoster, updateLabel, onUpdateAll)
    }
}

/** Portrait (non-VR) first page: the menu is a vertical list, a tap opens that menu's list on a new page. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KodiPortraitHome(
    menu: List<KodiMenuEntry>,
    updateLabel: String,
    onUpdateAll: () -> Unit,
) {
    var open by rememberSaveable { mutableIntStateOf(-1) }
    val entry = menu.getOrNull(open)
    if (entry != null) {
        BackHandler { open = -1 }
        KodiListPage(
            title = entry.title,
            items = entry.actions.map { action ->
                KodiListItem(title = action.title, onLongClick = action.onMenu, onClick = action.onClick)
            },
        )
        return
    }

    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { first.requestFocus() } }
    KodiWallpaperBox(fallback = Color.Black) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp)
                .onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyUp && event.key == Key.ButtonX) {
                        onUpdateAll()
                        true
                    } else {
                        false
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(eu.kanade.tachiyomi.R.drawable.elena_logo),
                    contentDescription = null,
                    modifier = Modifier.padding(top = 24.dp).size(120.dp),
                )
                KodiUpdateButton(
                    label = updateLabel,
                    onClick = onUpdateAll,
                    modifier = Modifier.align(Alignment.TopEnd),
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                menu.forEachIndexed { index, menuEntry ->
                    KodiPortraitMenuRow(
                        title = menuEntry.title,
                        onClick = { open = index },
                        modifier = if (index == 0) Modifier.focusRequester(first) else Modifier,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KodiPortraitMenuRow(title: String, onClick: () -> Unit, modifier: Modifier) {
    var hasFocus by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .onFocusChanged { hasFocus = it.isFocused }
            .heightIn(min = 56.dp)
            .background(if (hasFocus) KodiTheme.Raised else KodiTheme.Card, RoundedCornerShape(12.dp))
            .border(
                BorderStroke(if (hasFocus) 1.5.dp else 1.dp, if (hasFocus) QuartzBorder else KodiTheme.Hairline),
                RoundedCornerShape(12.dp),
            )
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp && event.key == Key.ButtonA) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .combinedClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = if (hasFocus) QuartzBlue else KodiTheme.Text1,
            fontSize = 18.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(text = "\u203A", color = QuartzDim, fontSize = 22.sp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KodiLandscapeHome(
    menu: List<KodiMenuEntry>,
    posters: List<KodiPoster>,
    onClickPoster: (Long) -> Unit,
    updateLabel: String,
    onUpdateAll: () -> Unit,
) {
    // KMK -->
    // Start on the middle entry (Library).
    var selected by remember { mutableIntStateOf(menu.size / 2) }
    // KMK <--
    val firstMenuFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { firstMenuFocus.requestFocus() }
    }

    KodiWallpaperBox(fallback = Color.Black) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .onKeyEvent { event ->
                // X: update the whole library
                if (event.type == KeyEventType.KeyUp && event.key == Key.ButtonX) {
                    onUpdateAll()
                    true
                } else {
                    false
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Elena logo fills the space above the menu; the label row below it is locked in the middle of the screen.
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(eu.kanade.tachiyomi.R.drawable.elena_logo),
                contentDescription = null,
                modifier = Modifier.size(120.dp),
            )
            KodiUpdateButton(
                label = updateLabel,
                onClick = onUpdateAll,
                modifier = Modifier.align(Alignment.TopEnd).padding(end = 12.dp),
            )
        }

        // Labels are fixed; only the sub-items underneath scroll when the list is long.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Top,
        ) {
            menu.forEachIndexed { index, entry ->
                KodiMenuLabel(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 132.dp),
                    entry = entry,
                    onSelected = { selected = index },
                    labelModifier = if (index == 0) Modifier.focusRequester(firstMenuFocus) else Modifier,
                )
            }
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Top,
        ) {
            menu.forEachIndexed { index, entry ->
                KodiMenuSubItems(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 132.dp),
                    entry = entry,
                    isSelected = index == selected,
                    onSelected = { selected = index },
                )
            }
        }
    }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KodiUpdateButton(label: String, onClick: () -> Unit, modifier: Modifier) {
    var hasFocus by remember { mutableStateOf(false) }
    Text(
        text = "\u21BB  $label",
        color = if (hasFocus) QuartzBlue else QuartzDim,
        fontSize = 13.sp,
        modifier = modifier
            .onFocusChanged { hasFocus = it.isFocused }
            .border(
                BorderStroke(1.5.dp, if (hasFocus) QuartzBorder else Color.Transparent),
                RoundedCornerShape(3.dp),
            )
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp && event.key == Key.ButtonA) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .combinedClickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KodiPosterItem(
    poster: KodiPoster,
    onClick: () -> Unit,
) {
    var hasFocus by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .onFocusChanged { hasFocus = it.isFocused }
            .border(
                border = BorderStroke(2.dp, if (hasFocus) QuartzBorder else Color.Transparent),
                shape = RoundedCornerShape(3.dp),
            )
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp && event.key == Key.ButtonA) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .combinedClickable(onClick = onClick)
            .padding(2.dp),
    ) {
        MangaCover.Book(
            data = poster.cover,
            modifier = Modifier.height(96.dp),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KodiMenuLabel(
    modifier: Modifier,
    entry: KodiMenuEntry,
    onSelected: () -> Unit,
    labelModifier: Modifier,
) {
    var labelFocused by remember { mutableStateOf(false) }
    Text(
        text = entry.title,
        color = if (labelFocused) QuartzBlue else Color.White,
        fontSize = 15.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .then(labelModifier)
            .onFocusChanged {
                labelFocused = it.isFocused
                if (it.isFocused) onSelected()
            }
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp && event.key == Key.ButtonA) {
                    onSelected()
                    true
                } else {
                    false
                }
            }
            .combinedClickable(onClick = onSelected)
            .padding(vertical = 8.dp),
    )
}

@Composable
private fun KodiMenuSubItems(
    modifier: Modifier,
    entry: KodiMenuEntry,
    isSelected: Boolean,
    onSelected: () -> Unit,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (isSelected) {
            entry.actions.forEach { action ->
                KodiSubItem(action = action, onSelected = onSelected)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KodiSubItem(
    action: KodiMenuAction,
    onSelected: () -> Unit,
) {
    var hasFocus by remember { mutableStateOf(false) }
    Text(
        text = action.title,
        color = if (hasFocus) QuartzBlue else QuartzDim,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged {
                hasFocus = it.isFocused
                if (it.isFocused) onSelected()
            }
            .border(
                border = BorderStroke(1.dp, if (hasFocus) QuartzBorder else Color.Transparent),
                shape = RoundedCornerShape(3.dp),
            )
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp && event.key == Key.ButtonA) {
                    action.onClick()
                    true
                } else if (event.type == KeyEventType.KeyUp && event.key == Key.ButtonY && action.onMenu != null) {
                    action.onMenu.invoke()
                    true
                } else {
                    false
                }
            }
            .combinedClickable(onClick = action.onClick, onLongClick = action.onMenu)
            .padding(vertical = 6.dp),
    )
}
// KMK <--

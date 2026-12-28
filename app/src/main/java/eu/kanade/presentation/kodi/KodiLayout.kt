package eu.kanade.presentation.kodi

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// KMK -->
/**
 * Landscape is the VR layout (side-by-side eyes, Kodi style). Portrait is the normal, non-VR layout:
 * everything is stacked from top to bottom.
 */
@Composable
fun isKodiPortrait(): Boolean = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

/**
 * Two panes: side by side in landscape (left is [leftWidth] wide, or [leftWeight] of the width when it is null),
 * stacked in portrait (the top pane takes at most [topMaxHeight], the bottom pane fills the rest).
 */
@Composable
fun KodiSplit(
    modifier: Modifier,
    left: @Composable (Modifier) -> Unit,
    right: @Composable (Modifier) -> Unit,
    leftWidth: Dp? = null,
    leftWeight: Float = 0.5f,
    topMaxHeight: Dp = 300.dp,
    spacing: Dp = 0.dp,
    // Landscape only: show the right pane on the left side.
    swapInLandscape: Boolean = false,
) {
    if (isKodiPortrait()) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing / 2)) {
            left(Modifier.fillMaxWidth().heightIn(max = topMaxHeight))
            right(Modifier.fillMaxWidth().weight(1f))
        }
    } else {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
            if (swapInLandscape) {
                right(Modifier.weight(1f - leftWeight).fillMaxHeight())
                left(Modifier.weight(leftWeight).fillMaxHeight())
                return@Row
            }
            left(
                if (leftWidth != null) {
                    Modifier.width(leftWidth).fillMaxHeight()
                } else {
                    Modifier.weight(leftWeight).fillMaxHeight()
                },
            )
            right(
                if (leftWidth != null) {
                    Modifier.weight(1f).fillMaxHeight()
                } else {
                    Modifier.weight(1f - leftWeight).fillMaxHeight()
                },
            )
        }
    }
}
// KMK <--

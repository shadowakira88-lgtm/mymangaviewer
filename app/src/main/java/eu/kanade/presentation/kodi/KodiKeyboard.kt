package eu.kanade.presentation.kodi

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.tachiyomi.ui.base.vr.VrState
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

// KMK -->
private val KeyRows = listOf("1234567890", "qwertyuiop", "asdfghjkl", "zxcvbnm.-_")

/**
 * On-screen keyboard in the Kodi style. The typed text is always visible at the top and every key
 * is focusable, so a gamepad can type with the D-pad and A. B / back cancels.
 */
@Composable
fun KodiKeyboardDialog(
    title: String,
    initial: String = "",
    onDismiss: () -> Unit,
    onDone: (String) -> Unit,
) {
    // VR mode: the in-app keyboard (gamepad friendly). Normal mode: the phone's own keyboard.
    val context = LocalContext.current
    val vr = remember { VrState.isActive(context) }
    if (vr) {
        KodiOnScreenKeyboard(title, initial, onDismiss, onDone)
    } else {
        KodiSystemKeyboardDialog(title, initial, onDismiss, onDone)
    }
}

@Composable
private fun KodiSystemKeyboardDialog(
    title: String,
    initial: String,
    onDismiss: () -> Unit,
    onDone: (String) -> Unit,
) {
    var value by remember { mutableStateOf(TextFieldValue(initial, TextRange(initial.length))) }
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        runCatching { focus.requestFocus() }
        keyboard?.show()
    }
    BackHandler(onBack = onDismiss)
    KodiWallpaperBox(fallback = KodiTheme.Bg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(title, color = KodiTheme.Text1, fontSize = 20.sp, fontWeight = FontWeight.Medium)
            BasicTextField(
                value = value,
                onValueChange = { value = it },
                singleLine = true,
                textStyle = TextStyle(color = KodiTheme.Text1, fontSize = 20.sp),
                cursorBrush = SolidColor(KodiTheme.Accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onDone(value.text.trim()) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focus)
                    .background(KodiTheme.Card, RoundedCornerShape(10.dp))
                    .border(BorderStroke(1.5.dp, KodiTheme.Accent), RoundedCornerShape(10.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KodiIconButton(label = stringResource(MR.strings.action_ok), onClick = { onDone(value.text.trim()) })
                KodiIconButton(label = stringResource(MR.strings.action_cancel), onClick = onDismiss)
            }
        }
    }
}

@Composable
private fun KodiOnScreenKeyboard(
    title: String,
    initial: String,
    onDismiss: () -> Unit,
    onDone: (String) -> Unit,
) {
    var text by remember { mutableStateOf(initial) }
    var upper by remember { mutableStateOf(false) }
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { first.requestFocus() } }

    // Drawn inside the normal window (not a Dialog) so it follows the controller mapping and is
    // mirrored for both eyes in VR mode.
    BackHandler(onBack = onDismiss)
    run {
        KodiWallpaperBox(fallback = KodiTheme.Bg) {
            Column(
                modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 32.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(1.5.dp, KodiTheme.Accent), RoundedCornerShape(4.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = text + "│",
                        color = Color.White,
                        fontSize = 20.sp,
                        maxLines = 1,
                    )
                }
                KeyRows.forEachIndexed { rowIndex, row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEachIndexed { i, ch ->
                            val shown = if (upper) ch.uppercaseChar() else ch
                            KodiIconButton(
                                modifier = Modifier
                                    .width(KeyWidth)
                                    .let { if (rowIndex == 1 && i == 0) it.focusRequester(first) else it },
                                label = shown.toString(),
                                onClick = { text += shown },
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    KodiIconButton(label = "⇧ Shift", selected = upper, onClick = { upper = !upper })
                    KodiIconButton(
                        modifier = Modifier.width(150.dp).height(KeyHeight),
                        label = "Space",
                        onClick = { text += " " },
                    )
                    KodiIconButton(label = "⌫", onClick = { text = text.dropLast(1) })
                    KodiIconButton(label = "Clear", onClick = { text = "" })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KodiIconButton(label = stringResource(MR.strings.action_ok), onClick = { onDone(text.trim()) })
                    KodiIconButton(label = stringResource(MR.strings.action_cancel), onClick = onDismiss)
                }
            }
        }
    }
}

private val KeyWidth: Dp = 44.dp
private val KeyHeight: Dp = 34.dp
// KMK <--

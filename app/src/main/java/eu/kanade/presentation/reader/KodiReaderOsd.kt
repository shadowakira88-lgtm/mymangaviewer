package eu.kanade.presentation.reader

import eu.kanade.presentation.kodi.KodiTheme
import eu.kanade.tachiyomi.ui.base.vr.VrGuide
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.BrightnessMedium
import androidx.compose.material.icons.outlined.ChromeReaderMode
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.NavigateBefore
import androidx.compose.material.icons.outlined.NavigateNext
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.tachiyomi.ui.reader.setting.ReadingMode
import tachiyomi.i18n.kmk.KMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

// KMK -->
private val OsdBlue = KodiTheme.Accent
private val OsdLine = KodiTheme.Focus
private val OsdDim = KodiTheme.Text2

/**
 * Reader menu in the style of the Kodi Quartz video OSD: title on top, a seek bar and a row of symbol buttons
 * at the bottom. Everything is focusable so a gamepad can drive it (D-pad moves, A selects).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KodiReaderOsd(
    visible: Boolean,
    mangaTitle: String?,
    chapterTitle: String?,
    currentPage: Int,
    totalPages: Int,
    onPageIndexChange: (Int) -> Unit,
    hasPrevChapter: Boolean,
    hasNextChapter: Boolean,
    onPrevChapter: () -> Unit,
    onNextChapter: () -> Unit,
    mode: ReadingMode,
    onCycleMode: () -> Unit,
    bookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onChapterList: () -> Unit,
    onToggleCrop: () -> Unit,
    onSettings: () -> Unit,
    onBack: () -> Unit,
    // KMK -->
    /** Custom brightness, -75..100 (0 = system brightness). */
    brightness: Int = 0,
    onBrightnessChange: (delta: Int) -> Unit = {},
    /** How many times the magnifier lens zooms in. */
    magnifierZoom: Float = 2.5f,
    onMagnifierZoomChange: (delta: Float) -> Unit = {},
    /** How fast the magnifier lens moves with the D-pad, 1 (slow) .. 10 (fast). */
    magnifierSpeed: Int = 3,
    onMagnifierSpeedChange: (delta: Int) -> Unit = {},
    // KMK <--
) {
    var calibrating by remember { mutableStateOf(false) }
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(visible) {
        if (visible) runCatching { firstFocus.requestFocus() } else calibrating = false
    }
    val modeLabel = when (mode) {
        ReadingMode.RIGHT_TO_LEFT -> stringResource(KMR.strings.reader_mode_rtl)
        ReadingMode.LEFT_TO_RIGHT -> stringResource(KMR.strings.reader_mode_ltr)
        ReadingMode.WEBTOON -> stringResource(KMR.strings.reader_mode_strip)
        else -> mode.name
    }

    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Top: titles
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xCC000000), Color.Transparent)))
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OsdButton(icon = Icons.AutoMirrored.Outlined.ArrowBack, onClick = onBack)
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        text = mangaTitle.orEmpty(),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = chapterTitle.orEmpty(),
                        color = OsdDim,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Bottom: VR panel (optional), seek bar and buttons
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD000000))))
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (calibrating) {
                    KodiVrPanel(onClose = { calibrating = false })
                    Spacer(Modifier.height(8.dp))
                }
                if (totalPages > 0) {
                    OsdSeekBar(currentPage, totalPages, onPageIndexChange)
                    Spacer(Modifier.height(6.dp))
                }
                // KMK -->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OsdButton(
                        icon = Icons.Outlined.BrightnessMedium,
                        label = "−",
                        onClick = { onBrightnessChange(-10) },
                    )
                    val auto = stringResource(KMR.strings.reader_osd_brightness_auto)
                    Text(
                        text = stringResource(KMR.strings.reader_osd_brightness) + ": " +
                            (if (brightness == 0) auto else "$brightness"),
                        color = Color.White,
                        fontSize = 13.sp,
                    )
                    OsdButton(
                        icon = Icons.Outlined.BrightnessMedium,
                        label = "+",
                        onClick = { onBrightnessChange(10) },
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OsdButton(label = "−", onClick = { onMagnifierZoomChange(-0.5f) })
                    Text(
                        text = stringResource(KMR.strings.reader_osd_lens_zoom) + ": " +
                            String.format(java.util.Locale.US, "%.1fx", magnifierZoom),
                        color = Color.White,
                        fontSize = 13.sp,
                    )
                    OsdButton(label = "+", onClick = { onMagnifierZoomChange(0.5f) })
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OsdButton(label = "−", onClick = { onMagnifierSpeedChange(-1) })
                    Text(
                        text = stringResource(KMR.strings.reader_osd_lens_speed) + ": " + magnifierSpeed,
                        color = Color.White,
                        fontSize = 13.sp,
                    )
                    OsdButton(label = "+", onClick = { onMagnifierSpeedChange(1) })
                }
                Spacer(Modifier.height(6.dp))
                // KMK <--
                // KMK -->
                // Buttons wrap onto a second line when the screen is narrow (portrait), so all of them stay visible.
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // KMK <--
                    OsdButton(
                        icon = Icons.Outlined.SkipPrevious,
                        enabled = hasPrevChapter,
                        onClick = onPrevChapter,
                        modifier = Modifier.focusRequester(firstFocus),
                    )
                    OsdButton(
                        icon = Icons.Outlined.NavigateBefore,
                        onClick = { onPageIndexChange((currentPage - 2).coerceAtLeast(0)) },
                    )
                    OsdButton(
                        icon = Icons.Outlined.NavigateNext,
                        onClick = { onPageIndexChange(currentPage.coerceAtMost((totalPages - 1).coerceAtLeast(0))) },
                    )
                    OsdButton(icon = Icons.Outlined.SkipNext, enabled = hasNextChapter, onClick = onNextChapter)
                    OsdButton(icon = Icons.Outlined.ChromeReaderMode, label = modeLabel, onClick = onCycleMode)
                    OsdButton(
                        icon = if (bookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                        selected = bookmarked,
                        onClick = onToggleBookmark,
                    )
                    OsdButton(icon = Icons.Outlined.FormatListNumbered, onClick = onChapterList)
                    OsdButton(icon = Icons.Outlined.Crop, onClick = onToggleCrop)
                    OsdButton(label = "VR", selected = calibrating, onClick = { calibrating = !calibrating })
                    OsdButton(icon = Icons.Outlined.Settings, onClick = onSettings)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OsdButton(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    label: String? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    var hasFocus by remember { mutableStateOf(false) }
    val tint = when {
        !enabled -> KodiTheme.Disabled
        hasFocus || selected -> OsdBlue
        else -> KodiTheme.Text1
    }
    Row(
        modifier = modifier
            .onFocusChanged { hasFocus = it.isFocused }
            // KMK -->
            .heightIn(min = 44.dp)
            .background(if (hasFocus) KodiTheme.Raised else KodiTheme.Card, RoundedCornerShape(10.dp))
            .border(
                BorderStroke(if (hasFocus) 1.5.dp else 1.dp, if (hasFocus) OsdLine else KodiTheme.Hairline),
                RoundedCornerShape(10.dp),
            )
            // KMK <--
            .onKeyEvent { event ->
                if (enabled && event.type == KeyEventType.KeyUp && event.key == Key.ButtonA) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .combinedClickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        // KMK -->
        if (label != null) {
            Text(label, color = tint, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
        }
        // KMK <--
    }
}

/** Kodi-like progress bar. Left/right on a gamepad changes the page; touch tap/drag seeks. */
@Composable
private fun OsdSeekBar(currentPage: Int, totalPages: Int, onPageIndexChange: (Int) -> Unit) {
    var hasFocus by remember { mutableStateOf(false) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    fun seek(x: Float) {
        if (size.width <= 0) return
        val page = (x / size.width * totalPages).toInt().coerceIn(0, totalPages - 1)
        onPageIndexChange(page)
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text("$currentPage", color = Color.White, fontSize = 13.sp)
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
                .height(22.dp)
                .onFocusChanged { hasFocus = it.isFocused }
                .onKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) {
                        false
                    } else if (event.key == Key.DirectionLeft) {
                        onPageIndexChange((currentPage - 2).coerceAtLeast(0))
                        true
                    } else if (event.key == Key.DirectionRight) {
                        onPageIndexChange(currentPage.coerceAtMost((totalPages - 1).coerceAtLeast(0)))
                        true
                    } else {
                        false
                    }
                }
                .focusable()
                .onSizeChangedCompat { size = it }
                .pointerInput(totalPages) { detectTapGestures { seek(it.x) } }
                .pointerInput(totalPages) { detectHorizontalDragGestures { change, _ -> seek(change.position.x) } }
                .drawBehind {
                    val h = if (hasFocus) 8.dp.toPx() else 5.dp.toPx()
                    val y = (this.size.height - h) / 2f
                    drawRect(Color(0x66FFFFFF), Offset(0f, y), Size(this.size.width, h))
                    val frac = if (totalPages > 0) currentPage.toFloat() / totalPages else 0f
                    drawRect(
                        if (hasFocus) OsdBlue else KodiTheme.Text2,
                        Offset(0f, y),
                        Size(this.size.width * frac, h),
                    )
                },
        )
        Text("$totalPages", color = Color.White, fontSize = 13.sp)
    }
}

private fun Modifier.onSizeChangedCompat(onSize: (IntSize) -> Unit): Modifier = this.onSizeChanged(onSize)

/** VR calibration, drawn inside the reader UI so it is mirrored into both eyes. Same list and order as the settings screen. */
@Composable
private fun KodiVrPanel(onClose: () -> Unit) {
    val prefs = remember { Injekt.get<UiPreferences>() }
    // While the panel is open the frame of each eye is outlined.
    DisposableEffect(Unit) {
        VrGuide.on.value = true
        onDispose { VrGuide.on.value = false }
    }
    val uiScale by prefs.vrUiScale().collectAsState()
    val sysZoom by prefs.vrSystemZoom().collectAsState()
    val aspect by prefs.vrAspect().collectAsState()
    val eyeDistance by prefs.vrEyeDistance().collectAsState()
    val offsetY by prefs.vrOffsetY().collectAsState()
    val offsetX by prefs.vrOffsetX().collectAsState()
    val boxW by prefs.vrBoxW().collectAsState()
    val boxH by prefs.vrBoxH().collectAsState()
    val cutL by prefs.vrCutL().collectAsState()
    val cutR by prefs.vrCutR().collectAsState()
    val cutT by prefs.vrCutT().collectAsState()
    val cutB by prefs.vrCutB().collectAsState()
    val leftX by prefs.vrLeftX().collectAsState()
    val leftY by prefs.vrLeftY().collectAsState()
    val rightX by prefs.vrRightX().collectAsState()
    val rightY by prefs.vrRightY().collectAsState()

    Column(
        modifier = Modifier
            .heightIn(max = 260.dp)
            .background(KodiTheme.PanelSoft, RoundedCornerShape(6.dp))
            .border(BorderStroke(1.dp, OsdBlue), RoundedCornerShape(6.dp))
            .padding(10.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        VrRow(stringResource(KMR.strings.vr_eye_distance), eyeDistance, " px") {
            prefs.vrEyeDistance().set((eyeDistance + it * 5).coerceIn(-300, 300))
        }
        VrRow(stringResource(KMR.strings.vr_vertical_shift), offsetY, " px") {
            prefs.vrOffsetY().set((offsetY + it * 5).coerceIn(-200, 200))
        }
        VrRow(stringResource(KMR.strings.vr_horizontal_shift), offsetX, " px") {
            prefs.vrOffsetX().set((offsetX + it * 5).coerceIn(-300, 300))
        }
        VrRow(stringResource(KMR.strings.vr_ui_size), uiScale, "%") {
            prefs.vrUiScale().set((uiScale + it * 5).coerceIn(30, 150))
        }
        VrRow(stringResource(KMR.strings.vr_system_zoom), sysZoom, "%") {
            prefs.vrSystemZoom().set((sysZoom + it * 5).coerceIn(50, 150))
        }
        VrRow(stringResource(KMR.strings.vr_resize_h_both), boxW, "%") {
            prefs.vrBoxW().set((boxW + it * 5).coerceIn(30, 100))
        }
        VrRow(stringResource(KMR.strings.vr_resize_h_right), cutR, "%") {
            prefs.vrCutR().set((cutR + it * 5).coerceIn(0, 60))
        }
        VrRow(stringResource(KMR.strings.vr_resize_h_left), cutL, "%") {
            prefs.vrCutL().set((cutL + it * 5).coerceIn(0, 60))
        }
        VrRow(stringResource(KMR.strings.vr_resize_v_both), boxH, "%") {
            prefs.vrBoxH().set((boxH + it * 5).coerceIn(30, 100))
        }
        VrRow(stringResource(KMR.strings.vr_resize_v_up), cutT, "%") {
            prefs.vrCutT().set((cutT + it * 5).coerceIn(0, 60))
        }
        VrRow(stringResource(KMR.strings.vr_resize_v_down), cutB, "%") {
            prefs.vrCutB().set((cutB + it * 5).coerceIn(0, 60))
        }
        VrRow(stringResource(KMR.strings.vr_left_eye_vertical), leftY, " px") {
            prefs.vrLeftY().set((leftY + it).coerceIn(-150, 150))
        }
        VrRow(stringResource(KMR.strings.vr_right_eye_vertical), rightY, " px") {
            prefs.vrRightY().set((rightY + it).coerceIn(-150, 150))
        }
        VrRow(stringResource(KMR.strings.vr_left_eye_horizontal), leftX, " px") {
            prefs.vrLeftX().set((leftX + it).coerceIn(-150, 150))
        }
        VrRow(stringResource(KMR.strings.vr_right_eye_horizontal), rightX, " px") {
            prefs.vrRightX().set((rightX + it).coerceIn(-150, 150))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OsdButton(label = stringResource(KMR.strings.vr_reset), onClick = {
                prefs.vrUiScale().delete()
                prefs.vrSystemZoom().delete()
                prefs.vrEyeDistance().delete()
                prefs.vrOffsetY().delete()
                prefs.vrOffsetX().delete()
                prefs.vrBoxW().delete()
                prefs.vrBoxH().delete()
                prefs.vrCutL().delete()
                prefs.vrCutR().delete()
                prefs.vrCutT().delete()
                prefs.vrCutB().delete()
                prefs.vrLeftX().delete()
                prefs.vrLeftY().delete()
                prefs.vrRightX().delete()
                prefs.vrRightY().delete()
            })
            OsdButton(label = stringResource(KMR.strings.reader_osd_close), onClick = onClose)
        }
        // ElenaManga extra (below Reset calibration)
        VrRow(stringResource(KMR.strings.vr_pixel_ratio), aspect, "%") {
            prefs.vrAspect().set((aspect + it * 5).coerceIn(50, 150))
        }
    }
}

@Composable
private fun VrRow(label: String, value: Int, unit: String, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, color = Color.White, fontSize = 13.sp, modifier = Modifier.width(230.dp), maxLines = 1)
        OsdButton(label = "−", onClick = { onChange(-1) })
        Text("$value$unit", color = OsdBlue, fontSize = 13.sp, modifier = Modifier.width(64.dp))
        OsdButton(label = "+", onClick = { onChange(1) })
    }
}
// KMK <--

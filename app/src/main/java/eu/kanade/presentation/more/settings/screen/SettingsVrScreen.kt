package eu.kanade.presentation.more.settings.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import dev.icerock.moko.resources.StringResource
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.tachiyomi.ui.base.vr.VrGuide
import kotlinx.collections.immutable.persistentListOf
import tachiyomi.i18n.kmk.KMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

// KMK -->
/**
 * VR calibration, similar to Kodi's video calibration. Changes apply live, so they can be adjusted
 * while looking through the goggles.
 */
object SettingsVrScreen : SearchableSettings {
    @Suppress("unused")
    private fun readResolve(): Any = SettingsVrScreen

    @ReadOnlyComposable
    @Composable
    override fun getTitleRes(): StringResource = KMR.strings.vr_settings

    @Composable
    override fun getPreferences(): List<Preference> {
        val uiPreferences = remember { Injekt.get<UiPreferences>() }
        // While this screen is open the frame of each eye is outlined.
        DisposableEffect(Unit) {
            VrGuide.on.value = true
            onDispose { VrGuide.on.value = false }
        }
        val uiScale by uiPreferences.vrUiScale().collectAsState()
        val sysZoom by uiPreferences.vrSystemZoom().collectAsState()
        val aspect by uiPreferences.vrAspect().collectAsState()
        val eyeDistance by uiPreferences.vrEyeDistance().collectAsState()
        val offsetY by uiPreferences.vrOffsetY().collectAsState()
        val offsetX by uiPreferences.vrOffsetX().collectAsState()
        val boxW by uiPreferences.vrBoxW().collectAsState()
        val boxH by uiPreferences.vrBoxH().collectAsState()
        val cutL by uiPreferences.vrCutL().collectAsState()
        val cutR by uiPreferences.vrCutR().collectAsState()
        val cutT by uiPreferences.vrCutT().collectAsState()
        val cutB by uiPreferences.vrCutB().collectAsState()
        val leftX by uiPreferences.vrLeftX().collectAsState()
        val leftY by uiPreferences.vrLeftY().collectAsState()
        val rightX by uiPreferences.vrRightX().collectAsState()
        val rightY by uiPreferences.vrRightY().collectAsState()

        return listOf(
            Preference.PreferenceGroup(
                title = stringResource(KMR.strings.vr_settings),
                preferenceItems = persistentListOf(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = uiPreferences.vrMode(),
                        title = stringResource(KMR.strings.pref_vr_mode),
                        subtitle = stringResource(KMR.strings.pref_vr_mode_summary),
                    ),
                    // Same list, same order as ElenaKodi, Elena Launcher and Shadow Explorer.
                    slider(eyeDistance, -300..300, 5, stringResource(KMR.strings.vr_eye_distance), stringResource(KMR.strings.vr_eye_distance_summary), " px") { uiPreferences.vrEyeDistance().set(it) },
                    slider(offsetY, -200..200, 5, stringResource(KMR.strings.vr_vertical_shift), null, " px") { uiPreferences.vrOffsetY().set(it) },
                    slider(offsetX, -300..300, 5, stringResource(KMR.strings.vr_horizontal_shift), null, " px") { uiPreferences.vrOffsetX().set(it) },
                    slider(uiScale, 30..150, 5, stringResource(KMR.strings.vr_ui_size), stringResource(KMR.strings.vr_ui_size_summary), "%") { uiPreferences.vrUiScale().set(it) },
                    slider(sysZoom, 50..150, 5, stringResource(KMR.strings.vr_system_zoom), null, "%") { uiPreferences.vrSystemZoom().set(it) },
                    slider(boxW, 30..100, 5, stringResource(KMR.strings.vr_resize_h_both), null, "%") { uiPreferences.vrBoxW().set(it) },
                    slider(cutR, 0..60, 5, stringResource(KMR.strings.vr_resize_h_right), null, "%") { uiPreferences.vrCutR().set(it) },
                    slider(cutL, 0..60, 5, stringResource(KMR.strings.vr_resize_h_left), null, "%") { uiPreferences.vrCutL().set(it) },
                    slider(boxH, 30..100, 5, stringResource(KMR.strings.vr_resize_v_both), null, "%") { uiPreferences.vrBoxH().set(it) },
                    slider(cutT, 0..60, 5, stringResource(KMR.strings.vr_resize_v_up), null, "%") { uiPreferences.vrCutT().set(it) },
                    slider(cutB, 0..60, 5, stringResource(KMR.strings.vr_resize_v_down), null, "%") { uiPreferences.vrCutB().set(it) },
                    slider(leftY, -150..150, 1, stringResource(KMR.strings.vr_left_eye_vertical), null, " px") { uiPreferences.vrLeftY().set(it) },
                    slider(rightY, -150..150, 1, stringResource(KMR.strings.vr_right_eye_vertical), null, " px") { uiPreferences.vrRightY().set(it) },
                    slider(leftX, -150..150, 1, stringResource(KMR.strings.vr_left_eye_horizontal), null, " px") { uiPreferences.vrLeftX().set(it) },
                    slider(rightX, -150..150, 1, stringResource(KMR.strings.vr_right_eye_horizontal), null, " px") { uiPreferences.vrRightX().set(it) },
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(KMR.strings.vr_reset),
                        onClick = {
                            uiPreferences.vrUiScale().delete()
                            uiPreferences.vrSystemZoom().delete()
                            uiPreferences.vrEyeDistance().delete()
                            uiPreferences.vrOffsetY().delete()
                            uiPreferences.vrOffsetX().delete()
                            uiPreferences.vrBoxW().delete()
                            uiPreferences.vrBoxH().delete()
                            uiPreferences.vrCutL().delete()
                            uiPreferences.vrCutR().delete()
                            uiPreferences.vrCutT().delete()
                            uiPreferences.vrCutB().delete()
                            uiPreferences.vrLeftX().delete()
                            uiPreferences.vrLeftY().delete()
                            uiPreferences.vrRightX().delete()
                            uiPreferences.vrRightY().delete()
                        },
                    ),
                    // ElenaManga extra (below Reset calibration)
                    slider(aspect, 50..150, 5, stringResource(KMR.strings.vr_pixel_ratio), stringResource(KMR.strings.vr_pixel_ratio_summary), "%") { uiPreferences.vrAspect().set(it) },
                ),
            ),
        )
    }

    private fun slider(
        value: Int,
        range: IntRange,
        step: Int,
        title: String,
        subtitle: String?,
        unit: String,
        onChange: (Int) -> Unit,
    ) = Preference.PreferenceItem.SliderPreference(
        value = value,
        valueRange = range step step,
        title = title,
        subtitle = subtitle,
        valueString = "$value$unit",
        steps = (range.last - range.first) / step - 1,
        onValueChanged = { onChange(it) },
    )
}
// KMK <--

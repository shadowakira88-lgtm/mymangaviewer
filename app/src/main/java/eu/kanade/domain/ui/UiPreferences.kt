package eu.kanade.domain.ui

import androidx.compose.material3.FabPosition
import com.materialkolor.PaletteStyle
import eu.kanade.domain.ui.model.AppTheme
import eu.kanade.domain.ui.model.TabletUiMode
import eu.kanade.domain.ui.model.ThemeMode
import tachiyomi.core.common.preference.PreferenceStore
import tachiyomi.core.common.preference.getEnum
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

class UiPreferences(
    private val preferenceStore: PreferenceStore,
) {

    fun themeMode() = preferenceStore.getEnum("pref_theme_mode_key", ThemeMode.SYSTEM)

    fun appTheme() = preferenceStore.getEnum(
        "pref_app_theme",
        AppTheme.MONET,
    )

    fun themeDarkAmoled() = preferenceStore.getBoolean("pref_theme_dark_amoled_key", false)

    // KMK -->
    /** Kodi-style library: cover on the left, list on the right. */
    fun kodiLayout() = preferenceStore.getBoolean("pref_kodi_layout_key", true)

    /** Version stamp of the custom Kodi wallpaper (0 = none). */
    fun kodiWallpaperVersion() = preferenceStore.getLong("pref_kodi_wallpaper_version", 0L)

    /** Side-by-side (left/right eye) rendering for phone VR goggles. */
    // KMK -->
    // On by default: landscape is the VR layout (the key changed when VR became landscape-only).
    fun vrMode() = preferenceStore.getBoolean("pref_vr_landscape_key", true)
    // KMK <--

    /** VR: UI size in percent. Smaller means more room for the layout in each eye. */
    fun vrUiScale() = preferenceStore.getInt("pref_vr_ui_scale", 50)

    /** VR: pixel ratio (horizontal stretch), in percent. Extra, below Reset calibration. */
    fun vrAspect() = preferenceStore.getInt("pref_vr_aspect", 100)

    // Shared Elena VR calibration (same list and meaning as ElenaKodi, Elena Launcher and Shadow Explorer).
    /** VR: eye distance in px, positive moves the two views closer to the middle. */
    fun vrEyeDistance() = preferenceStore.getInt("pref_vr2_eye_distance", 0)

    /** VR: vertical shift in px, positive moves down. */
    fun vrOffsetY() = preferenceStore.getInt("pref_vr_offset_y", 0)

    /** VR: horizontal shift in px, positive moves right. */
    fun vrOffsetX() = preferenceStore.getInt("pref_vr2_offset_x", 0)

    /** VR: system zoom (both eyes), percent. */
    fun vrSystemZoom() = preferenceStore.getInt("pref_vr2_system_zoom", 100)

    /** VR: size of each eye's view, percent (both sides). */
    fun vrBoxW() = preferenceStore.getInt("pref_vr2_box_w", 100)
    fun vrBoxH() = preferenceStore.getInt("pref_vr2_box_h", 100)

    /** VR: percent trimmed from one side of each eye's view. */
    fun vrCutL() = preferenceStore.getInt("pref_vr2_cut_l", 0)
    fun vrCutR() = preferenceStore.getInt("pref_vr2_cut_r", 0)
    fun vrCutT() = preferenceStore.getInt("pref_vr2_cut_t", 0)
    fun vrCutB() = preferenceStore.getInt("pref_vr2_cut_b", 0)

    /** VR: per-eye calibration in px. */
    fun vrLeftX() = preferenceStore.getInt("pref_vr2_left_x", 0)
    fun vrLeftY() = preferenceStore.getInt("pref_vr2_left_y", 0)
    fun vrRightX() = preferenceStore.getInt("pref_vr2_right_x", 0)
    fun vrRightY() = preferenceStore.getInt("pref_vr2_right_y", 0)

    /** Controller mapping: key code assigned to an action (see ControllerMapping). */
    /** How many times the reader magnifier lens zooms in. */
    fun magnifierZoom() = preferenceStore.getFloat("pref_magnifier_zoom", 2.5f)

    /** How far the magnifier lens moves per D-pad press, 1 (slow) .. 10 (fast). */
    fun magnifierSpeed() = preferenceStore.getInt("pref_magnifier_speed", 3)

    fun controllerKey(action: String, default: Int) = preferenceStore.getInt("pref_ctrl_$action", default)

    /** GitHub repository (owner/name) whose `latest` release is used for in-app updates. */
    fun updateRepo() = preferenceStore.getString("pref_elena_update_repo", "shadowakira88-lgtm/mymangaviewer")
    // KMK <--

    // KMK -->
    fun colorTheme() = preferenceStore.getInt("pref_color_theme", 0xFFDF0090.toInt())

    fun customThemeStyle() = preferenceStore.getEnum("pref_custom_theme_style_key", PaletteStyle.Fidelity)

    fun themeCoverBased() = preferenceStore.getBoolean("pref_theme_cover_based_key", true)

    fun themeCoverBasedStyle() = preferenceStore.getEnum("pref_theme_cover_based_style_key", PaletteStyle.Vibrant)

    fun preloadLibraryColor() = preferenceStore.getBoolean("pref_preload_library_color_key", true)
    // KMK <--

    fun relativeTime() = preferenceStore.getBoolean("relative_time_v2", true)

    fun dateFormat() = preferenceStore.getString("app_date_format", "")

    fun tabletUiMode() = preferenceStore.getEnum("tablet_ui_mode", TabletUiMode.AUTOMATIC)

    fun imagesInDescription() = preferenceStore.getBoolean("pref_render_images_description", true)

    // SY -->

    fun expandFilters() = preferenceStore.getBoolean("eh_expand_filters", false)

    fun hideFeedTab() = preferenceStore.getBoolean("hide_latest_tab", false)

    fun feedTabInFront() = preferenceStore.getBoolean("latest_tab_position", false)

    // KMK -->
    fun expandRelatedMangas() = preferenceStore.getBoolean("expand_related_mangas", true)

    fun relatedMangasInOverflow() = preferenceStore.getBoolean("related_mangas_in_overflow", false)

    fun showHomeOnRelatedMangas() = preferenceStore.getBoolean("show_home_on_related_mangas", true)

    fun readButtonPosition() = preferenceStore.getString("reading_button_position", FabPosition.End.toString())

    fun usePanoramaCoverFlow() = preferenceStore.getBoolean("use_panorama_cover_flow", false)

    fun usePanoramaCoverAlways() = preferenceStore.getBoolean("use_panorama_cover_grid", true)

    fun usePanoramaCoverMangaInfo() = preferenceStore.getBoolean("use_panorama_cover_manga_info", false)

    fun topAlignCover() = preferenceStore.getBoolean("top_align_cover", false)
    // KMK <--

    fun recommendsInOverflow() = preferenceStore.getBoolean("recommends_in_overflow", false)

    fun mergeInOverflow() = preferenceStore.getBoolean("merge_in_overflow", true)

    fun previewsRowCount() = preferenceStore.getInt("pref_previews_row_count", 4)

    fun useNewSourceNavigation() = preferenceStore.getBoolean("use_new_source_navigation", true)

    fun bottomBarLabels() = preferenceStore.getBoolean("pref_show_bottom_bar_labels", true)

    fun showNavUpdates() = preferenceStore.getBoolean("pref_show_updates_button", true)

    fun showNavHistory() = preferenceStore.getBoolean("pref_show_history_button", true)

    // SY <--

    companion object {
        fun dateFormat(format: String): DateTimeFormatter = when (format) {
            "" -> DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
            else -> DateTimeFormatter.ofPattern(format, Locale.getDefault())
        }
    }
}

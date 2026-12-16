package eu.kanade.tachiyomi.ui.base.vr

import android.content.Context
import android.content.res.Configuration
import eu.kanade.domain.ui.UiPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

// KMK -->
/**
 * VR (side-by-side) is for landscape only: holding the phone in landscape shows the VR layout, holding it in
 * portrait shows the normal layout. The "VR mode" preference only switches this landscape behaviour on or off.
 */
object VrState {
    fun isActive(context: Context): Boolean =
        Injekt.get<UiPreferences>().vrMode().get() &&
            context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
}

/** True while the VR settings screen is open: the frame of each eye is outlined to match the goggles. */
object VrGuide {
    val on = MutableStateFlow(false)
}
// KMK <--

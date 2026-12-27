package eu.kanade.tachiyomi.ui.base.vr

import android.content.Context
import android.content.res.Configuration
import eu.kanade.domain.ui.UiPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

// KMK -->
/**
 * VR (side-by-side) is for landscape: holding the phone in landscape shows the VR layout, holding it in
 * portrait shows the normal layout. Once the app is in VR landscape it stays landscape (the screen is locked to
 * landscape) even when the phone is held upright, until "VR mode" is switched off in the Elenaku menu.
 */
object VrState {
    /** True while VR is on and the app has been in landscape; every screen then stays in landscape. */
    @Volatile
    var landscapeLock = false
        private set

    /** The app was opened from scratch: it is locked to landscape only if it is opened in landscape. */
    fun start(context: Context) {
        landscapeLock = Injekt.get<UiPreferences>().vrMode().get() &&
            context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    }

    fun isActive(context: Context): Boolean {
        if (!Injekt.get<UiPreferences>().vrMode().get()) {
            landscapeLock = false
            return false
        }
        if (context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            landscapeLock = true
        }
        return landscapeLock
    }
}

/** True while the VR settings screen is open: the frame of each eye is outlined to match the goggles. */
object VrGuide {
    val on = MutableStateFlow(false)
}
// KMK <--

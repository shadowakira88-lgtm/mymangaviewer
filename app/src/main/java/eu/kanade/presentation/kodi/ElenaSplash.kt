package eu.kanade.presentation.kodi

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// KMK -->
/**
 * Start-up screen drawn inside the app window, so that in VR it is shown side by side for both eyes.
 * It stays for at least [MIN_MS] and until the app is [isReady] (at most [MAX_MS]), then fades out.
 */
@Composable
fun ElenaSplashOverlay(isReady: () -> Boolean) {
    var show by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        val start = System.currentTimeMillis()
        delay(MIN_MS)
        while (!isReady() && System.currentTimeMillis() - start < MAX_MS) delay(50)
        show = false
    }
    AnimatedVisibility(
        visible = show,
        enter = EnterTransition.None,
        exit = fadeOut(tween(300)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1C203D))
                .pointerInput(Unit) { detectTapGestures { } },
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(eu.kanade.tachiyomi.R.drawable.elena_logo),
                    contentDescription = null,
                    modifier = Modifier.size(120.dp),
                )
                Text(
                    text = "ElenaManga",
                    color = Color.White,
                    fontSize = 20.sp,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
    }
}

private const val MIN_MS = 1200L
private const val MAX_MS = 5000L
// KMK <--

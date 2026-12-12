package tp.destroy.neo.cevab.ui

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/**
 * Navigation de l'app : accueil ⇄ écran réponse.
 * L'état (réponse choisie, fin de l'attente) survit à la rotation et au redimensionnement de la fenêtre.
 */
@Composable
fun CevabiApp() {
    var selected by rememberSaveable { mutableStateOf<Answer?>(null) }
    var deadline by rememberSaveable { mutableLongStateOf(0L) }

    AnimatedContent(
        targetState = selected,
        transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.96f)) togetherWith fadeOut() },
        label = "screen",
    ) { answer ->
        if (answer == null) {
            HomeScreen(onPick = { picked ->
                deadline = SystemClock.elapsedRealtime() + WAIT_SECONDS * 1000L
                selected = picked
            })
        } else {
            AnswerScreen(answer = answer, deadline = deadline, onBack = { selected = null })
        }
    }
}

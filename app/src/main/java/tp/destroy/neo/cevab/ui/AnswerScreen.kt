package tp.destroy.neo.cevab.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import tp.destroy.neo.cevab.R
import tp.destroy.neo.cevab.ui.theme.CevabiTheme
import tp.destroy.neo.cevab.ui.theme.Poppins

/**
 * Écran réponse plein écran à la couleur de la lettre.
 * Le retour est bloqué tant que le compte à rebours n'est pas fini ; ensuite « Dönmek » apparaît.
 * [deadline] est un instant SystemClock.elapsedRealtime() : la rotation ne remet pas le compteur à zéro.
 */
@Composable
fun AnswerScreen(
    answer: Answer,
    deadline: Long,
    onBack: () -> Unit,
    totalMillis: Long = WAIT_SECONDS * 1000L,
) {
    val time = LocalTimeSource.current
    val clock = remember { mutableLongStateOf(time.now()) }
    LaunchedEffect(deadline, time) {
        while (clock.longValue < deadline) {
            withFrameMillis { clock.longValue = time.now() }
        }
    }
    val remainingMillis by remember(deadline) {
        derivedStateOf { (deadline - clock.longValue).coerceIn(0L, totalMillis) }
    }
    val remainingSeconds by remember(deadline) {
        derivedStateOf { ((remainingMillis + 999L) / 1000L).toInt() }
    }
    val done by remember(deadline) { derivedStateOf { remainingMillis == 0L } }
    val progress: () -> Float = { remainingMillis.toFloat() / totalMillis }

    // Retour système (geste ou bouton) : un seul gestionnaire, toujours actif sur cet écran.
    // Pendant l'attente il ne fait rien ; ensuite il ramène au choix. (Deux BackHandler qui
    // s'activent/désactivent l'un l'autre ne basculaient pas : le retour aurait pu fermer l'app.)
    BackHandler {
        if (done) onBack()
    }

    HideSystemBars(darkIcons = answer.hasDarkContent)
    KeepScreenOn(active = !done)

    // Une vibration courte à la fin, une seule fois (pas à chaque rotation).
    val haptic = LocalHapticFeedback.current
    var buzzed by rememberSaveable(deadline) { mutableStateOf(false) }
    LaunchedEffect(done) {
        if (done && !buzzed) {
            buzzed = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val chipText = if (done) stringResource(R.string.done_chip) else stringResource(R.string.seconds_short, remainingSeconds)
    val statusText = if (done) {
        stringResource(R.string.time_is_up)
    } else {
        pluralStringResource(R.plurals.wait_seconds, remainingSeconds, remainingSeconds)
    }

    Surface(color = answer.color, contentColor = answer.onColor, modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
            val landscape = maxWidth > maxHeight
            val large = (if (maxWidth < maxHeight) maxWidth else maxHeight) >= 600.dp
            if (landscape) {
                val vPad = if (large) 64.dp else 24.dp
                // L'anneau laisse au moins ~45 % de la largeur au texte, pour que le statut tienne sur une ligne.
                val ring = (maxHeight - vPad * 2).coerceAtMost(maxWidth * 0.42f)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = if (large) 96.dp else 48.dp, vertical = vPad),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (large) 80.dp else 40.dp),
                ) {
                    CountdownRing(answer, progress, Modifier.size(ring))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(if (large) 24.dp else 16.dp),
                    ) {
                        StatusChip(
                            text = stringResource(R.string.answer_label) + " · " + chipText,
                            answer = answer,
                            textSize = if (large) 16.sp else 15.sp,
                        )
                        StatusText(statusText, if (large) 44.sp else 28.sp)
                        BottomAction(done, answer, large, onBack, fill = false)
                    }
                }
            } else {
                val pad = if (large) 64.dp else 24.dp
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = pad, end = pad, top = if (large) 48.dp else 24.dp, bottom = if (large) 48.dp else 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.answer_label),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = if (large) 18.sp else 15.sp,
                        )
                        StatusChip(chipText, answer, textSize = if (large) 18.sp else 15.sp)
                    }
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        BoxWithConstraints(contentAlignment = Alignment.Center) {
                            val side = (if (maxWidth < maxHeight) maxWidth else maxHeight) * 0.92f
                            CountdownRing(answer, progress, Modifier.size(side))
                        }
                    }
                    StatusText(statusText, if (large) 32.sp else 20.sp)
                    Spacer(Modifier.height(24.dp))
                    BottomAction(done, answer, large, onBack, fill = !large)
                }
            }
        }
    }
}

@Composable
private fun StatusText(text: String, size: androidx.compose.ui.unit.TextUnit) {
    Text(
        text = text,
        fontFamily = Poppins,
        fontWeight = FontWeight.Bold,
        fontSize = size,
        lineHeight = size * 1.25f,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/** Bouton « Dönmek » quand le temps est écoulé, sinon la mention « retour verrouillé » (même hauteur). */
@Composable
private fun BottomAction(done: Boolean, answer: Answer, large: Boolean, onBack: () -> Unit, fill: Boolean) {
    val height = if (large) 64.dp else 56.dp
    Box(
        modifier = if (fill) Modifier.fillMaxWidth().height(height) else Modifier.height(height),
        contentAlignment = if (fill) Alignment.Center else Alignment.CenterStart,
    ) {
        if (done) {
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = answer.onColor,
                    contentColor = answer.buttonContent,
                ),
                modifier = (if (fill) Modifier.fillMaxWidth() else Modifier.widthIn(min = 320.dp)).height(height),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_back),
                    contentDescription = null,
                    modifier = Modifier.size(if (large) 22.dp else 20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.back),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (large) 20.sp else 18.sp,
                )
            }
        } else {
            IconNote(
                iconRes = R.drawable.ic_lock,
                text = stringResource(R.string.locked_note),
                color = answer.onColor.copy(alpha = 0.85f),
                textSize = 14.sp,
            )
        }
    }
}

/** Masque les barres système pendant l'écran réponse (elles reviennent d'un balayage), puis les rétablit. */
@Composable
private fun HideSystemBars(darkIcons: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, darkIcons) {
        val window = view.context.findActivity()?.window ?: return@DisposableEffect onDispose { }
        val controller = WindowCompat.getInsetsController(window, view)
        val previousStatus = controller.isAppearanceLightStatusBars
        val previousNav = controller.isAppearanceLightNavigationBars
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.isAppearanceLightStatusBars = darkIcons
        controller.isAppearanceLightNavigationBars = darkIcons
        controller.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            controller.show(WindowInsetsCompat.Type.systemBars())
            controller.isAppearanceLightStatusBars = previousStatus
            controller.isAppearanceLightNavigationBars = previousNav
        }
    }
}

/** Garde l'écran allumé pendant le compte à rebours. */
@Composable
private fun KeepScreenOn(active: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, active) {
        view.keepScreenOn = active
        onDispose { view.keepScreenOn = false }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Preview(name = "Téléphone", widthDp = 390, heightDp = 844)
@Preview(name = "Téléphone paysage", widthDp = 844, heightDp = 390)
@Preview(name = "Tablette", widthDp = 1280, heightDp = 800)
@Composable
private fun AnswerPreview() {
    CevabiTheme {
        AnswerScreen(answer = Answer.B, deadline = SystemClock.elapsedRealtime() + 18_000L, onBack = {})
    }
}

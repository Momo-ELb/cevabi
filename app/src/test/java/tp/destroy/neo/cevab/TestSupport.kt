package tp.destroy.neo.cevab

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.test.ext.junit.rules.ActivityScenarioRule
import tp.destroy.neo.cevab.ui.CevabiApp
import tp.destroy.neo.cevab.ui.LocalTimeSource
import tp.destroy.neo.cevab.ui.TimeSource
import tp.destroy.neo.cevab.ui.theme.CevabiTheme

typealias CevabiRule = AndroidComposeTestRule<ActivityScenarioRule<ComponentActivity>, ComponentActivity>

/** Horloge de test : le temps n'avance que quand le test le décide. */
class FakeTimeSource(var nowMillis: Long = 1_000_000L) : TimeSource {
    override fun now(): Long = nowMillis
}

/** Affiche l'app complète (thème + navigation) avec l'horloge de test. */
fun ComposeContentTestRule.showApp(time: TimeSource) {
    setContent {
        CompositionLocalProvider(LocalTimeSource provides time) {
            CevabiTheme { CevabiApp() }
        }
    }
}

/**
 * Le compte à rebours lit l'horloge à chaque image : il n'est jamais « au repos ».
 * Les tests pilotent donc eux-mêmes l'horloge de Compose (autoAdvance = false).
 */
fun CevabiRule.start(time: FakeTimeSource) {
    mainClock.autoAdvance = false
    showApp(time)
    settle()
}

/** Laisse passer les animations (transition d'écran, tuile enfoncée). */
fun CevabiRule.settle(millis: Long = 1_000L) = mainClock.advanceTimeBy(millis)

/** Fait avancer le temps réel simulé, puis quelques images pour que l'écran se mette à jour. */
fun CevabiRule.elapse(time: FakeTimeSource, seconds: Int) {
    time.nowMillis += seconds * 1_000L
    mainClock.advanceTimeBy(100L)
}

/** Geste ou bouton « retour » du système. */
fun CevabiRule.pressSystemBack() {
    runOnUiThread {
        activity.onBackPressedDispatcher.onBackPressed()
        // L'état modifié hors d'un clic Compose doit être signalé avant la prochaine image.
        Snapshot.sendApplyNotifications()
    }
    waitForIdle()
    settle()
}

val CevabiRule.isFinishing: Boolean get() = activity.isFinishing

/** Nombre de lignes affichées par un texte (pour détecter un retour à la ligne indésirable). */
fun SemanticsNodeInteraction.lineCount(): Int {
    val results = mutableListOf<TextLayoutResult>()
    fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
    return results.firstOrNull()?.lineCount ?: 0
}

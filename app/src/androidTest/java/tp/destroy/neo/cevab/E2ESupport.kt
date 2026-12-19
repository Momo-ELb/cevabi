package tp.destroy.neo.cevab

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import android.os.SystemClock
import androidx.annotation.RequiresApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.DpRect
import androidx.test.platform.app.InstrumentationRegistry

/**
 * Attente en temps réel qui pompe les images de Compose. Le compte à rebours lit l'horloge à chaque image :
 * Compose n'est jamais « au repos » et le `waitUntil` standard expire (ComposeNotIdleException). Les tests
 * pilotent donc l'horloge de Compose (`mainClock.autoAdvance = false`) et avancent d'une image à chaque tour,
 * pendant que le vrai temps (SystemClock) s'écoule.
 */
fun ComposeTestRule.waitFor(timeoutMillis: Long, description: String, condition: () -> Boolean) {
    val start = SystemClock.uptimeMillis()
    while (!condition()) {
        mainClock.advanceTimeByFrame()
        Thread.sleep(40L)
        if (SystemClock.uptimeMillis() - start > timeoutMillis) {
            throw AssertionError("Délai de $timeoutMillis ms dépassé : $description")
        }
    }
}

/** Laisse passer les animations (transition d'écran, tuile enfoncée) sur l'horloge pilotée. */
fun ComposeTestRule.settle(millis: Long = 1_000L) = mainClock.advanceTimeBy(millis)

/** Vrai si au moins un nœud affiche [text] en ce moment (sans échouer quand l'écran se recrée). */
fun ComposeTestRule.hasText(text: String): Boolean =
    onAllNodesWithText(text).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()

fun ComposeTestRule.rootBounds(): DpRect = onRoot().getUnclippedBoundsInRoot()

/** Vrai si la fenêtre est plus large que haute ; faux (sans échouer) tant que l'activité se recrée. */
fun ComposeTestRule.isLandscape(): Boolean = try {
    rootBounds().let { (it.right - it.left) > (it.bottom - it.top) }
} catch (e: Throwable) {
    false
}

fun ComposeTestRule.isPortrait(): Boolean = try {
    rootBounds().let { (it.bottom - it.top) > (it.right - it.left) }
} catch (e: Throwable) {
    false
}

/** Langue par application (Android 13+), comme depuis Réglages › Langues de l'application. */
object AppLocales {
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun set(context: Context, tag: String) {
        context.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags(tag)
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun reset(context: Context) {
        context.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.getEmptyLocaleList()
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
    }
}

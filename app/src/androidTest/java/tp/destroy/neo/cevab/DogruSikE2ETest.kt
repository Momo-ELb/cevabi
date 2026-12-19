package tp.destroy.neo.cevab

import android.content.pm.ActivityInfo
import android.os.Build
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import tp.destroy.neo.cevab.ui.WAIT_SECONDS

/**
 * Parcours de bout en bout sur un vrai appareil ou émulateur : vraie activité, vraie horloge (les 30 s
 * sont réellement attendues) et langue de l'appareil (les textes attendus sont lus dans les ressources).
 * L'horloge de Compose est pilotée par le test (voir [waitFor]) : le compte à rebours, qui lit l'heure à
 * chaque image, empêcherait sinon Compose d'être « au repos ».
 * Lancé par `.github/workflows/e2e.yml` (`./gradlew connectedDebugAndroidTest`).
 */
@RunWith(AndroidJUnit4::class)
class DogruSikE2ETest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Before
    fun driveComposeClock() {
        rule.mainClock.autoAdvance = false
        rule.settle()
    }

    private fun str(id: Int, vararg args: Any): String = rule.activity.getString(id, *args)
    private fun plural(id: Int, n: Int): String = rule.activity.resources.getQuantityString(id, n, n)
    private fun answer(letter: String) = str(R.string.answer_content_description, letter)

    private fun pick(letter: String) {
        rule.onNodeWithContentDescription(answer(letter)).performClick()
        rule.settle()
    }

    private fun pressBack() {
        Espresso.pressBack()
        rule.settle()
    }

    private fun setOrientation(orientation: Int) {
        rule.activityRule.scenario.onActivity { it.requestedOrientation = orientation }
        rule.settle()
    }

    @Test
    fun home_showsFourAnswersAndWaitTime() {
        rule.onNodeWithText(str(R.string.choose_answer)).assertIsDisplayed()
        rule.onNodeWithText(plural(R.plurals.wait_duration, WAIT_SECONDS)).assertIsDisplayed()
        listOf("A", "B", "C", "D").forEach { letter ->
            rule.onNodeWithContentDescription(answer(letter)).assertIsDisplayed().assertHasClickAction()
        }
    }

    @Test
    fun fullFlow_pickWaitThirtySecondsAndComeBack() {
        pick("B")
        rule.onNodeWithContentDescription(answer("B")).assertIsDisplayed()
        rule.onNodeWithText(str(R.string.locked_note)).assertIsDisplayed()
        rule.onNodeWithText(str(R.string.back)).assertDoesNotExist()
        rule.onNodeWithText(str(R.string.choose_answer)).assertDoesNotExist()

        // Le retour système ne fait rien pendant l'attente.
        pressBack()
        rule.onNodeWithContentDescription(answer("B")).assertIsDisplayed()
        assertFalse("l'app ne doit pas se fermer pendant l'attente", rule.activity.isFinishing)

        // Le compte à rebours tourne vraiment : « 30 s » disparaît en moins de 3 s.
        rule.waitFor(3_000L, "le compte à rebours démarre") { !rule.hasText(plural(R.plurals.wait_seconds, WAIT_SECONDS)) }

        // Fin de l'attente (30 s réelles) : « Temps écoulé » et le bouton de retour.
        rule.waitFor((WAIT_SECONDS + 5) * 1_000L, "fin du compte à rebours") { rule.hasText(str(R.string.time_is_up)) }
        rule.onNodeWithText(str(R.string.done_chip)).assertIsDisplayed()
        rule.onNodeWithText(str(R.string.locked_note)).assertDoesNotExist()
        rule.onNodeWithText(str(R.string.back)).assertIsDisplayed().performClick()
        rule.settle()

        rule.onNodeWithText(str(R.string.choose_answer)).assertIsDisplayed()
        rule.onNodeWithContentDescription(answer("A")).assertIsDisplayed()
    }

    @Test
    fun systemBack_afterTheWait_returnsToTheChoice() {
        pick("D")
        rule.waitFor((WAIT_SECONDS + 5) * 1_000L, "fin du compte à rebours") { rule.hasText(str(R.string.time_is_up)) }
        pressBack()
        rule.onNodeWithText(str(R.string.choose_answer)).assertIsDisplayed()
        assertFalse(rule.activity.isFinishing)
    }

    @Test
    fun rotation_keepsTheCountdownRunning() {
        pick("C")
        rule.onNodeWithContentDescription(answer("C")).assertIsDisplayed()

        setOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
        rule.waitFor(10_000L, "fenêtre en paysage") { rule.isLandscape() }
        // Toujours l'écran réponse, toujours bloqué : le compteur n'est pas reparti de zéro.
        rule.onNodeWithContentDescription(answer("C")).assertIsDisplayed()
        rule.onNodeWithText(str(R.string.locked_note)).assertIsDisplayed()
        rule.onNodeWithText(str(R.string.choose_answer)).assertDoesNotExist()

        setOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
        rule.waitFor(10_000L, "fenêtre en portrait") { rule.isPortrait() }
        rule.onNodeWithContentDescription(answer("C")).assertIsDisplayed()
        setOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)
    }

    @Test
    fun arabic_perAppLanguage_switchesTextsAndMirrorsTheGrid() {
        // Langue par application : Android 13+. En dessous, rien à tester ici (LocaleTest couvre les textes).
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val a0 = rule.onNodeWithContentDescription(answer("A")).getUnclippedBoundsInRoot()
        val b0 = rule.onNodeWithContentDescription(answer("B")).getUnclippedBoundsInRoot()
        assertTrue("de gauche à droite avant le changement de langue", a0.right <= b0.left)

        val appContext = rule.activity.applicationContext
        AppLocales.set(appContext, "ar")
        try {
            // L'activité est recréée en arabe : titre arabe, grille en miroir (A à droite de B).
            rule.waitFor(10_000L, "titre en arabe") { rule.hasText("اختر الإجابة") }
            val a = rule.onNodeWithContentDescription("الإجابة A").getUnclippedBoundsInRoot()
            val b = rule.onNodeWithContentDescription("الإجابة B").getUnclippedBoundsInRoot()
            assertTrue("A ($a) à droite de B ($b) en arabe", a.left >= b.right)
            rule.onNodeWithText("رجوع").assertDoesNotExist()
        } finally {
            AppLocales.reset(appContext)
        }
    }
}

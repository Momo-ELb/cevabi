package tp.destroy.neo.cevab

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.runtime.CompositionLocalProvider
import androidx.activity.ComponentActivity
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import tp.destroy.neo.cevab.ui.CevabiApp
import tp.destroy.neo.cevab.ui.LocalTimeSource
import tp.destroy.neo.cevab.ui.theme.CevabiTheme

/**
 * Parcours complet de l'app, en turc (langue par défaut), sur un téléphone en portrait :
 * choix d'une lettre, compte à rebours de 30 s, retour bloqué, puis retour au choix.
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "tr-w411dp-h891dp-port-xxhdpi")
class CevabiFlowTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val time = FakeTimeSource()

    private fun pick(letter: String) {
        rule.onNodeWithContentDescription("Cevap $letter").performClick()
        rule.settle()
    }

    @Test
    fun home_showsTitleWaitTimeAndFourAnswers() {
        rule.start(time)
        rule.onNodeWithText("Cevabı seçiniz").assertIsDisplayed()
        rule.onNodeWithText("Bekleme süresi: 30 saniye").assertIsDisplayed()
        listOf("A", "B", "C", "D").forEach { letter ->
            rule.onNodeWithContentDescription("Cevap $letter").assertIsDisplayed().assertHasClickAction()
        }
    }

    @Test
    fun pickingALetter_showsItFullScreenWithA30SecondCountdown() {
        rule.start(time)
        pick("B")

        rule.onNodeWithContentDescription("Cevap B").assertIsDisplayed()
        rule.onNodeWithText("30 sn").assertIsDisplayed()
        rule.onNodeWithText("30 saniye bekleyin").assertIsDisplayed()
        rule.onNodeWithText("Süre bitene kadar geri dönülemez").assertIsDisplayed()
        rule.onNodeWithText("Dönmek").assertDoesNotExist()
        // Les autres tuiles ont disparu : on est bien sur l'écran réponse.
        rule.onNodeWithContentDescription("Cevap A").assertDoesNotExist()
        rule.onNodeWithText("Cevabı seçiniz").assertDoesNotExist()
    }

    @Test
    fun countdown_ticksEverySecond() {
        rule.start(time)
        pick("C")

        rule.elapse(time, 1)
        rule.onNodeWithText("29 sn").assertIsDisplayed()
        rule.elapse(time, 11)
        rule.onNodeWithText("18 sn").assertIsDisplayed()
        rule.onNodeWithText("18 saniye bekleyin").assertIsDisplayed()
        rule.elapse(time, 17)
        rule.onNodeWithText("1 saniye bekleyin").assertIsDisplayed()
    }

    @Test
    fun systemBack_isIgnoredDuringTheCountdown() {
        rule.start(time)
        pick("A")
        rule.elapse(time, 10)

        rule.pressSystemBack()

        rule.onNodeWithText("20 saniye bekleyin").assertIsDisplayed()
        rule.onNodeWithText("Cevabı seçiniz").assertDoesNotExist()
        assertFalse("L'activité ne doit pas se fermer pendant l'attente", rule.isFinishing)
    }

    @Test
    fun afterThirtySeconds_timeIsUpAndBackButtonAppears() {
        rule.start(time)
        pick("D")
        rule.elapse(time, 30)

        rule.onNodeWithText("Süre doldu").assertIsDisplayed()
        rule.onNodeWithText("Bitti").assertIsDisplayed()
        rule.onNodeWithText("Dönmek").assertIsDisplayed().assertHasClickAction()
        rule.onNodeWithText("Süre bitene kadar geri dönülemez").assertDoesNotExist()
    }

    @Test
    fun backButton_returnsToTheChoice() {
        rule.start(time)
        pick("B")
        rule.elapse(time, 30)

        rule.onNodeWithText("Dönmek").performClick()
        rule.settle()

        rule.onNodeWithText("Cevabı seçiniz").assertIsDisplayed()
        rule.onNodeWithContentDescription("Cevap D").assertIsDisplayed()
    }

    @Test
    fun systemBack_afterTheCountdown_returnsToTheChoice() {
        rule.start(time)
        pick("C")
        rule.elapse(time, 31)

        rule.pressSystemBack()

        rule.onNodeWithText("Cevabı seçiniz").assertIsDisplayed()
        assertFalse(rule.isFinishing)
    }

    @Test
    fun newPick_restartsAFullCountdown() {
        rule.start(time)
        pick("A")
        rule.elapse(time, 30)
        rule.onNodeWithText("Dönmek").performClick()
        rule.settle()

        pick("D")
        rule.onNodeWithText("30 sn").assertIsDisplayed()
        rule.onNodeWithContentDescription("Cevap D").assertIsDisplayed()
    }

    @Test
    fun countdown_survivesRotationAndProcessRecreation() {
        val restoration = StateRestorationTester(rule)
        rule.mainClock.autoAdvance = false
        restoration.setContent {
            CompositionLocalProvider(LocalTimeSource provides time) {
                CevabiTheme { CevabiApp() }
            }
        }
        rule.settle()
        pick("A")
        rule.elapse(time, 5)
        rule.onNodeWithText("25 sn").assertIsDisplayed()

        restoration.emulateSavedInstanceStateRestore()
        rule.settle(200L)

        // Même lettre, même temps restant : le compteur n'est pas reparti à 30.
        rule.onNodeWithContentDescription("Cevap A").assertIsDisplayed()
        rule.onNodeWithText("25 sn").assertIsDisplayed()
        rule.elapse(time, 25)
        rule.onNodeWithText("Süre doldu").assertIsDisplayed()
    }
}

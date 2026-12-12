package tp.destroy.neo.cevab

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Les textes suivent la langue du téléphone (turc par défaut, anglais, français, néerlandais). */
@RunWith(AndroidJUnit4::class)
class LocaleTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val time = FakeTimeSource()

    private fun checkFlow(title: String, answerA: String, waiting: String, timeUp: String, back: String) {
        rule.start(time)
        rule.onNodeWithText(title).assertIsDisplayed()
        rule.onNodeWithContentDescription(answerA).performClick()
        rule.settle()
        rule.onNodeWithText(waiting).assertIsDisplayed()
        rule.elapse(time, 30)
        rule.onNodeWithText(timeUp).assertIsDisplayed()
        rule.onNodeWithText(back).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "fr-w411dp-h891dp-port-xxhdpi")
    fun french() = checkFlow("Choisissez la réponse", "Réponse A", "Patientez 30 secondes", "Temps écoulé", "Retour")

    @Test
    @Config(qualifiers = "en-w411dp-h891dp-port-xxhdpi")
    fun english() = checkFlow("Choose the answer", "Answer A", "Wait 30 seconds", "Time is up", "Back")

    @Test
    @Config(qualifiers = "nl-w411dp-h891dp-port-xxhdpi")
    fun dutch() = checkFlow("Kies het antwoord", "Antwoord A", "Wacht 30 seconden", "De tijd is om", "Terug")

    @Test
    @Config(qualifiers = "de-w411dp-h891dp-port-xxhdpi")
    fun otherLanguage_fallsBackToTurkish() =
        checkFlow("Cevabı seçiniz", "Cevap A", "30 saniye bekleyin", "Süre doldu", "Dönmek")
}

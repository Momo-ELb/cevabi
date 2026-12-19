package tp.destroy.neo.cevab

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.util.Locale

/**
 * Les textes suivent la langue du téléphone : turc par défaut, puis anglais, français, néerlandais,
 * espagnol, italien, russe et arabe (de droite à gauche).
 */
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
    @Config(qualifiers = "es-w411dp-h891dp-port-xxhdpi")
    fun spanish() = checkFlow("Elige la respuesta", "Respuesta A", "Espera 30 segundos", "Se acabó el tiempo", "Volver")

    @Test
    @Config(qualifiers = "it-w411dp-h891dp-port-xxhdpi")
    fun italian() = checkFlow("Scegli la risposta", "Risposta A", "Aspetta 30 secondi", "Tempo scaduto", "Indietro")

    @Test
    @Config(qualifiers = "ru-w411dp-h891dp-port-xxhdpi")
    fun russian() = checkFlow("Выберите ответ", "Ответ A", "Подождите 30 секунд", "Время вышло", "Назад")

    @Test
    @Config(qualifiers = "ar-w411dp-h891dp-port-xxhdpi")
    fun arabic() {
        // « 30 » s'écrit en chiffres arabes orientaux (٣٠) selon la plateforme : on lit la chaîne formatée.
        val waiting = rule.activity.resources.getQuantityString(R.plurals.wait_seconds, 30, 30)
        checkFlow("اختر الإجابة", "الإجابة A", waiting, "انتهى الوقت", "رجوع")
    }

    @Test
    @Config(qualifiers = "ar-w411dp-h891dp-port-xxhdpi")
    fun arabic_layoutIsRightToLeft() {
        rule.start(time)
        assertEquals("ar", Locale.getDefault().language)
        // En écriture de droite à gauche, la grille 2 × 2 commence à droite : A est à droite de B, C à droite de D.
        val a = rule.onNodeWithContentDescription("الإجابة A").getUnclippedBoundsInRoot()
        val b = rule.onNodeWithContentDescription("الإجابة B").getUnclippedBoundsInRoot()
        val c = rule.onNodeWithContentDescription("الإجابة C").getUnclippedBoundsInRoot()
        val d = rule.onNodeWithContentDescription("الإجابة D").getUnclippedBoundsInRoot()
        assertTrue("A ($a) doit être à droite de B ($b)", a.left >= b.right)
        assertTrue("C ($c) doit être à droite de D ($d)", c.left >= d.right)
        assertTrue("A et C dans la même colonne", kotlin.math.abs((a.left - c.left).value) < 0.5f)
    }

    @Test
    @Config(qualifiers = "ar-w891dp-h411dp-land-xxhdpi")
    fun arabic_landscapeRowRunsRightToLeft() {
        rule.start(time)
        val a = rule.onNodeWithContentDescription("الإجابة A").getUnclippedBoundsInRoot()
        val b = rule.onNodeWithContentDescription("الإجابة B").getUnclippedBoundsInRoot()
        val c = rule.onNodeWithContentDescription("الإجابة C").getUnclippedBoundsInRoot()
        val d = rule.onNodeWithContentDescription("الإجابة D").getUnclippedBoundsInRoot()
        assertTrue("ordre D C B A de gauche à droite", d.right <= c.left && c.right <= b.left && b.right <= a.left)
    }

    @Test
    @Config(qualifiers = "de-w411dp-h891dp-port-xxhdpi")
    fun otherLanguage_fallsBackToTurkish() =
        checkFlow("Cevabı seçiniz", "Cevap A", "30 saniye bekleyin", "Süre doldu", "Dönmek")
}

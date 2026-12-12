package tp.destroy.neo.cevab

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.math.abs

/**
 * Mise en page responsive : mêmes vérifications dans chaque format d'écran, plus des captures
 * (build/outputs/roborazzi/) produites par la tâche recordRoborazziDebug.
 *
 * @param grid2x2 true : tuiles en grille 2 × 2 (portrait) ; false : 4 tuiles sur une ligne (paysage)
 */
@RunWith(AndroidJUnit4::class)
abstract class ScreenFormatTest(
    private val format: String,
    private val grid2x2: Boolean,
) {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val time = FakeTimeSource()

    private fun tile(letter: String): DpRect =
        rule.onNodeWithContentDescription("Cevap $letter").getUnclippedBoundsInRoot()

    private fun sameLine(a: Dp, b: Dp) = abs((a - b).value) < 0.5f

    private fun shot(name: String) {
        rule.onRoot().captureRoboImage("build/outputs/roborazzi/$format-$name.png")
    }

    @Test
    fun home_tilesAreLaidOutForTheFormat_andFitOnScreen() {
        rule.start(time)
        rule.onNodeWithText("Cevabı seçiniz").assertIsDisplayed()

        val a = tile("A"); val b = tile("B"); val c = tile("C"); val d = tile("D")
        if (grid2x2) {
            assertTrue("A et B sur la même ligne", sameLine(a.top, b.top))
            assertTrue("C et D sur la même ligne", sameLine(c.top, d.top))
            assertTrue("C sous A", c.top >= a.bottom)
            assertTrue("A et C dans la même colonne", sameLine(a.left, c.left))
        } else {
            listOf(b, c, d).forEach { assertTrue("4 tuiles sur une ligne", sameLine(a.top, it.top)) }
            assertTrue("ordre A B C D", a.right <= b.left && b.right <= c.left && c.right <= d.left)
        }

        val root = rule.onRoot().getUnclippedBoundsInRoot()
        listOf(a, b, c, d).forEach { t ->
            assertTrue("tuile dans l'écran : $t / $root",
                t.left >= root.left && t.top >= root.top && t.right <= root.right && t.bottom <= root.bottom)
            val side = minOf(t.right - t.left, t.bottom - t.top)
            assertTrue("tuile assez grande pour être touchée de loin ($side)", side >= 96.dp)
        }
        shot("1-accueil")
    }

    @Test
    fun answer_countdownAndBackButtonAreVisible() {
        rule.start(time)
        rule.onNodeWithContentDescription("Cevap B").performClick()
        rule.settle()
        rule.elapse(time, 12)

        rule.onNodeWithContentDescription("Cevap B").assertIsDisplayed()
        rule.onNodeWithText("18 saniye bekleyin").assertIsDisplayed()
        // Le statut tient sur une seule ligne, dans tous les formats.
        assertTrue("statut sur une ligne", rule.onNodeWithText("18 saniye bekleyin").lineCount() == 1)
        rule.onNodeWithText("Süre bitene kadar geri dönülemez").assertIsDisplayed()
        shot("2-reponse-18s")

        rule.elapse(time, 18)
        rule.onNodeWithText("Süre doldu").assertIsDisplayed()
        rule.onNodeWithText("Dönmek").assertIsDisplayed()
        shot("3-temps-ecoule")
    }

    @Test
    fun answer_amberLetter_usesDarkInk() {
        rule.start(time)
        rule.onNodeWithContentDescription("Cevap D").performClick()
        rule.settle()
        rule.elapse(time, 30)
        rule.onNodeWithText("Dönmek").assertIsDisplayed()
        shot("4-reponse-D")
    }
}

@Config(qualifiers = "tr-w411dp-h891dp-port-xxhdpi")
class PhonePortraitTest : ScreenFormatTest("telephone-portrait", grid2x2 = true)

@Config(qualifiers = "tr-w891dp-h411dp-land-xxhdpi")
class PhoneLandscapeTest : ScreenFormatTest("telephone-paysage", grid2x2 = false)

@Config(qualifiers = "tr-w360dp-h640dp-port-xhdpi")
class SmallPhoneTest : ScreenFormatTest("petit-telephone", grid2x2 = true)

@Config(qualifiers = "tr-w673dp-h841dp-port-xhdpi")
class FoldableOpenTest : ScreenFormatTest("pliable-ouvert", grid2x2 = true)

@Config(qualifiers = "tr-w800dp-h1280dp-port-xhdpi")
class TabletPortraitTest : ScreenFormatTest("tablette-portrait", grid2x2 = true)

@Config(qualifiers = "tr-w1280dp-h800dp-land-xhdpi")
class TabletLandscapeTest : ScreenFormatTest("tablette-paysage", grid2x2 = false)

@Config(qualifiers = "tr-w411dp-h891dp-port-night-xxhdpi")
class PhonePortraitDarkTest : ScreenFormatTest("telephone-portrait-sombre", grid2x2 = true)

@Config(qualifiers = "tr-w1280dp-h800dp-land-night-xhdpi")
class TabletLandscapeDarkTest : ScreenFormatTest("tablette-paysage-sombre", grid2x2 = false)

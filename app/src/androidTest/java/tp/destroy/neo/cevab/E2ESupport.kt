package tp.destroy.neo.cevab

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.annotation.RequiresApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.DpRect
import androidx.test.platform.app.InstrumentationRegistry

/** Vrai si au moins un nœud affiche [text] en ce moment (sans échouer quand l'écran se recrée). */
fun ComposeTestRule.hasText(text: String): Boolean =
    onAllNodesWithText(text).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()

fun ComposeTestRule.rootBounds(): DpRect = onRoot().getUnclippedBoundsInRoot()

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

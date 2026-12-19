package tp.destroy.neo.cevab

import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.ComponentInfo
import android.content.pm.ProviderInfo
import android.content.pm.ServiceInfo
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Garde-fous de sécurité sur le manifeste fusionné (celui que Google Play et l'analyse CodeQL voient) :
 * l'app ne demande aucune permission, n'expose qu'un lanceur, ne sauvegarde rien dans le cloud,
 * et ne déclare ni service, ni receiver, ni provider.
 */
@RunWith(AndroidJUnit4::class)
class SecurityTest {

    private val context get() = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val pm get() = context.packageManager
    private val flags = PackageManager.GET_PERMISSIONS or PackageManager.GET_ACTIVITIES or
        PackageManager.GET_SERVICES or PackageManager.GET_RECEIVERS or PackageManager.GET_PROVIDERS

    @Test
    fun noPermissionIsRequested() {
        val info = pm.getPackageInfo(context.packageName, flags)
        // androidx.core déclare une permission « signature » privée au paquet (DYNAMIC_RECEIVER_NOT_EXPORTED) :
        // elle ne donne accès à rien. Toute autre permission (Internet, stockage, caméra…) fait échouer le test.
        val requested = info.requestedPermissions.orEmpty().filterNot { it.startsWith(context.packageName + ".") }
        assertTrue("permissions demandées : $requested", requested.isEmpty())
    }

    @Test
    fun onlyTheLauncherActivityIsExported_andNothingElseIsDeclared() {
        val info = pm.getPackageInfo(context.packageName, flags)
        // Le manifeste de test ajoute les activités d'androidx (ComponentActivity des tests Compose) : on ne
        // regarde que celles de l'app.
        val activities = info.activities.orEmpty().filter { it.name.startsWith(context.packageName + ".") }
        assertEquals("une seule activité : ${activities.map { it.name }}", 1, activities.size)
        assertEquals("tp.destroy.neo.cevab.MainActivity", activities.single().name)
        assertTrue(activities.single().exported)
        // Composants apportés par les bibliothèques (androidx.startup, profileinstaller…) : aucun ne doit être
        // joignable par une autre app sans permission système. L'app elle-même n'en déclare aucun.
        val components: List<ComponentInfo> =
            info.services.orEmpty().toList() + info.receivers.orEmpty() + info.providers.orEmpty()
        assertTrue("aucun composant de l'app", components.none { it.name.startsWith(context.packageName + ".") })
        val open = components.filter { it.exported && !it.isProtected() }
        assertTrue("composants exposés sans permission : ${open.map { it.name }}", open.isEmpty())
    }

    private fun ComponentInfo.isProtected(): Boolean = when (this) {
        is ServiceInfo -> permission != null
        is ActivityInfo -> permission != null // les receivers sont des ActivityInfo
        is ProviderInfo -> readPermission != null && writePermission != null
        else -> false
    }

    @Test
    fun backupIsDisabled() {
        val app = context.applicationInfo
        assertEquals("allowBackup=false", 0, app.flags and ApplicationInfo.FLAG_ALLOW_BACKUP)
    }

    @Test
    fun rightToLeftIsSupported() {
        val app = context.applicationInfo
        assertTrue("supportsRtl", (app.flags and ApplicationInfo.FLAG_SUPPORTS_RTL) != 0)
    }
}

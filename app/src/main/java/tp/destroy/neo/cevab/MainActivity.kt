package tp.destroy.neo.cevab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import tp.destroy.neo.cevab.ui.CevabiApp
import tp.destroy.neo.cevab.ui.theme.CevabiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Obligatoire en targetSdk 35+ : l'app dessine sous les barres système et gère elle-même les marges.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            CevabiTheme {
                CevabiApp()
            }
        }
    }
}

package tp.destroy.neo.cevab.ui

import android.os.SystemClock
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Horloge monotone utilisée pour le compte à rebours (millisecondes).
 * En production : SystemClock.elapsedRealtime(), insensible aux changements d'heure.
 * Les tests fournissent une horloge qu'ils avancent eux-mêmes.
 */
fun interface TimeSource {
    fun now(): Long
}

val SystemTimeSource = TimeSource { SystemClock.elapsedRealtime() }

val LocalTimeSource = staticCompositionLocalOf { SystemTimeSource }

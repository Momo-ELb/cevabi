package tp.destroy.neo.cevab.ui

import androidx.compose.ui.graphics.Color

/** Durée d'attente avant de pouvoir revenir au choix (comportement de l'app depuis 2018). */
const val WAIT_SECONDS = 30

/**
 * Les quatre réponses et leurs couleurs (palette tirée de l'icône).
 * Chaque couple fond / lettre respecte un contraste d'au moins 4,5:1.
 *
 * @param color fond de la tuile et de l'écran réponse
 * @param onColor couleur de la lettre et des textes posés sur [color]
 * @param buttonContent couleur du texte du bouton « Dönmek » (posé sur [onColor])
 */
enum class Answer(
    val letter: String,
    val color: Color,
    val onColor: Color,
    val buttonContent: Color,
) {
    A("A", Color(0xFF3B4CCA), Color.White, Color(0xFF3B4CCA)),
    B("B", Color(0xFF13865A), Color.White, Color(0xFF13865A)),
    C("C", Color(0xFFC24A33), Color.White, Color(0xFFC24A33)),
    D("D", Color(0xFFF2B33D), Color(0xFF2A1F05), Color(0xFFF2B33D));

    /** Lettre foncée sur fond clair : barres système à icônes sombres. */
    val hasDarkContent: Boolean get() = onColor != Color.White
}

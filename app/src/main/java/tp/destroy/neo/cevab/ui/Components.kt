package tp.destroy.neo.cevab.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tp.destroy.neo.cevab.R
import tp.destroy.neo.cevab.ui.theme.Poppins

/** Style des grandes lettres : pas d'interligne parasite, la lettre est centrée optiquement. */
private fun letterStyle(size: TextUnit) = TextStyle(
    fontFamily = Poppins,
    fontWeight = FontWeight.Bold,
    fontSize = size,
    lineHeight = size,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both,
    ),
)

/** Taille de police (en sp) qui occupe [fraction] d'une dimension en dp, sans suivre l'échelle de police du système. */
@Composable
private fun Dp.fractionAsSp(fraction: Float): TextUnit =
    with(LocalDensity.current) { (this@fractionAsSp * fraction).toSp() }

/** Tuile réponse : grande lettre qui s'adapte à la taille de la tuile, léger enfoncement au toucher. */
@Composable
fun AnswerTile(
    answer: Answer,
    onClick: () -> Unit,
    corner: Dp,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.answer_content_description, answer.letter)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, label = "tileScale")

    BoxWithConstraints(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(corner))
            .background(answer.color)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = answer.onColor),
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        val side = if (maxWidth < maxHeight) maxWidth else maxHeight
        Text(
            text = answer.letter,
            color = answer.onColor,
            style = letterStyle(side.fractionAsSp(0.62f)),
            modifier = Modifier.clearAndSetSemantics { },
        )
    }
}

/** Anneau de compte à rebours avec la lettre au centre. [progress] est lu à chaque image, sans recomposer l'écran. */
@Composable
fun CountdownRing(
    answer: Answer,
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.answer_content_description, answer.letter)
    BoxWithConstraints(
        modifier = modifier.semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        val side = if (maxWidth < maxHeight) maxWidth else maxHeight
        val track = answer.onColor.copy(alpha = if (answer.hasDarkContent) 0.18f else 0.25f)
        Canvas(Modifier.size(side)) {
            val stroke = side.toPx() * 0.04f
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = track, startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset), size = arcSize, style = Stroke(width = stroke),
            )
            val p = progress().coerceIn(0f, 1f)
            if (p > 0f) {
                drawArc(
                    color = answer.onColor, startAngle = -90f, sweepAngle = 360f * p, useCenter = false,
                    topLeft = Offset(inset, inset), size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            text = answer.letter,
            color = answer.onColor,
            style = letterStyle(side.fractionAsSp(0.64f)),
            modifier = Modifier.clearAndSetSemantics { },
        )
    }
}

/** Icône de l'app (marque « Anneau ») suivie du nom. */
@Composable
fun BrandHeader(markSize: Dp, textSize: TextUnit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_brand_mark),
            contentDescription = null,
            modifier = Modifier.size(markSize),
        )
        Text(
            text = stringResource(R.string.app_name),
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = textSize,
        )
    }
}

/** Petite ligne « icône + texte » (durée d'attente, retour verrouillé). */
@Composable
fun IconNote(
    iconRes: Int,
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    textSize: TextUnit = 13.sp,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(text = text, color = color, fontSize = textSize, fontFamily = Poppins)
    }
}

/** Pastille arrondie posée sur la couleur de la réponse. */
@Composable
fun StatusChip(text: String, answer: Answer, modifier: Modifier = Modifier, textSize: TextUnit = 15.sp) {
    val bg = answer.onColor.copy(alpha = if (answer.hasDarkContent) 0.12f else 0.18f)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Text(
            text = text,
            color = LocalContentColor.current,
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = textSize,
        )
    }
}

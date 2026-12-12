package tp.destroy.neo.cevab.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tp.destroy.neo.cevab.R
import tp.destroy.neo.cevab.ui.theme.CevabiTheme
import tp.destroy.neo.cevab.ui.theme.LocalCevabiColors
import tp.destroy.neo.cevab.ui.theme.Poppins

/**
 * Écran d'accueil responsive, d'après les maquettes Claude Design :
 *  - portrait (téléphone ou tablette) : en-tête, titre, grille 2 × 2, durée d'attente en bas ;
 *  - paysage à faible hauteur (téléphone couché) : une ligne de titre, quatre tuiles côte à côte ;
 *  - paysage large (tablette, pliable ouvert) : en-tête, titre, quatre grandes tuiles.
 */
@Composable
fun HomeScreen(onPick: (Answer) -> Unit) {
    val colors = LocalCevabiColors.current
    Surface(color = colors.background, contentColor = colors.content, modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
            val landscape = maxWidth > maxHeight
            val large = (if (maxWidth < maxHeight) maxWidth else maxHeight) >= 600.dp
            when {
                landscape && maxHeight < 480.dp -> CompactLandscapeHome(onPick)
                landscape -> WideHome(onPick, large)
                else -> PortraitHome(onPick, large)
            }
        }
    }
}

@Composable
private fun PortraitHome(onPick: (Answer) -> Unit, large: Boolean) {
    val pad = if (large) 64.dp else 24.dp
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = pad, end = pad, top = if (large) 48.dp else 24.dp, bottom = if (large) 40.dp else 20.dp),
        verticalArrangement = Arrangement.spacedBy(if (large) 36.dp else 24.dp),
    ) {
        BrandHeader(markSize = if (large) 52.dp else 44.dp, textSize = if (large) 24.sp else 20.sp)
        TitleBlock(large)
        AnswerGrid(
            onPick = onPick,
            columns = 2,
            gap = if (large) 24.dp else 16.dp,
            corner = if (large) 40.dp else 28.dp,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        )
        WaitNote(large, Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun WideHome(onPick: (Answer) -> Unit, large: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = if (large) 64.dp else 32.dp, vertical = if (large) 48.dp else 24.dp),
        verticalArrangement = Arrangement.spacedBy(if (large) 36.dp else 20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BrandHeader(
                markSize = if (large) 52.dp else 40.dp,
                textSize = if (large) 24.sp else 20.sp,
                modifier = Modifier.weight(1f),
            )
            WaitNote(large)
        }
        TitleBlock(large)
        AnswerGrid(
            onPick = onPick,
            columns = 4,
            gap = if (large) 24.dp else 16.dp,
            corner = if (large) 36.dp else 28.dp,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        )
    }
}

@Composable
private fun CompactLandscapeHome(onPick: (Answer) -> Unit) {
    val colors = LocalCevabiColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 32.dp, end = 32.dp, top = 12.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(R.drawable.ic_brand_mark),
                contentDescription = null,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = stringResource(R.string.choose_answer),
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            IconNote(
                iconRes = R.drawable.ic_timer,
                text = pluralStringResource(R.plurals.wait_duration, WAIT_SECONDS, WAIT_SECONDS),
                color = colors.muted,
            )
        }
        AnswerGrid(
            onPick = onPick,
            columns = 4,
            gap = 16.dp,
            corner = 28.dp,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        )
    }
}

@Composable
private fun TitleBlock(large: Boolean) {
    val colors = LocalCevabiColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.choose_answer),
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = if (large) 48.sp else 34.sp,
            lineHeight = if (large) 58.sp else 42.sp,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = pluralStringResource(R.plurals.home_hint, WAIT_SECONDS, WAIT_SECONDS),
            color = colors.muted,
            fontFamily = Poppins,
            fontSize = if (large) 18.sp else 15.sp,
            lineHeight = if (large) 27.sp else 22.sp,
        )
    }
}

@Composable
private fun WaitNote(large: Boolean, modifier: Modifier = Modifier) {
    IconNote(
        iconRes = R.drawable.ic_timer,
        text = pluralStringResource(R.plurals.wait_duration, WAIT_SECONDS, WAIT_SECONDS),
        color = LocalCevabiColors.current.muted,
        textSize = if (large) 15.sp else 13.sp,
        modifier = modifier,
    )
}

/** Grille des quatre réponses : 2 colonnes (2 × 2) ou 4 colonnes (une ligne). */
@Composable
private fun AnswerGrid(
    onPick: (Answer) -> Unit,
    columns: Int,
    gap: Dp,
    corner: Dp,
    modifier: Modifier = Modifier,
) {
    val rows = Answer.entries.chunked(columns)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                row.forEach { answer ->
                    AnswerTile(
                        answer = answer,
                        onClick = { onPick(answer) },
                        corner = corner,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Preview(name = "Téléphone", widthDp = 390, heightDp = 844)
@Preview(name = "Téléphone paysage", widthDp = 844, heightDp = 390)
@Preview(name = "Tablette", widthDp = 1280, heightDp = 800)
@Preview(name = "Tablette portrait", widthDp = 800, heightDp = 1280)
@Composable
private fun HomePreview() {
    CevabiTheme { HomeScreen(onPick = {}) }
}

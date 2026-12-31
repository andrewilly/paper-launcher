package it.andrerizzo.paperlauncher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.andrerizzo.paperlauncher.data.AppEntry
import it.andrerizzo.paperlauncher.data.AppRepository
import it.andrerizzo.paperlauncher.icons.IconMap
import it.andrerizzo.paperlauncher.ui.theme.BookSerif
import it.andrerizzo.paperlauncher.ui.theme.LocalPaper
import java.util.Locale

/** Matrice di desaturazione per il fallback monocromatico delle icone non mappate. */
private val GrayscaleMatrix = ColorMatrix().apply { setToSaturation(0f) }

/** Icona vettoriale line-art tinta con il colore d'inchiostro richiesto. */
@Composable
fun VectorIcon(drawableRes: Int, size: Dp, tint: Color) {
    Image(
        painter = painterResource(drawableRes),
        contentDescription = null,
        colorFilter = ColorFilter.tint(tint, BlendMode.SrcIn),
        modifier = Modifier.size(size)
    )
}

/**
 * Disegna l'icona di un'app: line-art locale se mappata in IconMap,
 * altrimenti l'icona di sistema desaturata, altrimenti l'iniziale.
 */
@Composable
fun AppIcon(entry: AppEntry, repository: AppRepository, size: Dp, tint: Color) {
    val mapped = IconMap.drawableFor(entry.packageName)
    if (mapped != null) {
        VectorIcon(drawableRes = mapped, size = size, tint = tint)
        return
    }
    val bitmap = remember(entry.key) { repository.loadIcon(entry) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            colorFilter = ColorFilter.colorMatrix(GrayscaleMatrix),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(size * 0.9f)
                .alpha(0.88f)
        )
    } else {
        Text(
            text = entry.label.take(1).uppercase(Locale.ITALIAN),
            color = tint,
            fontFamily = BookSerif,
            fontSize = (size.value * 0.42f).sp
        )
    }
}

/**
 * Tessera app: cerchio hairline + icona + etichetta opzionale.
 * Pressione = inversione (fondo inchiostro, icona carta), come da mockup.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppTile(
    entry: AppEntry,
    repository: AppRepository,
    tileSize: Dp,
    iconSize: Dp,
    labelSize: TextUnit,
    showLabel: Boolean,
    ringed: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val palette = LocalPaper.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(tileSize)
                .clip(CircleShape)
                .background(if (pressed) palette.ink else Color.Transparent)
                .border(
                    width = 1.dp,
                    color = when {
                        pressed -> palette.ink
                        ringed -> palette.rule
                        else -> Color.Transparent
                    },
                    shape = CircleShape
                )
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onClickLabel = entry.label,
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .semantics { contentDescription = entry.label },
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                entry = entry,
                repository = repository,
                size = iconSize,
                tint = if (pressed) palette.paper else palette.ink
            )
        }
        if (showLabel) {
            Spacer(Modifier.height(if (ringed) 9.dp else 5.dp))
            Text(
                text = entry.label,
                fontFamily = BookSerif,
                fontSize = labelSize,
                lineHeight = labelSize * 1.15f,
                color = palette.inkSoft,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(tileSize + 24.dp)
            )
        }
    }
}

/** Pulsante circolare hairline con icona line-art (indietro, impostazioni). */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CircleIconButton(
    iconRes: Int,
    contentDescription: String,
    size: Dp,
    iconSize: Dp,
    onClick: () -> Unit
) {
    val palette = LocalPaper.current
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .border(1.dp, palette.rule, CircleShape)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = contentDescription,
                onClick = onClick
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        VectorIcon(drawableRes = iconRes, size = iconSize, tint = palette.ink)
    }
}

/** Pulsante "a pillola" hairline usato in Aspetto e Batteria (Apri, Attiva, Aggiorna…). */
@Composable
fun PillButton(label: String, onClick: () -> Unit) {
    val palette = LocalPaper.current
    Text(
        text = label,
        fontFamily = BookSerif,
        fontSize = 10.sp,
        letterSpacing = 0.8.sp,
        color = palette.ink,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, palette.ruleStrong, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

/** Riga di impostazioni con titolo, suggerimento opzionale e controllo a destra. */
@Composable
fun SettingRow(
    title: String,
    hint: String? = null,
    trailing: @Composable () -> Unit
) {
    val palette = LocalPaper.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = BookSerif,
                    fontSize = 13.sp,
                    color = palette.ink
                )
                if (hint != null) {
                    Text(
                        text = hint,
                        fontFamily = BookSerif,
                        fontSize = 10.sp,
                        fontStyle = FontStyle.Italic,
                        color = palette.inkFaint
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            trailing()
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.rule)
        )
    }
}

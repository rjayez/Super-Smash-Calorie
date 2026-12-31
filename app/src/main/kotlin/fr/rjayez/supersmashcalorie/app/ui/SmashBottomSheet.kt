package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings

/**
 * Fiche montante commune : surface sombre, coins supérieurs 16 dp, voile à 60 %,
 * largeur maximale 560 dp. Le contenu défile, mais les actions restent ancrées en bas
 * au-dessus du clavier.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SmashBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        containerColor = SmashColors.Surface,
        contentColor = SmashColors.Texte,
        tonalElevation = 0.dp,
        scrimColor = SmashColors.Voile,
        sheetMaxWidth = 560.dp,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(SmashColors.Bordure),
            )
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().imePadding().padding(bottom = Spacings.md),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacings.md),
                verticalArrangement = Arrangement.spacedBy(Spacings.sm),
            ) {
                if (title != null) {
                    Text(
                        text = title.uppercase(),
                        style = MaterialTheme.typography.titleSmall,
                        color = SmashColors.Texte,
                        modifier = Modifier.padding(vertical = Spacings.xs),
                    )
                }
                content()
            }
            if (actions != null) {
                HorizontalDivider(color = SmashColors.Bordure)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacings.md)
                        .padding(top = Spacings.sm),
                    horizontalArrangement = Arrangement.spacedBy(Spacings.sm, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions,
                )
            }
        }
    }
}

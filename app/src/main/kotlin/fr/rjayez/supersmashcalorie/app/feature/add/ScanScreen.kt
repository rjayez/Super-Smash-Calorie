package fr.rjayez.supersmashcalorie.app.feature.add

import androidx.annotation.StringRes
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.FormLayout
import fr.rjayez.supersmashcalorie.app.ui.SmashButton
import fr.rjayez.supersmashcalorie.app.ui.SmashCard
import fr.rjayez.supersmashcalorie.app.ui.SmashSecondaryButton
import fr.rjayez.supersmashcalorie.app.ui.SmashTextField
import fr.rjayez.supersmashcalorie.app.ui.SmashTitleBanner
import fr.rjayez.supersmashcalorie.app.ui.SmashTextButton
import fr.rjayez.supersmashcalorie.app.ui.theme.SkewedShape
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings

/** Contenu de l'écran d'ajout pendant un scan : lecture, échec, produit absent ou saisie manuelle. */
@Composable
internal fun ScanScreen(
    scan: ScanUiState,
    preview: (@Composable () -> Unit)?,
    onRetry: () -> Unit,
    onManualCodeClick: () -> Unit,
    onManualCodeChange: (String) -> Unit,
    onManualCodeConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (scan) {
        ScanUiState.Scanning -> Column(
            modifier = modifier.fillMaxSize().padding(Spacings.md),
            verticalArrangement = Arrangement.spacedBy(Spacings.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onCancel) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.cancel_action),
                        tint = SmashColors.Texte,
                    )
                }
            }
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                preview?.invoke()
                val largeurCadre = minOf(maxWidth * 0.78f, maxHeight * 1.6f)
                Box(
                    modifier = Modifier
                        .width(largeurCadre)
                        .aspectRatio(1.6f)
                        .border(3.dp, MaterialTheme.colorScheme.primary, SkewedShape()),
                )
            }
            Text(
                text = stringResource(R.string.scan_instruction),
                style = MaterialTheme.typography.bodyLarge,
                color = SmashColors.Texte,
            )
            SmashSecondaryButton(onClick = onManualCodeClick, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.scan_manual_entry))
            }
        }
        is ScanUiState.NotFound -> ScanProblem(
            messageRes = R.string.scan_absent,
            detailRes = R.string.scan_local_only,
            onRetry = onRetry,
            onManualCodeClick = onManualCodeClick,
            onCancel = onCancel,
            modifier = modifier,
        )
        ScanUiState.Failed -> ScanProblem(
            messageRes = R.string.scan_unavailable,
            detailRes = null,
            onRetry = onRetry,
            onManualCodeClick = onManualCodeClick,
            onCancel = onCancel,
            modifier = modifier,
        )
        is ScanUiState.ManualEntry -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = FormLayout.maxWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(Spacings.md),
                verticalArrangement = Arrangement.spacedBy(Spacings.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacings.sm),
                ) {
                    IconButton(onClick = onCancel) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back_action),
                            tint = SmashColors.Texte,
                        )
                    }
                    SmashTitleBanner(text = stringResource(R.string.scan_manual_title))
                }
                SmashTextField(
                    value = scan.codeInput,
                    onValueChange = onManualCodeChange,
                    labelRes = R.string.scan_manual_label,
                    errorRes = if (scan.codeInvalide) R.string.scan_manual_error else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacings.sm)) {
                    SmashSecondaryButton(onClick = onCancel) {
                        Text(stringResource(R.string.cancel_action))
                    }
                    SmashButton(onClick = onManualCodeConfirm) {
                        Text(stringResource(R.string.confirm_action))
                    }
                }
            }
        }
    }
}

@Composable
private fun ScanProblem(
    @StringRes messageRes: Int,
    @StringRes detailRes: Int?,
    onRetry: () -> Unit,
    onManualCodeClick: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().padding(Spacings.md),
        contentAlignment = Alignment.Center,
    ) {
        SmashCard(verticalArrangement = Arrangement.spacedBy(Spacings.sm)) {
            Text(
                text = stringResource(messageRes).uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = SmashColors.Texte,
            )
            if (detailRes != null) {
                Text(
                    text = stringResource(detailRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SmashColors.TexteSecondaire,
                )
            }
            Row(
                modifier = Modifier.padding(top = Spacings.xs),
                horizontalArrangement = Arrangement.spacedBy(Spacings.sm),
            ) {
                SmashSecondaryButton(onClick = onManualCodeClick) {
                    Text(stringResource(R.string.scan_manual_entry))
                }
                SmashButton(onClick = onRetry) {
                    Text(stringResource(R.string.scan_retry))
                }
            }
            SmashTextButton(onClick = onCancel) {
                Text(stringResource(R.string.cancel_action))
            }
        }
    }
}

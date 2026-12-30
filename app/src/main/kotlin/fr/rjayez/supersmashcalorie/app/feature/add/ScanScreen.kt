package fr.rjayez.supersmashcalorie.app.feature.add

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.ErrorMessage
import fr.rjayez.supersmashcalorie.app.ui.SmashButton
import fr.rjayez.supersmashcalorie.app.ui.SmashCard
import fr.rjayez.supersmashcalorie.app.ui.SmashTextButton
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings

/** Contenu de l'onglet Ajout pendant un scan : lecture, échec, produit absent ou saisie manuelle. */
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
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                preview?.invoke()
            }
            Text(
                text = stringResource(R.string.scan_instruction),
                style = MaterialTheme.typography.bodyLarge,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacings.sm)) {
                SmashTextButton(onClick = onManualCodeClick) {
                    Text(stringResource(R.string.scan_manual_entry))
                }
                SmashButton(onClick = onCancel) {
                    Text(stringResource(R.string.cancel_action))
                }
            }
        }
        is ScanUiState.NotFound -> ScanProblem(
            messageRes = R.string.scan_absent,
            onRetry = onRetry,
            onManualCodeClick = onManualCodeClick,
            onCancel = onCancel,
            modifier = modifier,
        )
        ScanUiState.Failed -> ScanProblem(
            messageRes = R.string.scan_unavailable,
            onRetry = onRetry,
            onManualCodeClick = onManualCodeClick,
            onCancel = onCancel,
            modifier = modifier,
        )
        is ScanUiState.ManualEntry -> Column(
            modifier = modifier.fillMaxSize().padding(Spacings.md),
            verticalArrangement = Arrangement.spacedBy(Spacings.md),
        ) {
            Text(
                text = stringResource(R.string.scan_manual_title),
                style = MaterialTheme.typography.titleLarge,
            )
            val codeErrorMessage = if (scan.codeInvalide) stringResource(R.string.scan_manual_error) else null
            OutlinedTextField(
                value = scan.codeInput,
                onValueChange = onManualCodeChange,
                label = { Text(stringResource(R.string.scan_manual_label)) },
                singleLine = true,
                isError = scan.codeInvalide,
                supportingText = if (scan.codeInvalide) {
                    { ErrorMessage(R.string.scan_manual_error) }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { if (codeErrorMessage != null) error(codeErrorMessage) },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacings.sm)) {
                SmashButton(onClick = onManualCodeConfirm) {
                    Text(stringResource(R.string.confirm_action))
                }
                SmashTextButton(onClick = onCancel) {
                    Text(stringResource(R.string.cancel_action))
                }
            }
        }
    }
}

@Composable
private fun ScanProblem(
    @StringRes messageRes: Int,
    onRetry: () -> Unit,
    onManualCodeClick: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().padding(Spacings.md),
        contentAlignment = Alignment.Center,
    ) {
        SmashCard {
            Text(
                text = stringResource(messageRes),
                style = MaterialTheme.typography.titleLarge,
            )
            Row(
                modifier = Modifier.padding(top = Spacings.md),
                horizontalArrangement = Arrangement.spacedBy(Spacings.sm),
            ) {
                SmashButton(onClick = onRetry) {
                    Text(stringResource(R.string.scan_retry))
                }
                SmashButton(onClick = onManualCodeClick) {
                    Text(stringResource(R.string.scan_manual_entry))
                }
            }
            SmashTextButton(onClick = onCancel, modifier = Modifier.padding(top = Spacings.sm)) {
                Text(stringResource(R.string.cancel_action))
            }
        }
    }
}

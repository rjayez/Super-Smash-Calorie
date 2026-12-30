package fr.rjayez.supersmashcalorie.app.feature.add

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.AlimentResultRow
import fr.rjayez.supersmashcalorie.app.ui.ErrorMessage
import fr.rjayez.supersmashcalorie.app.ui.QuantityField
import fr.rjayez.supersmashcalorie.app.ui.SmashButton
import fr.rjayez.supersmashcalorie.app.ui.SmashTextButton
import fr.rjayez.supersmashcalorie.app.ui.formatGrammes
import fr.rjayez.supersmashcalorie.app.ui.formatKcal
import fr.rjayez.supersmashcalorie.app.ui.formatValeur
import fr.rjayez.supersmashcalorie.app.ui.labelRes
import fr.rjayez.supersmashcalorie.app.ui.messageRes
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.GRAMMES_PAR_CENTILITRE
import fr.rjayez.supersmashcalorie.domain.Unite

@Composable
fun AddScreen(
    state: AddUiState,
    onQueryChange: (String) -> Unit,
    onAlimentClick: (Aliment) -> Unit,
    onCreneauChange: (Creneau) -> Unit,
    onUniteChange: (Unite) -> Unit,
    onQuantityChange: (String) -> Unit,
    onConfirmAdd: () -> Unit,
    onCancelAdd: () -> Unit,
    onPortionNomChange: (String) -> Unit = {},
    onSavePortionPersonnelle: () -> Unit = {},
    onScanClick: () -> Unit = {},
    onScanRetry: () -> Unit = {},
    onScanCancel: () -> Unit = {},
    onManualCodeClick: () -> Unit = {},
    onManualCodeChange: (String) -> Unit = {},
    onManualCodeConfirm: () -> Unit = {},
    scanPreview: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val scan = state.scan
    if (scan != null) {
        ScanScreen(
            scan = scan,
            preview = scanPreview,
            onRetry = onScanRetry,
            onManualCodeClick = onManualCodeClick,
            onManualCodeChange = onManualCodeChange,
            onManualCodeConfirm = onManualCodeConfirm,
            onCancel = onScanCancel,
            modifier = modifier,
        )
        return
    }
    val context = LocalContext.current
    var permissionRefusee by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { accordee ->
        if (accordee) {
            permissionRefusee = false
            onScanClick()
        } else {
            permissionRefusee = true
        }
    }
    Column(modifier = modifier.fillMaxSize().padding(Spacings.md)) {
        SmashButton(
            onClick = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
                ) {
                    permissionRefusee = false
                    onScanClick()
                } else {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.scan_action))
        }
        if (permissionRefusee) {
            ErrorMessage(R.string.scan_permission_denied, modifier = Modifier.padding(top = Spacings.sm))
            SmashTextButton(
                onClick = {
                    permissionRefusee = false
                    onManualCodeClick()
                },
            ) {
                Text(stringResource(R.string.scan_manual_entry))
            }
        }
        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            label = { Text(stringResource(R.string.search_food)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(top = Spacings.sm),
        )
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(state.results, key = { it.id }) { aliment ->
                AlimentResultRow(aliment, onClick = { onAlimentClick(aliment) })
            }
        }
    }
    val selectedAliment = state.selectedAliment
    if (selectedAliment != null) {
        AddEntreeDialog(
            aliment = selectedAliment,
            state = state,
            onCreneauChange = onCreneauChange,
            onUniteChange = onUniteChange,
            onQuantityChange = onQuantityChange,
            onConfirmAdd = onConfirmAdd,
            onCancelAdd = onCancelAdd,
            onPortionNomChange = onPortionNomChange,
            onSavePortionPersonnelle = onSavePortionPersonnelle,
        )
    }
}

@Composable
private fun AddEntreeDialog(
    aliment: Aliment,
    state: AddUiState,
    onCreneauChange: (Creneau) -> Unit,
    onUniteChange: (Unite) -> Unit,
    onQuantityChange: (String) -> Unit,
    onConfirmAdd: () -> Unit,
    onCancelAdd: () -> Unit,
    onPortionNomChange: (String) -> Unit,
    onSavePortionPersonnelle: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancelAdd,
        title = { Text(aliment.nom) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                val marque = aliment.marque?.takeIf { it.isNotBlank() }
                if (marque != null) {
                    Text(
                        text = marque,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = stringResource(
                        R.string.aliment_valeurs_pour_100g,
                        formatKcal(aliment.kcal),
                        formatGrammes(aliment.proteines),
                        formatGrammes(aliment.glucides),
                        formatGrammes(aliment.lipides),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(stringResource(R.string.slot_label), style = MaterialTheme.typography.titleSmall)
                Creneau.entries.forEach { creneau ->
                    Row(
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).selectable(
                            selected = state.selectedCreneau == creneau,
                            onClick = { onCreneauChange(creneau) },
                            role = Role.RadioButton,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = state.selectedCreneau == creneau, onClick = null)
                        Text(stringResource(creneau.labelRes()))
                    }
                }
                if (aliment.liquide) {
                    Text(stringResource(R.string.unit_label), style = MaterialTheme.typography.titleSmall)
                    listOf(Unite.CL, Unite.G).forEach { unite ->
                        Row(
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).selectable(
                                selected = state.selectedUnite == unite,
                                onClick = { onUniteChange(unite) },
                                role = Role.RadioButton,
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = state.selectedUnite == unite, onClick = null)
                            Text(
                                stringResource(
                                    if (unite == Unite.CL) R.string.unit_cl else R.string.unit_g,
                                ),
                            )
                        }
                    }
                }
                state.portionPersonnelle?.let { portion ->
                    val texte = if (state.selectedUnite == Unite.CL) {
                        stringResource(
                            R.string.personal_portion_cl,
                            portion.nom,
                            formatValeur(portion.grammes / GRAMMES_PAR_CENTILITRE),
                        )
                    } else {
                        stringResource(
                            R.string.personal_portion,
                            portion.nom,
                            formatGrammes(portion.grammes),
                        )
                    }
                    Text(
                        text = texte,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } ?: state.portionParDefaut?.let { portion ->
                    val texte = if (state.selectedUnite == Unite.CL) {
                        stringResource(
                            R.string.default_portion_cl,
                            portion.nom,
                            formatValeur(portion.grammes / GRAMMES_PAR_CENTILITRE),
                        )
                    } else {
                        stringResource(
                            R.string.default_portion,
                            portion.nom,
                            formatGrammes(portion.grammes),
                        )
                    }
                    Text(
                        text = texte,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                QuantityField(
                    value = state.quantityInput,
                    onValueChange = onQuantityChange,
                    error = state.quantityError,
                    unite = state.selectedUnite,
                )
                val portionNomErrorMessage = state.portionNomError?.let { stringResource(it.messageRes()) }
                OutlinedTextField(
                    value = state.portionNomInput,
                    onValueChange = onPortionNomChange,
                    label = { Text(stringResource(R.string.personal_portion_name_label)) },
                    singleLine = true,
                    isError = state.portionNomError != null,
                    supportingText = state.portionNomError?.let { erreur ->
                        { ErrorMessage(erreur.messageRes()) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Spacings.sm)
                        .semantics { if (portionNomErrorMessage != null) error(portionNomErrorMessage) },
                )
                if (state.portionSaved) {
                    Text(
                        text = stringResource(R.string.personal_portion_saved),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                SmashTextButton(onClick = onSavePortionPersonnelle) {
                    Text(stringResource(R.string.personal_portion_save))
                }
            }
        },
        confirmButton = {
            SmashTextButton(onClick = onConfirmAdd, enabled = state.selectedCreneau != null) {
                Text(stringResource(R.string.add_action))
            }
        },
        dismissButton = {
            SmashTextButton(onClick = onCancelAdd) {
                Text(stringResource(R.string.cancel_action))
            }
        },
    )
}

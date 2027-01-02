package fr.rjayez.supersmashcalorie.app.feature.add

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.AlimentResultRow
import fr.rjayez.supersmashcalorie.app.ui.ApercuApport
import fr.rjayez.supersmashcalorie.app.ui.CreneauChips
import fr.rjayez.supersmashcalorie.app.ui.ErrorMessage
import fr.rjayez.supersmashcalorie.app.ui.FormLayout
import fr.rjayez.supersmashcalorie.app.ui.PortionShortcut
import fr.rjayez.supersmashcalorie.app.ui.QuantityField
import fr.rjayez.supersmashcalorie.app.ui.SmashBottomSheet
import fr.rjayez.supersmashcalorie.app.ui.SmashButton
import fr.rjayez.supersmashcalorie.app.ui.SmashChip
import fr.rjayez.supersmashcalorie.app.ui.SmashChipGroup
import fr.rjayez.supersmashcalorie.app.ui.SmashSecondaryButton
import fr.rjayez.supersmashcalorie.app.ui.SmashTextField
import fr.rjayez.supersmashcalorie.app.ui.SmashTextButton
import fr.rjayez.supersmashcalorie.app.ui.formatGrammes
import fr.rjayez.supersmashcalorie.app.ui.formatKcal
import fr.rjayez.supersmashcalorie.app.ui.formatValeur
import fr.rjayez.supersmashcalorie.app.ui.messageRes
import fr.rjayez.supersmashcalorie.app.ui.theme.BarlowCondensed
import fr.rjayez.supersmashcalorie.app.ui.theme.SkewedShape
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.Aliment
import fr.rjayez.supersmashcalorie.domain.Creneau
import fr.rjayez.supersmashcalorie.domain.GRAMMES_PAR_CENTILITRE
import fr.rjayez.supersmashcalorie.domain.PortionParDefaut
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
    onBack: (() -> Unit)? = null,
    startScan: Boolean = false,
    onStartScanHandled: (() -> Unit)? = null,
    onOngletChange: (AddOnglet) -> Unit = {},
    repasContent: (@Composable () -> Unit)? = null,
    recettesContent: (@Composable () -> Unit)? = null,
) {
    var scanDemarre by remember { mutableStateOf(false) }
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
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val paysage = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    LaunchedEffect(state.selectedAliment, paysage) {
        if (state.selectedAliment == null && !paysage) {
            focusRequester.requestFocus()
        }
    }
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
    val demanderScan: () -> Unit = {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            permissionRefusee = false
            onScanClick()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
    LaunchedEffect(startScan) {
        if (startScan && !scanDemarre) {
            scanDemarre = true
            onStartScanHandled?.invoke()
            demanderScan()
        }
    }
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = FormLayout.maxWidth)
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = Spacings.md)
                .padding(top = Spacings.sm),
            verticalArrangement = Arrangement.spacedBy(Spacings.sm),
        ) {
            if (onBack != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back_action),
                            tint = SmashColors.Texte,
                        )
                    }
                }
            }
            if (state.onglet == AddOnglet.ALIMENTS) {
                SmashTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    labelRes = R.string.search_food,
                    focusRequester = focusRequester,
                    trailingIcon = {
                        IconButton(onClick = { demanderScan() }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_scan),
                                contentDescription = stringResource(R.string.scan_action),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                )
                if (permissionRefusee) {
                    ErrorMessage(R.string.scan_permission_denied)
                    SmashTextButton(
                        onClick = {
                            permissionRefusee = false
                            onManualCodeClick()
                        },
                    ) {
                        Text(stringResource(R.string.scan_manual_entry))
                    }
                    SmashTextButton(
                        onClick = {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${context.packageName}"),
                            )
                            context.startActivity(intent)
                        },
                    ) {
                        Text(stringResource(R.string.scan_settings_action))
                    }
                }
            }
            AddTabs(
                selected = state.onglet,
                onSelect = { onglet ->
                    if (onglet != state.onglet) {
                        onOngletChange(onglet)
                        if (onglet != AddOnglet.ALIMENTS) focusManager.clearFocus()
                    }
                },
            )
            when (state.onglet) {
                AddOnglet.ALIMENTS -> {
                    val afficherEtatVide = state.query.isBlank() &&
                        state.recents.isEmpty() && state.frequents.isEmpty()
                    if (afficherEtatVide) {
                        EmptyAddState(
                            onScanClick = { demanderScan() },
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            if (state.query.isBlank()) {
                                if (state.recents.isNotEmpty()) {
                                    item { SectionTitle(R.string.add_recents_title) }
                                    items(state.recents, key = { "recent:${it.id}" }) { aliment ->
                                        AlimentResultRow(aliment, onClick = { onAlimentClick(aliment) })
                                    }
                                }
                                if (state.frequents.isNotEmpty()) {
                                    item { SectionTitle(R.string.add_frequents_title) }
                                    items(state.frequents, key = { "frequent:${it.id}" }) { aliment ->
                                        AlimentResultRow(aliment, onClick = { onAlimentClick(aliment) })
                                    }
                                }
                            } else {
                                if (state.results.isNotEmpty()) {
                                    items(state.results, key = { it.id }) { aliment ->
                                        AlimentResultRow(aliment, onClick = { onAlimentClick(aliment) })
                                    }
                                } else if (state.searchInProgress) {
                                    item { EmptyListMessage(R.string.add_searching) }
                                } else {
                                    item { EmptyListMessage(R.string.add_no_results) }
                                }
                            }
                        }
                    }
                }
                AddOnglet.REPAS -> Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    repasContent?.invoke()
                }
                AddOnglet.RECETTES -> Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    recettesContent?.invoke()
                }
            }
        }
    }
    val selectedAliment = state.selectedAliment
    if (selectedAliment != null) {
        AddEntreeSheet(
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

private val AddTabStyle = TextStyle(
    fontFamily = BarlowCondensed,
    fontWeight = FontWeight.ExtraBold,
    fontStyle = FontStyle.Italic,
    fontSize = 16.sp,
    lineHeight = 20.sp,
)

/** Trois onglets penchés de l'écran d'ajout : l'onglet actif prend l'accent de l'écran. */
@Composable
private fun AddTabs(
    selected: AddOnglet,
    onSelect: (AddOnglet) -> Unit,
) {
    val forme = remember { SkewedShape() }
    Row(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(Spacings.sm, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(
            AddOnglet.ALIMENTS to R.string.add_tab_aliments,
            AddOnglet.REPAS to R.string.tab_saved_meals,
            AddOnglet.RECETTES to R.string.tab_recipes,
        ).forEach { (onglet, labelRes) ->
            val actif = onglet == selected
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .selectable(
                        selected = actif,
                        onClick = { onSelect(onglet) },
                        role = Role.Tab,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(forme)
                        .background(
                            if (actif) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                SmashColors.SurfaceHaute
                            },
                        )
                        .then(
                            if (actif) Modifier else Modifier.border(1.dp, SmashColors.Bordure, forme),
                        )
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(labelRes).uppercase(),
                        style = AddTabStyle,
                        color = if (actif) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            SmashColors.TexteSecondaire
                        },
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** État vide de l'écran d'ajout : badge penché, titre, phrase d'aide et raccourci vers le scan. */
@Composable
private fun EmptyAddState(onScanClick: () -> Unit, modifier: Modifier = Modifier) {
    val badgeShape = remember { SkewedShape() }
    BoxWithConstraints(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 120.dp, height = 76.dp)
                    .background(SmashColors.Surface, badgeShape)
                    .border(2.dp, MaterialTheme.colorScheme.primary, badgeShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_scan),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(38.dp),
                )
            }
            Spacer(Modifier.height(Spacings.lg))
            Text(
                text = stringResource(R.string.add_empty_title).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = SmashColors.Texte,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Spacings.sm))
            Text(
                text = stringResource(R.string.add_empty_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = SmashColors.TexteSecondaire,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Spacings.lg))
            SmashSecondaryButton(
                onClick = onScanClick,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_scan),
                    contentDescription = null,
                    tint = SmashColors.Texte,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(Spacings.sm))
                Text(stringResource(R.string.scan_action))
            }
        }
    }
}

@Composable
private fun EmptyListMessage(@StringRes messageRes: Int) {
    Text(
        text = stringResource(messageRes),
        style = MaterialTheme.typography.bodyLarge,
        color = SmashColors.TexteSecondaire,
    )
}

@Composable
private fun SectionTitle(@StringRes titleRes: Int) {
    Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = Spacings.sm),
    )
}

@Composable
private fun AddEntreeSheet(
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
    SmashBottomSheet(
        onDismiss = onCancelAdd,
        title = aliment.nom,
        actions = {
            SmashSecondaryButton(onClick = onCancelAdd) {
                Text(stringResource(R.string.cancel_action))
            }
            SmashButton(onClick = onConfirmAdd, enabled = state.selectedCreneau != null) {
                Text(stringResource(R.string.add_action))
            }
        },
    ) {
        val marque = aliment.marque?.takeIf { it.isNotBlank() }
        if (marque != null) {
            Text(
                text = marque,
                style = MaterialTheme.typography.bodyMedium,
                color = SmashColors.TexteSecondaire,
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
            color = SmashColors.TexteSecondaire,
        )
        if (aliment.liquide) {
            Text(
                text = stringResource(R.string.unit_label),
                style = MaterialTheme.typography.bodyMedium,
                color = SmashColors.TexteSecondaire,
            )
            SmashChipGroup {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacings.sm)) {
                    listOf(Unite.CL, Unite.G).forEach { unite ->
                        SmashChip(
                            label = stringResource(
                                if (unite == Unite.CL) R.string.unit_cl else R.string.unit_g,
                            ),
                            selected = state.selectedUnite == unite,
                            onClick = { onUniteChange(unite) },
                        )
                    }
                }
            }
        }
        val portionAffichee = state.portionPersonnelle?.let { portion ->
            PortionParDefaut(nom = portion.nom, grammes = portion.grammes) to true
        } ?: state.portionParDefaut?.let { portion ->
            portion to false
        }
        if (portionAffichee != null) {
            val (portion, personnelle) = portionAffichee
            val quantitePortion = if (state.selectedUnite == Unite.CL) {
                portion.grammes / GRAMMES_PAR_CENTILITRE
            } else {
                portion.grammes
            }
            PortionShortcut(
                nom = portion.nom,
                grammes = portion.grammes,
                unite = state.selectedUnite,
                personnelle = personnelle,
                onClick = { onQuantityChange(formatValeur(quantitePortion)) },
            )
        }
        QuantityField(
            value = state.quantityInput,
            onValueChange = onQuantityChange,
            error = state.quantityError,
            unite = state.selectedUnite,
        )
        ApercuApport(apport = state.apercu)
        SmashTextField(
            value = state.portionNomInput,
            onValueChange = onPortionNomChange,
            labelRes = R.string.personal_portion_name_label,
            errorRes = state.portionNomError?.messageRes(),
        )
        if (state.portionSaved) {
            Text(
                text = stringResource(R.string.personal_portion_saved),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        SmashTextButton(onClick = onSavePortionPersonnelle) {
            Text(stringResource(R.string.personal_portion_save))
        }
        Text(
            text = stringResource(R.string.slot_label),
            style = MaterialTheme.typography.bodyMedium,
            color = SmashColors.TexteSecondaire,
        )
        CreneauChips(
            selected = state.selectedCreneau,
            onSelect = onCreneauChange,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

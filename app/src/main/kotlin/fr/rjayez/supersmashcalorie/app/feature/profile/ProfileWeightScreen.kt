package fr.rjayez.supersmashcalorie.app.feature.profile

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.ErrorMessage
import fr.rjayez.supersmashcalorie.app.ui.SmashButton
import fr.rjayez.supersmashcalorie.app.ui.SmashCard
import fr.rjayez.supersmashcalorie.app.ui.formatTendance
import fr.rjayez.supersmashcalorie.app.ui.formatValeur
import fr.rjayez.supersmashcalorie.app.ui.labelRes
import fr.rjayez.supersmashcalorie.app.ui.messageRes
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.ErreurProfil
import fr.rjayez.supersmashcalorie.domain.Pesee
import fr.rjayez.supersmashcalorie.domain.NiveauActivite
import fr.rjayez.supersmashcalorie.domain.Sexe

@Composable
fun ProfileWeightScreen(
    state: ProfileUiState,
    onSexeChange: (Sexe) -> Unit,
    onAgeChange: (String) -> Unit,
    onTailleChange: (String) -> Unit,
    onPoidsChange: (String) -> Unit,
    onEcartChange: (String) -> Unit,
    onActiviteChange: (NiveauActivite) -> Unit,
    onSave: () -> Unit,
    onDatePeseeChange: (String) -> Unit,
    onPoidsPeseeChange: (String) -> Unit,
    onAjouterPesee: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacings.md),
        verticalArrangement = Arrangement.spacedBy(Spacings.sm),
    ) {
        SmashCard(verticalArrangement = Arrangement.spacedBy(Spacings.sm)) {
            state.objectifKcal?.let { objectif ->
                Text(
                    text = stringResource(R.string.profil_goal, objectif.toString()),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            val sexeErrorMessage = state.sexeError?.let { stringResource(it.messageRes()) }
            Column(
                modifier = Modifier.fillMaxWidth().selectableGroup(),
            ) {
                Text(
                    text = stringResource(R.string.profil_sexe_label),
                    style = MaterialTheme.typography.titleSmall,
                )
                Sexe.entries.forEach { sexe ->
                    RadioOption(
                        labelRes = sexe.labelRes(),
                        selected = state.sexe == sexe,
                        onClick = { onSexeChange(sexe) },
                        errorMessage = sexeErrorMessage,
                    )
                }
            }
            state.sexeError?.let { erreur ->
                ErrorMessage(messageRes = erreur.messageRes())
            }
            NumberField(
                value = state.ageInput,
                onValueChange = onAgeChange,
                labelRes = R.string.profil_age_label,
                errorRes = state.ageError?.messageRes(),
                keyboardType = KeyboardType.Number,
            )
            NumberField(
                value = state.tailleInput,
                onValueChange = onTailleChange,
                labelRes = R.string.profil_taille_label,
                errorRes = state.tailleError?.messageRes(),
                keyboardType = KeyboardType.Decimal,
            )
            NumberField(
                value = state.poidsInput,
                onValueChange = onPoidsChange,
                labelRes = R.string.profil_poids_label,
                errorRes = state.poidsError?.messageRes(),
                keyboardType = KeyboardType.Decimal,
            )
            NumberField(
                value = state.ecartInput,
                onValueChange = onEcartChange,
                labelRes = R.string.profil_ecart_label,
                errorRes = state.ecartError?.messageRes(),
                keyboardType = KeyboardType.Decimal,
            )
            Text(
                text = stringResource(R.string.profil_activite_label),
                style = MaterialTheme.typography.titleSmall,
            )
            NiveauActivite.entries.forEach { activite ->
                RadioOption(
                    labelRes = activite.labelRes(),
                    selected = state.activite == activite,
                    onClick = { onActiviteChange(activite) },
                )
            }
            SmashButton(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.profil_save_action))
            }
        }
        SmashCard(verticalArrangement = Arrangement.spacedBy(Spacings.sm)) {
            Text(
                text = stringResource(R.string.pesee_titre),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.pesee_hebdo_recommandation),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            NumberField(
                value = state.datePeseeInput,
                onValueChange = onDatePeseeChange,
                labelRes = R.string.pesee_date_label,
                errorRes = state.datePeseeError?.messageRes(),
                keyboardType = KeyboardType.Text,
            )
            NumberField(
                value = state.poidsPeseeInput,
                onValueChange = onPoidsPeseeChange,
                labelRes = R.string.pesee_poids_label,
                errorRes = state.poidsPeseeError?.messageRes(),
                keyboardType = KeyboardType.Decimal,
            )
            SmashButton(onClick = onAjouterPesee, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.pesee_add_action))
            }
            state.tendance?.let { tendance ->
                Text(
                    text = stringResource(R.string.pesee_tendance, formatTendance(tendance)),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            if (state.pesees.isNotEmpty()) {
                PoidsCourbe(
                    pesees = state.pesees,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.pesee_historique_label),
                    style = MaterialTheme.typography.titleSmall,
                )
                state.pesees.forEach { pesee ->
                    Text(
                        text = stringResource(
                            R.string.pesee_item,
                            pesee.date.toString(),
                            formatValeur(pesee.poidsKg),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.pesee_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PoidsCourbe(
    pesees: List<Pesee>,
    modifier: Modifier = Modifier,
) {
    val couleur = MaterialTheme.colorScheme.primary
    val description = stringResource(R.string.pesee_courbe_description)
    Canvas(
        modifier = modifier
            .height(160.dp)
            .semantics { contentDescription = description },
    ) {
        val jours = pesees.map { it.date.toEpochDay().toDouble() }
        val poids = pesees.map { it.poidsKg }
        val minJour = jours.min()
        val maxJour = jours.max()
        val minPoids = poids.min()
        val maxPoids = poids.max()
        val marge = 16.dp.toPx()
        val largeur = size.width - 2 * marge
        val hauteur = size.height - 2 * marge
        fun x(jour: Double): Float =
            if (maxJour == minJour) {
                size.width / 2f
            } else {
                marge + ((jour - minJour) / (maxJour - minJour) * largeur).toFloat()
            }
        fun y(poidsKg: Double): Float =
            if (maxPoids == minPoids) {
                size.height / 2f
            } else {
                marge + hauteur - ((poidsKg - minPoids) / (maxPoids - minPoids) * hauteur).toFloat()
            }
        val points = pesees.map { pesee ->
            Offset(x(pesee.date.toEpochDay().toDouble()), y(pesee.poidsKg))
        }
        points.zipWithNext { a, b -> drawLine(couleur, a, b, strokeWidth = 3.dp.toPx()) }
        points.forEach { point -> drawCircle(couleur, radius = 4.dp.toPx(), center = point) }
    }
}

@Composable
private fun RadioOption(
    @StringRes labelRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    errorMessage: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .semantics { if (errorMessage != null) error(errorMessage) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(stringResource(labelRes))
    }
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    @StringRes labelRes: Int,
    @StringRes errorRes: Int?,
    keyboardType: KeyboardType,
) {
    val errorMessage = errorRes?.let { stringResource(it) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(labelRes)) },
        singleLine = true,
        isError = errorRes != null,
        supportingText = errorRes?.let { res ->
            { ErrorMessage(res) }
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { if (errorMessage != null) error(errorMessage) },
    )
}

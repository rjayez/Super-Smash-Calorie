package fr.rjayez.supersmashcalorie.app.feature.profile

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.ErrorMessage
import fr.rjayez.supersmashcalorie.app.ui.SmashCard
import fr.rjayez.supersmashcalorie.app.ui.labelRes
import fr.rjayez.supersmashcalorie.app.ui.messageRes
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings
import fr.rjayez.supersmashcalorie.domain.ErreurProfil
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
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacings.md),
        verticalArrangement = Arrangement.spacedBy(Spacings.sm),
    ) {
        SmashCard {
            Text(
                text = stringResource(R.string.screen_profile_weight),
                style = MaterialTheme.typography.titleLarge,
            )
            state.objectifKcal?.let { objectif ->
                Text(
                    text = stringResource(R.string.profil_goal, objectif.toString()),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = stringResource(R.string.profil_sexe_label),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = Spacings.sm),
            )
            Sexe.entries.forEach { sexe ->
                RadioOption(
                    labelRes = sexe.labelRes(),
                    selected = state.sexe == sexe,
                    onClick = { onSexeChange(sexe) },
                )
            }
            state.sexeError?.let { erreur ->
                ErrorMessage(messageRes = erreur.messageRes())
            }
            NumberField(
                value = state.ageInput,
                onValueChange = onAgeChange,
                labelRes = R.string.profil_age_label,
                error = state.ageError,
                keyboardType = KeyboardType.Number,
            )
            NumberField(
                value = state.tailleInput,
                onValueChange = onTailleChange,
                labelRes = R.string.profil_taille_label,
                error = state.tailleError,
                keyboardType = KeyboardType.Decimal,
            )
            NumberField(
                value = state.poidsInput,
                onValueChange = onPoidsChange,
                labelRes = R.string.profil_poids_label,
                error = state.poidsError,
                keyboardType = KeyboardType.Decimal,
            )
            NumberField(
                value = state.ecartInput,
                onValueChange = onEcartChange,
                labelRes = R.string.profil_ecart_label,
                error = state.ecartError,
                keyboardType = KeyboardType.Decimal,
            )
            Text(
                text = stringResource(R.string.profil_activite_label),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = Spacings.sm),
            )
            NiveauActivite.entries.forEach { activite ->
                RadioOption(
                    labelRes = activite.labelRes(),
                    selected = state.activite == activite,
                    onClick = { onActiviteChange(activite) },
                )
            }
            Button(
                onClick = onSave,
                modifier = Modifier.padding(top = Spacings.sm),
            ) {
                Text(stringResource(R.string.profil_save_action))
            }
        }
    }
}

@Composable
private fun RadioOption(
    @StringRes labelRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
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
    error: ErreurProfil?,
    keyboardType: KeyboardType,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(labelRes)) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { erreur ->
            { ErrorMessage(erreur.messageRes()) }
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
    )
}

package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite

@Composable
internal fun QuantityField(
    value: String,
    onValueChange: (String) -> Unit,
    error: ErreurQuantite?,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(R.string.quantity_label)) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { erreur ->
            { Text(stringResource(erreur.messageRes())) }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier.fillMaxWidth(),
    )
}

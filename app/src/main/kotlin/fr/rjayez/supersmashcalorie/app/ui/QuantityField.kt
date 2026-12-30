package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.domain.ErreurQuantite
import fr.rjayez.supersmashcalorie.domain.Unite

@Composable
internal fun QuantityField(
    value: String,
    onValueChange: (String) -> Unit,
    error: ErreurQuantite?,
    modifier: Modifier = Modifier,
    unite: Unite = Unite.G,
) {
    val errorRes = error?.messageRes(unite)
    val errorMessage = errorRes?.let { stringResource(it) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                stringResource(
                    if (unite == Unite.CL) R.string.quantity_label_cl else R.string.quantity_label,
                ),
            )
        },
        singleLine = true,
        isError = errorRes != null,
        supportingText = errorRes?.let { res ->
            { ErrorMessage(res) }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
            .fillMaxWidth()
            .semantics { if (errorMessage != null) error(errorMessage) },
    )
}

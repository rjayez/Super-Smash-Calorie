package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
    SmashTextField(
        value = value,
        onValueChange = onValueChange,
        labelRes = if (unite == Unite.CL) R.string.quantity_label_cl else R.string.quantity_label,
        errorRes = error?.messageRes(unite),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier,
    )
}

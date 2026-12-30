package fr.rjayez.supersmashcalorie.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors

/** Champ commun : fond surface, coins 12 dp, contour 1 dp, focus accent et erreur ambre. */
@Composable
internal fun SmashTextField(
    value: String,
    onValueChange: (String) -> Unit,
    @StringRes labelRes: Int,
    modifier: Modifier = Modifier,
    @StringRes errorRes: Int? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingIcon: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true,
) {
    val errorMessage = errorRes?.let { stringResource(it) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        singleLine = singleLine,
        enabled = enabled,
        isError = errorRes != null,
        supportingText = errorRes?.let { res -> { ErrorMessage(res) } },
        keyboardOptions = keyboardOptions,
        trailingIcon = trailingIcon,
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = SmashColors.Texte,
            unfocusedTextColor = SmashColors.Texte,
            disabledTextColor = SmashColors.TexteDesactive,
            errorTextColor = SmashColors.Texte,
            cursorColor = MaterialTheme.colorScheme.primary,
            errorCursorColor = SmashColors.Ambre,
            focusedContainerColor = SmashColors.Surface,
            unfocusedContainerColor = SmashColors.Surface,
            disabledContainerColor = SmashColors.SurfaceHaute,
            errorContainerColor = SmashColors.Surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = SmashColors.Bordure,
            disabledBorderColor = SmashColors.Bordure,
            errorBorderColor = SmashColors.Ambre,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = SmashColors.TexteSecondaire,
            disabledLabelColor = SmashColors.TexteDesactive,
            errorLabelColor = SmashColors.Ambre,
            focusedSupportingTextColor = SmashColors.TexteSecondaire,
            unfocusedSupportingTextColor = SmashColors.TexteSecondaire,
            disabledSupportingTextColor = SmashColors.TexteDesactive,
            errorSupportingTextColor = SmashColors.Ambre,
            focusedTrailingIconColor = SmashColors.TexteSecondaire,
            unfocusedTrailingIconColor = SmashColors.TexteSecondaire,
            disabledTrailingIconColor = SmashColors.TexteDesactive,
            errorTrailingIconColor = SmashColors.Ambre,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .semantics { if (errorMessage != null) error(errorMessage) },
    )
}

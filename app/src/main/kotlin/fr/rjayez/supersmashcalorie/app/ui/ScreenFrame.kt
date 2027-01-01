package fr.rjayez.supersmashcalorie.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.theme.SkewedShape
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings

/** Bandeau de titre penché à 12° dans l'accent de la section, texte sombre en capitales. */
@Composable
internal fun SmashTitleBanner(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleLarge,
) {
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .background(MaterialTheme.colorScheme.primary, SkewedShape())
            .padding(start = 18.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text.uppercase(),
            style = style,
            color = MaterialTheme.colorScheme.onPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Cadre commun des écrans : bandeau de titre penché, zones sûres (encoche, barres système),
 * barre du bas optionnelle et retour visible des actions réussies.
 */
@Composable
internal fun SmashScreenFrame(
    titleRes: Int?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    feedback: ActionFeedback? = null,
    feedbackMessage: String? = null,
    feedbackActionRes: Int? = null,
    feedbackKey: Any? = null,
    onFeedbackAction: () -> Unit = {},
    onFeedbackShown: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val message = feedbackMessage ?: feedback?.let { stringResource(it.messageRes()) }
    val actionLabel = feedbackActionRes?.let { stringResource(it) }
    LaunchedEffect(message, actionLabel, feedbackKey) {
        if (message != null) {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = actionLabel,
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) onFeedbackAction()
            onFeedbackShown()
        }
    }
    Scaffold(
        modifier = modifier,
        containerColor = SmashColors.Fond,
        contentColor = SmashColors.Texte,
        topBar = {
            if (titleRes != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SmashColors.Fond)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = Spacings.sm, vertical = Spacings.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacings.xs),
                ) {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = stringResource(R.string.back_action),
                                tint = SmashColors.Texte,
                            )
                        }
                    }
                    SmashTitleBanner(text = stringResource(titleRes))
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SmashColors.TexteSecondaire,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    actions()
                }
            }
        },
        bottomBar = bottomBar,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    modifier = Modifier
                        .padding(horizontal = Spacings.md)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    shape = RoundedCornerShape(8.dp),
                    containerColor = SmashColors.SurfaceHaute,
                    contentColor = SmashColors.Texte,
                    actionColor = MaterialTheme.colorScheme.primary,
                    actionContentColor = MaterialTheme.colorScheme.primary,
                    dismissActionContentColor = SmashColors.TexteSecondaire,
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing,
        content = content,
    )
}

package fr.rjayez.supersmashcalorie.app.ui

import android.os.Build
import android.view.WindowManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import fr.rjayez.supersmashcalorie.app.ui.theme.Spacings

/**
 * Dialogue plein écran commun : flèche retour, bandeau de titre penché, contenu défilant
 * accessible quand le clavier s'ouvre, et pied d'actions dans la zone du pouce.
 */
@Composable
internal fun SmashFullScreenDialog(
    title: String,
    onDismiss: () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        val view = LocalView.current
        DisposableEffect(view) {
            val window = (view.parent as? DialogWindowProvider)?.window
            if (window != null) {
                window.attributes = window.attributes.apply {
                    width = WindowManager.LayoutParams.MATCH_PARENT
                    height = WindowManager.LayoutParams.MATCH_PARENT
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        // Sans ces attributs, la fenêtre reste sous la barre d'état alors que Compose
                        // la mesure en plein écran : le pied d'actions sort de l'écran.
                        fitInsetsTypes = 0
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    }
                }
            }
            onDispose {}
        }
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = SmashColors.Fond,
            contentColor = SmashColors.Texte,
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.TopCenter,
            ) {
            val compactHeight = maxHeight < 240.dp
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().fillMaxHeight(),
            ) {
                if (!compactHeight) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacings.sm, vertical = Spacings.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacings.sm),
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = stringResource(R.string.back_action),
                                tint = SmashColors.Texte,
                            )
                        }
                        SmashTitleBanner(text = title)
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = Spacings.md)
                        .padding(
                            top = if (compactHeight) 32.dp else 0.dp,
                            bottom = if (compactHeight) Spacings.xs else Spacings.sm,
                        ),
                    verticalArrangement = Arrangement.spacedBy(Spacings.sm),
                ) {
                    content()
                    if (compactHeight) {
                        HorizontalDivider(color = SmashColors.Bordure)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = Spacings.xs),
                            horizontalArrangement = Arrangement.spacedBy(Spacings.sm, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            content = actions,
                        )
                    }
                }
                if (!compactHeight) {
                    HorizontalDivider(color = SmashColors.Bordure)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Spacings.md, vertical = Spacings.sm),
                        horizontalArrangement = Arrangement.spacedBy(Spacings.sm, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        content = actions,
                    )
                }
            }
            }
        }
    }
}

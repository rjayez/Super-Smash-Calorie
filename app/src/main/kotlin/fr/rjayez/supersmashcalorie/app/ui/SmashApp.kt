package fr.rjayez.supersmashcalorie.app.ui

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.feature.add.AddScreen
import fr.rjayez.supersmashcalorie.app.feature.add.AddViewModel
import fr.rjayez.supersmashcalorie.app.feature.day.DayScreen
import fr.rjayez.supersmashcalorie.app.feature.day.DayViewModel
import fr.rjayez.supersmashcalorie.app.feature.profile.ProfileWeightScreen
import fr.rjayez.supersmashcalorie.app.feature.profile.ProfileWeightViewModel
import fr.rjayez.supersmashcalorie.app.feature.profile.PropositionAjustementPopup
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesScreen
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesViewModel
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsScreen
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsViewModel
import fr.rjayez.supersmashcalorie.app.ui.theme.BarlowCondensed
import fr.rjayez.supersmashcalorie.app.ui.theme.SectionAccent
import fr.rjayez.supersmashcalorie.app.ui.theme.SkewedShape
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashColors
import fr.rjayez.supersmashcalorie.app.ui.theme.SmashTheme
import fr.rjayez.supersmashcalorie.domain.Creneau

enum class AppDestination(
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    @StringRes val titleRes: Int,
) {
    DAY(R.string.tab_day, R.drawable.ic_tab_day, R.string.day_header_today),
    SAVED_MEALS(R.string.tab_saved_meals, R.drawable.ic_tab_saved_meals, R.string.tab_saved_meals),
    RECIPES(R.string.tab_recipes, R.drawable.ic_tab_recipes, R.string.tab_recipes),
    PROFILE_WEIGHT(R.string.tab_profile_weight, R.drawable.ic_tab_profile, R.string.tab_profile_weight),
}

internal fun accentFor(destination: AppDestination): SectionAccent = when (destination) {
    AppDestination.DAY -> SectionAccent.CYAN
    AppDestination.SAVED_MEALS -> SectionAccent.VERT
    AppDestination.RECIPES -> SectionAccent.ORANGE
    AppDestination.PROFILE_WEIGHT -> SectionAccent.VIOLET
}

private val NavLabelStyle = TextStyle(
    fontFamily = BarlowCondensed,
    fontWeight = FontWeight.ExtraBold,
    fontStyle = FontStyle.Italic,
    fontSize = 14.sp,
    lineHeight = 16.sp,
)

/** Hauteurs et tailles de la barre d'onglets, en portrait puis en paysage compact. */
private val NavBarHeight = 64.dp
private val NavBarLandscapeHeight = 48.dp
private val NavIconSize = 22.dp
private val NavPlusSize = 56.dp
private val NavPlusLandscapeSize = 48.dp

/** Barre d'onglets basse : quatre onglets et le « + » central rouge. */
@Composable
internal fun SmashNavigationBar(
    destination: AppDestination,
    onDestinationChange: (AppDestination) -> Unit,
    onAddClick: () -> Unit = {},
    showProfileBadge: Boolean = false,
) {
    // En paysage, la barre perd ses libellés et sa hauteur pour laisser plus de place au contenu.
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val showLabels = !landscape
    Column(modifier = Modifier.fillMaxWidth().background(SmashColors.Surface)) {
        HorizontalDivider(color = SmashColors.Bordure, thickness = 1.dp)
        Box(modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (landscape) NavBarLandscapeHeight else NavBarHeight),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TabItem(AppDestination.DAY, destination, onDestinationChange, showLabels)
                TabItem(AppDestination.SAVED_MEALS, destination, onDestinationChange, showLabels)
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.Center,
                ) {
                    SmashPlusButton(
                        onClick = onAddClick,
                        contentDescription = stringResource(R.string.add_action),
                        size = if (landscape) NavPlusLandscapeSize else NavPlusSize,
                    )
                }
                TabItem(AppDestination.RECIPES, destination, onDestinationChange, showLabels)
                TabItem(
                    item = AppDestination.PROFILE_WEIGHT,
                    destination = destination,
                    onDestinationChange = onDestinationChange,
                    showLabels = showLabels,
                    showBadge = showProfileBadge,
                )
            }
        }
    }
}

@Composable
private fun RowScope.TabItem(
    item: AppDestination,
    destination: AppDestination,
    onDestinationChange: (AppDestination) -> Unit,
    showLabels: Boolean,
    showBadge: Boolean = false,
) {
    val selected = destination == item
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val label = stringResource(item.labelRes)
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .selectable(
                selected = selected,
                onClick = { onDestinationChange(item) },
                role = Role.Tab,
            )
            // Sans libellé visible, l'onglet garde son nom pour TalkBack.
            .then(
                if (showLabels) Modifier else Modifier.semantics {
                    contentDescription = label
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Column(
                modifier = Modifier
                    .background(accent, SkewedShape())
                    .padding(horizontal = 10.dp, vertical = if (showLabels) 6.dp else 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TabIcon(
                    iconRes = item.iconRes,
                    tint = onAccent,
                    showBadge = showBadge,
                )
                if (showLabels) NavigationLabel(labelRes = item.labelRes, color = onAccent)
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TabIcon(
                    iconRes = item.iconRes,
                    tint = SmashColors.TexteDesactive,
                    showBadge = showBadge,
                )
                if (showLabels) NavigationLabel(labelRes = item.labelRes, color = SmashColors.TexteDesactive)
            }
        }
    }
}

/** Icône d'onglet avec la pastille violette de proposition en attente. */
@Composable
private fun TabIcon(
    @DrawableRes iconRes: Int,
    tint: Color,
    showBadge: Boolean,
) {
    Box {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(NavIconSize),
        )
        if (showBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .size(8.dp)
                    .background(SmashColors.AccentViolet, CircleShape),
            )
        }
    }
}

/** Libellé d'onglet qui réduit sa taille pour rester complet avec une grande police. */
@Composable
private fun NavigationLabel(@StringRes labelRes: Int, color: Color) {
    val text = stringResource(labelRes).uppercase()
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(contentAlignment = Alignment.Center) {
        val maxWidth = constraints.maxWidth
        val fontSize = remember(text, maxWidth, density.fontScale) {
            var size = NavLabelStyle.fontSize
            while (size.value > 5f) {
                val width = textMeasurer.measure(
                    text = text,
                    style = NavLabelStyle.copy(fontSize = size),
                    maxLines = 1,
                    softWrap = false,
                ).size.width
                if (width <= maxWidth) break
                size = (size.value * 0.9f).sp
            }
            size
        }
        Text(
            text = text,
            style = NavLabelStyle.copy(fontSize = fontSize),
            color = color,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
fun SmashApp(
    addViewModel: AddViewModel,
    dayViewModel: DayViewModel,
    savedMealsViewModel: SavedMealsViewModel,
    recipesViewModel: RecipesViewModel,
    profileWeightViewModel: ProfileWeightViewModel,
    scanPreview: (@Composable () -> Unit)? = null,
) {
    var destination by rememberSaveable { mutableStateOf(AppDestination.DAY) }
    var addOpen by rememberSaveable { mutableStateOf(false) }
    var startScanOnOpen by remember { mutableStateOf(false) }

    val dayState by dayViewModel.state.collectAsState()
    val addState by addViewModel.state.collectAsState()
    val savedMealsState by savedMealsViewModel.state.collectAsState()
    val recipesState by recipesViewModel.state.collectAsState()
    val profileWeightState by profileWeightViewModel.state.collectAsState()

    LaunchedEffect(destination, addOpen) {
        if (!addOpen && destination == AppDestination.DAY) dayViewModel.refresh()
    }

    val openAdd: (Creneau?) -> Unit = { creneau ->
        addViewModel.onOpen(creneau)
        startScanOnOpen = false
        addOpen = true
    }
    val openScan: () -> Unit = {
        addViewModel.onOpenForScan()
        startScanOnOpen = true
        addOpen = true
    }
    val closeAdd: () -> Unit = {
        addViewModel.onCancelAdd()
        addViewModel.onScanCancel()
        startScanOnOpen = false
        addOpen = false
        dayViewModel.refresh()
    }

    if (addOpen) {
        SmashTheme(accent = SectionAccent.CYAN) {
            SmashScreenFrame(
                titleRes = null,
                feedbackMessage = addState.feedback?.let { stringResource(it.messageRes()) },
                feedbackActionRes = if (addState.feedback != null) R.string.feedback_view_day else null,
                feedbackKey = addState.feedback,
                onFeedbackAction = {
                    destination = AppDestination.DAY
                    closeAdd()
                },
                onFeedbackShown = addViewModel::onFeedbackShown,
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    AddScreen(
                        state = addState,
                        onQueryChange = addViewModel::onQueryChange,
                        onAlimentClick = addViewModel::onAlimentClick,
                        onCreneauChange = addViewModel::onCreneauChange,
                        onUniteChange = addViewModel::onUniteChange,
                        onQuantityChange = addViewModel::onQuantityChange,
                        onConfirmAdd = addViewModel::onConfirmAdd,
                        onCancelAdd = addViewModel::onCancelAdd,
                        onPortionNomChange = addViewModel::onPortionNomChange,
                        onSavePortionPersonnelle = addViewModel::onSavePortionPersonnelle,
                        onScanClick = addViewModel::onScanClick,
                        onScanRetry = addViewModel::onScanRetry,
                        onScanCancel = addViewModel::onScanCancel,
                        onManualCodeClick = addViewModel::onManualCodeClick,
                        onManualCodeChange = addViewModel::onManualCodeChange,
                        onManualCodeConfirm = addViewModel::onManualCodeConfirm,
                        scanPreview = scanPreview,
                        onBack = closeAdd,
                        startScan = startScanOnOpen,
                        onStartScanHandled = { startScanOnOpen = false },
                    )
                }
            }
        }
    } else {
        val feedback = when (destination) {
            AppDestination.DAY -> dayState.feedback
            AppDestination.SAVED_MEALS -> savedMealsState.feedback
            AppDestination.RECIPES -> recipesState.feedback
            AppDestination.PROFILE_WEIGHT -> profileWeightState.feedback
        }
        val onFeedbackShown = when (destination) {
            AppDestination.DAY -> dayViewModel::onFeedbackShown
            AppDestination.SAVED_MEALS -> savedMealsViewModel::onFeedbackShown
            AppDestination.RECIPES -> recipesViewModel::onFeedbackShown
            AppDestination.PROFILE_WEIGHT -> profileWeightViewModel::onFeedbackShown
        }
        SmashTheme(accent = accentFor(destination)) {
            SmashScreenFrame(
                titleRes = destination.titleRes,
                subtitle = if (destination == AppDestination.DAY) formatDateJour(dayState.jour) else null,
                actions = {
                    if (destination == AppDestination.DAY) {
                        IconButton(onClick = openScan) {
                            Icon(
                                painter = painterResource(R.drawable.ic_scan),
                                contentDescription = stringResource(R.string.scan_action),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                },
                feedback = feedback,
                onFeedbackShown = onFeedbackShown,
                bottomBar = {
                    SmashNavigationBar(
                        destination = destination,
                        onDestinationChange = { nouvelle ->
                            if (nouvelle != destination) onFeedbackShown()
                            destination = nouvelle
                        },
                        onAddClick = { openAdd(null) },
                        showProfileBadge = profileWeightState.proposition != null &&
                            !profileWeightState.propositionPopupVisible,
                    )
                },
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    when (destination) {
                        AppDestination.DAY -> {
                            DayScreen(
                                state = dayState,
                                onEditClick = dayViewModel::onEditClick,
                                onEditQuantityChange = dayViewModel::onEditQuantityChange,
                                onEditConfirm = dayViewModel::onEditConfirm,
                                onEditCancel = dayViewModel::onEditCancel,
                                onDeleteClick = dayViewModel::onDeleteClick,
                                onAddClick = { creneau -> openAdd(creneau) },
                                onEditCreneauChange = dayViewModel::onEditCreneauChange,
                                onDeleteConfirm = dayViewModel::onDeleteConfirm,
                                onDeleteCancel = dayViewModel::onDeleteCancel,
                            )
                        }
                        AppDestination.SAVED_MEALS -> {
                            SavedMealsScreen(
                                state = savedMealsState,
                                onAddClick = savedMealsViewModel::onAddClick,
                                onAjouterClick = savedMealsViewModel::onAjouterClick,
                                onAjoutCreneauChange = savedMealsViewModel::onAjoutCreneauChange,
                                onAjoutConfirm = savedMealsViewModel::onAjoutConfirm,
                                onAjoutCancel = savedMealsViewModel::onAjoutCancel,
                                onEditClick = savedMealsViewModel::onEditClick,
                                onDeleteClick = savedMealsViewModel::onDeleteClick,
                                onEditorNomChange = savedMealsViewModel::onEditorNomChange,
                                onEditorQueryChange = savedMealsViewModel::onEditorQueryChange,
                                onEditorAlimentClick = savedMealsViewModel::onEditorAlimentClick,
                                onEditorQuantityChange = savedMealsViewModel::onEditorQuantityChange,
                                onEditorAddLigne = savedMealsViewModel::onEditorAddLigne,
                                onEditorLigneQuantiteChange = savedMealsViewModel::onEditorLigneQuantiteChange,
                                onEditorRemoveLigne = savedMealsViewModel::onEditorRemoveLigne,
                                onEditorConfirm = savedMealsViewModel::onEditorConfirm,
                                onEditorCancel = savedMealsViewModel::onEditorCancel,
                            )
                        }
                        AppDestination.RECIPES -> {
                            RecipesScreen(
                                state = recipesState,
                                onAddClick = recipesViewModel::onAddClick,
                                onRecetteClick = recipesViewModel::onRecetteClick,
                                onFicheClose = recipesViewModel::onFicheClose,
                                onAjouterClick = { recipesViewModel.onAjouterClick(it.recette) },
                                onAjoutCreneauChange = recipesViewModel::onAjoutCreneauChange,
                                onAjoutUniteChange = recipesViewModel::onAjoutUniteChange,
                                onAjoutQuantiteChange = recipesViewModel::onAjoutQuantiteChange,
                                onAjoutConfirm = recipesViewModel::onAjoutConfirm,
                                onAjoutCancel = recipesViewModel::onAjoutCancel,
                                onEditClick = { recipesViewModel.onEditClick(it.recette) },
                                onDeleteClick = { recipesViewModel.onDeleteClick(it.recette) },
                                onEditorNomChange = recipesViewModel::onEditorNomChange,
                                onEditorPoidsCuitChange = recipesViewModel::onEditorPoidsCuitChange,
                                onEditorNombrePartsChange = recipesViewModel::onEditorNombrePartsChange,
                                onEditorQueryChange = recipesViewModel::onEditorQueryChange,
                                onEditorAlimentClick = recipesViewModel::onEditorAlimentClick,
                                onEditorQuantityChange = recipesViewModel::onEditorQuantityChange,
                                onEditorAddIngredient = recipesViewModel::onEditorAddIngredient,
                                onEditorIngredientQuantiteChange = recipesViewModel::onEditorIngredientQuantiteChange,
                                onEditorRemoveIngredient = recipesViewModel::onEditorRemoveIngredient,
                                onEditorConfirm = recipesViewModel::onEditorConfirm,
                                onEditorCancel = recipesViewModel::onEditorCancel,
                            )
                        }
                        AppDestination.PROFILE_WEIGHT -> {
                            ProfileWeightScreen(
                                state = profileWeightState,
                                onSexeChange = profileWeightViewModel::onSexeChange,
                                onAgeChange = profileWeightViewModel::onAgeChange,
                                onTailleChange = profileWeightViewModel::onTailleChange,
                                onPoidsChange = profileWeightViewModel::onPoidsChange,
                                onEcartChange = profileWeightViewModel::onEcartChange,
                                onActiviteChange = profileWeightViewModel::onActiviteChange,
                                onSave = profileWeightViewModel::onSave,
                                onDatePeseeChange = profileWeightViewModel::onDatePeseeChange,
                                onPoidsPeseeChange = profileWeightViewModel::onPoidsPeseeChange,
                                onAjouterPesee = profileWeightViewModel::onAjouterPesee,
                                onAccepterProposition = profileWeightViewModel::onAccepterProposition,
                                onRefuserProposition = profileWeightViewModel::onRefuserProposition,
                            )
                        }
                    }
                }
            }
            val proposition = profileWeightState.proposition
            if (profileWeightState.propositionPopupVisible && proposition != null) {
                SmashTheme(accent = SectionAccent.VIOLET) {
                    PropositionAjustementPopup(
                        proposition = proposition,
                        onAccepter = profileWeightViewModel::onAccepterProposition,
                        onRefuser = profileWeightViewModel::onRefuserProposition,
                        onPlusTard = profileWeightViewModel::onPlusTardProposition,
                    )
                }
            }
        }
    }
}

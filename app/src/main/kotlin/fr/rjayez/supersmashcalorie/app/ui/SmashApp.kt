package fr.rjayez.supersmashcalorie.app.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import fr.rjayez.supersmashcalorie.app.R
import fr.rjayez.supersmashcalorie.app.feature.add.AddScreen
import fr.rjayez.supersmashcalorie.app.feature.add.AddViewModel
import fr.rjayez.supersmashcalorie.app.feature.day.DayScreen
import fr.rjayez.supersmashcalorie.app.feature.day.DayViewModel
import fr.rjayez.supersmashcalorie.app.feature.profile.ProfileWeightScreen
import fr.rjayez.supersmashcalorie.app.feature.profile.ProfileWeightViewModel
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesScreen
import fr.rjayez.supersmashcalorie.app.feature.recipes.RecipesViewModel
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsScreen
import fr.rjayez.supersmashcalorie.app.feature.savedmeals.SavedMealsViewModel

enum class AppDestination(
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    @StringRes val titleRes: Int,
) {
    DAY(R.string.tab_day, R.drawable.ic_tab_day, R.string.screen_day),
    ADD(R.string.tab_add, R.drawable.ic_tab_add, R.string.screen_add),
    SAVED_MEALS(R.string.tab_saved_meals, R.drawable.ic_tab_saved_meals, R.string.screen_saved_meals),
    RECIPES(R.string.tab_recipes, R.drawable.ic_tab_recipes, R.string.screen_recipes),
    PROFILE_WEIGHT(R.string.tab_profile_weight, R.drawable.ic_tab_profile, R.string.screen_profile_weight),
}

@Composable
internal fun SmashNavigationBar(
    destination: AppDestination,
    onDestinationChange: (AppDestination) -> Unit,
) {
    NavigationBar {
        AppDestination.entries.forEach { item ->
            NavigationBarItem(
                selected = destination == item,
                onClick = { onDestinationChange(item) },
                icon = {
                    Icon(
                        painter = painterResource(item.iconRes),
                        contentDescription = null,
                    )
                },
                label = { NavigationLabel(labelRes = item.labelRes) },
            )
        }
    }
}

/** Libellé d'onglet qui réduit sa taille pour rester complet avec une grande police. */
@Composable
private fun NavigationLabel(@StringRes labelRes: Int) {
    val text = stringResource(labelRes)
    val style = MaterialTheme.typography.labelMedium
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(contentAlignment = Alignment.Center) {
        val maxWidth = constraints.maxWidth
        val fontSize = remember(text, maxWidth, density.fontScale) {
            var size = style.fontSize
            while (size.value > 5f) {
                val width = textMeasurer.measure(
                    text = text,
                    style = style.copy(fontSize = size),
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
            style = style.copy(fontSize = fontSize),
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

    LaunchedEffect(destination) {
        if (destination == AppDestination.DAY) dayViewModel.refresh()
    }

    val dayState by dayViewModel.state.collectAsState()
    val addState by addViewModel.state.collectAsState()
    val savedMealsState by savedMealsViewModel.state.collectAsState()
    val recipesState by recipesViewModel.state.collectAsState()
    val profileWeightState by profileWeightViewModel.state.collectAsState()
    val feedback = when (destination) {
        AppDestination.DAY -> dayState.feedback
        AppDestination.ADD -> addState.feedback
        AppDestination.SAVED_MEALS -> savedMealsState.feedback
        AppDestination.RECIPES -> recipesState.feedback
        AppDestination.PROFILE_WEIGHT -> profileWeightState.feedback
    }
    val onFeedbackShown = when (destination) {
        AppDestination.DAY -> dayViewModel::onFeedbackShown
        AppDestination.ADD -> addViewModel::onFeedbackShown
        AppDestination.SAVED_MEALS -> savedMealsViewModel::onFeedbackShown
        AppDestination.RECIPES -> recipesViewModel::onFeedbackShown
        AppDestination.PROFILE_WEIGHT -> profileWeightViewModel::onFeedbackShown
    }

    SmashScreenFrame(
        titleRes = destination.titleRes,
        feedback = feedback,
        onFeedbackShown = onFeedbackShown,
        bottomBar = {
            SmashNavigationBar(
                destination = destination,
                onDestinationChange = { nouvelle ->
                    if (nouvelle != destination) onFeedbackShown()
                    destination = nouvelle
                },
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
                    )
                }
                AppDestination.ADD -> {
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
                    )
                }
            }
        }
    }
}

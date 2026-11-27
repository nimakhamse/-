package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.stringsFor
import com.example.presentation.navigation.AddRecipeRoute
import com.example.presentation.navigation.HomeRoute
import com.example.presentation.navigation.PantryRoute
import com.example.presentation.navigation.RecipeDetailRoute
import com.example.presentation.navigation.RecipesRoute
import com.example.presentation.navigation.SettingsRoute
import com.example.presentation.navigation.ShoppingRoute
import com.example.presentation.screens.AddRecipeScreen
import com.example.presentation.screens.HomeScreen
import com.example.presentation.screens.PantryScreen
import com.example.presentation.screens.RecipeDetailScreen
import com.example.presentation.screens.RecipesScreen
import com.example.presentation.screens.SettingsScreen
import com.example.presentation.screens.ShoppingScreen
import com.example.presentation.viewmodel.FeedbackMessage
import com.example.presentation.viewmodel.MainViewModel
import com.example.presentation.viewmodel.RecipeDetailViewModel
import com.example.presentation.viewmodel.UiFeedbackEvent
import com.example.ui.theme.MyPantryTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val container = (application as MyPantryApplication).container

    setContent {
      val mainViewModel: MainViewModel = viewModel(
        factory = MainViewModel.Factory(
          pantryRepository = container.pantryRepository,
          recipeRepository = container.recipeRepository,
          shoppingRepository = container.shoppingRepository,
          settingsRepository = container.settingsRepository,
          backupRepository = container.backupRepository,
          recommendationEngine = container.recommendationEngine,
        )
      )

      val settings by mainViewModel.settings.collectAsStateWithLifecycle()
      val strings = stringsFor(settings.language)
      val layoutDirection = if (settings.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

      CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection,
      ) {
        MyPantryTheme(themeMode = settings.themeMode) {
          MyPantryAppRoot(
            mainViewModel = mainViewModel,
            container = container,
          )
        }
      }
    }
  }
}

private data class TopLevelNavItem<T : Any>(
  val route: T,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
private fun MyPantryAppRoot(
  mainViewModel: MainViewModel,
  container: com.example.di.AppContainer,
) {
  val strings = LocalAppStrings.current
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = backStackEntry?.destination
  val snackbarHostState = remember { SnackbarHostState() }

  val homeState by mainViewModel.homeUiState.collectAsStateWithLifecycle()
  val pantryState by mainViewModel.pantryUiState.collectAsStateWithLifecycle()
  val recipesState by mainViewModel.recipesUiState.collectAsStateWithLifecycle()
  val shoppingItems by mainViewModel.shoppingItems.collectAsStateWithLifecycle()
  val settings by mainViewModel.settings.collectAsStateWithLifecycle()

  LaunchedEffect(mainViewModel, strings) {
    mainViewModel.events.collect { event ->
      when (event) {
        is UiFeedbackEvent.ShowMessage -> {
          val msg = when (event.messageKey) {
            FeedbackMessage.MOVED_TO_PANTRY -> strings.movedToPantryMsg
            FeedbackMessage.ADDED_TO_SHOPPING -> strings.addedToShoppingMsg
            FeedbackMessage.EXPORT_SUCCESS -> strings.backupSuccessExport
            FeedbackMessage.IMPORT_SUCCESS -> strings.backupSuccessImport
            FeedbackMessage.BACKUP_ERROR -> strings.backupError
            FeedbackMessage.RESET_DONE -> strings.resetDoneMsg
          }
          snackbarHostState.showSnackbar(msg)
        }
      }
    }
  }

  val topLevelItems = listOf(
    TopLevelNavItem(HomeRoute, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    TopLevelNavItem(PantryRoute, strings.navPantry, Icons.Filled.Inventory2, Icons.Outlined.Inventory2, "nav_pantry"),
    TopLevelNavItem(RecipesRoute, strings.navRecipes, Icons.Filled.RestaurantMenu, Icons.Outlined.RestaurantMenu, "nav_recipes"),
    TopLevelNavItem(ShoppingRoute, strings.navShopping, Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart, "nav_shopping"),
  )

  val showTopLevelNav = currentDestination?.let { dest ->
    dest.hasRoute<HomeRoute>() ||
      dest.hasRoute<PantryRoute>() ||
      dest.hasRoute<RecipesRoute>() ||
      dest.hasRoute<ShoppingRoute>()
  } ?: true

  fun navigateTopLevel(route: Any) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      bottomBar = {
        if (showTopLevelNav && !useNavRail) {
          NavigationBar {
            topLevelItems.forEach { item ->
              val selected = currentDestination?.hasRoute(item.route::class) == true
              NavigationBarItem(
                selected = selected,
                onClick = { navigateTopLevel(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (showTopLevelNav && useNavRail) {
          NavigationRail {
            topLevelItems.forEach { item ->
              val selected = currentDestination?.hasRoute(item.route::class) == true
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTopLevel(item.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = HomeRoute,
          modifier = Modifier.weight(1f),
        ) {
          composable<HomeRoute> {
            HomeScreen(
              uiState = homeState,
              onRecipeClick = { id -> navController.navigate(RecipeDetailRoute(id)) },
              onNavigatePantry = { navigateTopLevel(PantryRoute) },
              onNavigateShopping = { navigateTopLevel(ShoppingRoute) },
              onNavigateRecipes = { navigateTopLevel(RecipesRoute) },
              onNavigateSettings = { navController.navigate(SettingsRoute) },
            )
          }

          composable<PantryRoute> {
            PantryScreen(
              uiState = pantryState,
              onQueryChange = mainViewModel::setPantryQuery,
              onCategorySelect = mainViewModel::setPantryCategory,
              onSaveItem = mainViewModel::savePantryItem,
              onBulkAdd = mainViewModel::addBulkStaples,
              onDeleteItem = mainViewModel::deletePantryItem,
              onAdjustQuantity = mainViewModel::adjustPantryQuantity,
            )
          }

          composable<RecipesRoute> {
            RecipesScreen(
              uiState = recipesState,
              onQueryChange = mainViewModel::updateRecipeQuery,
              onUpdateFilter = mainViewModel::updateRecipeFilter,
              onRecipeClick = { id -> navController.navigate(RecipeDetailRoute(id)) },
              onAddRecipeClick = { navController.navigate(AddRecipeRoute) },
            )
          }

          composable<ShoppingRoute> {
            ShoppingScreen(
              items = shoppingItems,
              onAddItem = mainViewModel::addShoppingItem,
              onToggleChecked = mainViewModel::toggleShoppingItem,
              onDeleteItem = mainViewModel::deleteShoppingItem,
              onClearChecked = mainViewModel::clearCheckedShopping,
              onMoveCheckedToPantry = mainViewModel::moveCheckedToPantry,
            )
          }

          composable<RecipeDetailRoute> { entry ->
            val route = entry.toRoute<RecipeDetailRoute>()
            val detailViewModel: RecipeDetailViewModel = viewModel(
              key = "recipe_detail_${route.recipeId}",
              factory = RecipeDetailViewModel.Factory(
                recipeId = route.recipeId,
                recipeRepository = container.recipeRepository,
                pantryRepository = container.pantryRepository,
                shoppingRepository = container.shoppingRepository,
                recommendationEngine = container.recommendationEngine,
              ),
            )
            val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()
            val timers by detailViewModel.timers.collectAsStateWithLifecycle()

            LaunchedEffect(detailViewModel, strings) {
              detailViewModel.events.collect { msg ->
                if (msg == FeedbackMessage.ADDED_TO_SHOPPING) {
                  snackbarHostState.showSnackbar(strings.addedToShoppingMsg)
                }
              }
            }

            RecipeDetailScreen(
              uiState = detailState,
              timers = timers,
              onBack = { navController.popBackStack() },
              onChangeServings = detailViewModel::changeServings,
              onAddMissingToShopping = detailViewModel::addMissingToShoppingList,
              onToggleTimer = detailViewModel::toggleTimer,
              onResetTimer = detailViewModel::resetTimer,
              onDeleteCustomRecipe = {
                detailViewModel.deleteCustomRecipe {
                  navController.popBackStack()
                }
              },
            )
          }

          composable<AddRecipeRoute> {
            AddRecipeScreen(
              onBack = { navController.popBackStack() },
              onSaveRecipe = { recipe ->
                mainViewModel.addCustomRecipe(recipe) { createdId ->
                  navController.popBackStack()
                  navController.navigate(RecipeDetailRoute(createdId))
                }
              },
            )
          }

          composable<SettingsRoute> {
            SettingsScreen(
              settings = settings,
              onBack = { navController.popBackStack() },
              onThemeChange = mainViewModel::setThemeMode,
              onLanguageChange = mainViewModel::setLanguage,
              onUnitSystemChange = mainViewModel::setUnitSystem,
              onExportBackup = mainViewModel::exportBackup,
              onImportBackup = mainViewModel::importBackup,
              onResetDatabase = mainViewModel::resetDatabase,
            )
          }
        }
      }
    }
  }
}

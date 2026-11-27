package com.example.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.model.AppLanguage
import com.example.core.model.AppThemeMode
import com.example.core.model.Difficulty
import com.example.core.model.IngredientCategory
import com.example.core.model.MeasurementUnit
import com.example.core.model.UnitSystem
import com.example.domain.model.AppSettings
import com.example.domain.model.BulkStapleTemplate
import com.example.domain.model.PantryItem
import com.example.domain.model.PantryStats
import com.example.domain.model.Recipe
import com.example.domain.model.RecipeFilter
import com.example.domain.model.RecipeRecommendation
import com.example.domain.model.ShoppingItem
import com.example.domain.repository.BackupRepository
import com.example.domain.repository.PantryRepository
import com.example.domain.repository.RecipeRepository
import com.example.domain.repository.SettingsRepository
import com.example.domain.repository.ShoppingRepository
import com.example.domain.service.RecommendationEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiFeedbackEvent {
  data class ShowMessage(val messageKey: FeedbackMessage) : UiFeedbackEvent
}

enum class FeedbackMessage {
  MOVED_TO_PANTRY,
  ADDED_TO_SHOPPING,
  EXPORT_SUCCESS,
  IMPORT_SUCCESS,
  BACKUP_ERROR,
  RESET_DONE,
}

data class PantryUiState(
  val items: List<PantryItem> = emptyList(),
  val expiringSoonItems: List<PantryItem> = emptyList(),
  val searchQuery: String = "",
  val selectedCategory: IngredientCategory? = null,
)

data class RecipesUiState(
  val recommendations: List<RecipeRecommendation> = emptyList(),
  val filter: RecipeFilter = RecipeFilter(),
  val isLoading: Boolean = true,
)

data class HomeUiState(
  val topRecommendations: List<RecipeRecommendation> = emptyList(),
  val expiringSoonItems: List<PantryItem> = emptyList(),
  val stats: PantryStats = PantryStats(),
  val isLoading: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
  private val pantryRepository: PantryRepository,
  private val recipeRepository: RecipeRepository,
  private val shoppingRepository: ShoppingRepository,
  private val settingsRepository: SettingsRepository,
  private val backupRepository: BackupRepository,
  private val recommendationEngine: RecommendationEngine,
) : ViewModel() {

  private val _pantryQuery = MutableStateFlow("")
  private val _pantryCategory = MutableStateFlow<IngredientCategory?>(null)
  private val _recipeFilter = MutableStateFlow(RecipeFilter())
  private val _isSeeded = MutableStateFlow(false)

  private val _events = MutableSharedFlow<UiFeedbackEvent>()
  val events = _events.asSharedFlow()

  val settings: StateFlow<AppSettings> = settingsRepository.settings.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = AppSettings(),
  )

  private val allPantryItems = pantryRepository.observeAllItems().stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptyList(),
  )

  private val filteredPantryItems = combine(_pantryQuery, _pantryCategory) { query, cat ->
    query to cat
  }.flatMapLatest { (query, cat) ->
    pantryRepository.searchItems(query, cat)
  }

  val pantryUiState: StateFlow<PantryUiState> = combine(
    filteredPantryItems,
    allPantryItems,
    _pantryQuery,
    _pantryCategory,
  ) { filtered, all, query, cat ->
    val today = RecommendationEngine.currentEpochDay()
    val expiring = all.filter { item ->
      val exp = item.expiryEpochDay ?: return@filter false
      (exp - today) <= 3L
    }
    PantryUiState(
      items = filtered,
      expiringSoonItems = expiring,
      searchQuery = query,
      selectedCategory = cat,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = PantryUiState(),
  )

  private val allRecipes = recipeRepository.observeAllRecipes().stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptyList(),
  )

  private val ftsSearchedRecipes = _recipeFilter.flatMapLatest { filter ->
    if (filter.query.isBlank()) {
      recipeRepository.observeAllRecipes()
    } else {
      recipeRepository.searchRecipesFts(filter.query)
    }
  }

  val recipesUiState: StateFlow<RecipesUiState> = combine(
    ftsSearchedRecipes,
    allPantryItems,
    _recipeFilter,
    _isSeeded,
  ) { recipes, pantry, filter, seeded ->
    val today = RecommendationEngine.currentEpochDay()
    // Apply structured filters and recommendation scoring (query is already narrowed via FTS,
    // and engine also matches ingredient names when query matches ingredients).
    val scored = if (filter.query.isBlank()) {
      recommendationEngine.recommend(recipes, pantry, filter, today)
    } else {
      val allScored = recommendationEngine.recommend(
        recipes = allRecipes.value.ifEmpty { recipes },
        pantryItems = pantry,
        filter = filter,
        todayEpochDay = today,
      )
      val ftsIds = recipes.map { it.id }.toSet()
      val merged = (recommendationEngine.recommend(recipes, pantry, filter.copy(query = ""), today) +
        allScored.filter { it.recipe.id !in ftsIds })
        .distinctBy { it.recipe.id }
      merged
    }
    RecipesUiState(
      recommendations = scored,
      filter = filter,
      isLoading = !seeded && recipes.isEmpty(),
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = RecipesUiState(),
  )

  val homeUiState: StateFlow<HomeUiState> = combine(
    allRecipes,
    allPantryItems,
    _isSeeded,
  ) { recipes, pantry, seeded ->
    val today = RecommendationEngine.currentEpochDay()
    val allRecs = recommendationEngine.recommend(
      recipes = recipes,
      pantryItems = pantry,
      filter = RecipeFilter(),
      todayEpochDay = today,
    )
    val expiring = pantry.filter { item ->
      val exp = item.expiryEpochDay ?: return@filter false
      (exp - today) <= 3L
    }
    val cookableCount = allRecs.count { it.isCookable }
    HomeUiState(
      topRecommendations = allRecs.take(5),
      expiringSoonItems = expiring,
      stats = PantryStats(
        totalPantryItems = pantry.size,
        expiringSoonCount = expiring.size,
        cookableRecipesCount = cookableCount,
        totalRecipesCount = recipes.size,
      ),
      isLoading = !seeded && recipes.isEmpty(),
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = HomeUiState(),
  )

  val shoppingItems: StateFlow<List<ShoppingItem>> = shoppingRepository.observeAllItems().stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptyList(),
  )

  init {
    viewModelScope.launch {
      recipeRepository.ensureSeeded()
      _isSeeded.value = true
    }
  }

  fun setPantryQuery(query: String) {
    _pantryQuery.value = query
  }

  fun setPantryCategory(category: IngredientCategory?) {
    _pantryCategory.value = category
  }

  fun savePantryItem(item: PantryItem) {
    viewModelScope.launch {
      pantryRepository.upsertItem(item)
    }
  }

  fun addBulkStaples(templates: List<BulkStapleTemplate>) {
    viewModelScope.launch {
      val today = RecommendationEngine.currentEpochDay()
      val items = templates.map { t ->
        PantryItem(
          name = t.name,
          category = t.category,
          quantity = t.defaultQuantity,
          unit = t.defaultUnit,
          expiryEpochDay = t.defaultExpiryDays?.let { today + it },
          emoji = t.emoji,
        )
      }
      pantryRepository.insertItems(items)
    }
  }

  fun deletePantryItem(id: Long) {
    viewModelScope.launch {
      pantryRepository.deleteItem(id)
    }
  }

  fun adjustPantryQuantity(id: Long, delta: Double) {
    viewModelScope.launch {
      pantryRepository.adjustQuantity(id, delta)
    }
  }

  fun updateRecipeQuery(query: String) {
    _recipeFilter.value = _recipeFilter.value.copy(query = query)
  }

  fun updateRecipeFilter(transform: (RecipeFilter) -> RecipeFilter) {
    _recipeFilter.value = transform(_recipeFilter.value)
  }

  fun addCustomRecipe(recipe: Recipe, onCreated: (Long) -> Unit) {
    viewModelScope.launch {
      val id = recipeRepository.addCustomRecipe(recipe)
      onCreated(id)
    }
  }

  fun addShoppingItem(name: String, quantity: Double, unit: MeasurementUnit) {
    if (name.isBlank()) return
    viewModelScope.launch {
      shoppingRepository.addItem(
        ShoppingItem(
          name = name.trim(),
          quantity = quantity,
          unit = unit,
        )
      )
    }
  }

  fun toggleShoppingItem(id: Long, isChecked: Boolean) {
    viewModelScope.launch {
      shoppingRepository.toggleChecked(id, isChecked)
    }
  }

  fun deleteShoppingItem(id: Long) {
    viewModelScope.launch {
      shoppingRepository.deleteItem(id)
    }
  }

  fun clearCheckedShopping() {
    viewModelScope.launch {
      shoppingRepository.clearChecked()
    }
  }

  fun moveCheckedToPantry() {
    viewModelScope.launch {
      val count = shoppingRepository.moveCheckedToPantry()
      if (count > 0) {
        _events.emit(UiFeedbackEvent.ShowMessage(FeedbackMessage.MOVED_TO_PANTRY))
      }
    }
  }

  fun setThemeMode(mode: AppThemeMode) {
    viewModelScope.launch { settingsRepository.setThemeMode(mode) }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { settingsRepository.setLanguage(language) }
  }

  fun setUnitSystem(unitSystem: UnitSystem) {
    viewModelScope.launch { settingsRepository.setUnitSystem(unitSystem) }
  }

  fun exportBackup(uri: Uri) {
    viewModelScope.launch {
      val result = backupRepository.exportToUri(uri)
      _events.emit(
        UiFeedbackEvent.ShowMessage(
          if (result.isSuccess) FeedbackMessage.EXPORT_SUCCESS else FeedbackMessage.BACKUP_ERROR
        )
      )
    }
  }

  fun importBackup(uri: Uri) {
    viewModelScope.launch {
      val result = backupRepository.importFromUri(uri)
      _events.emit(
        UiFeedbackEvent.ShowMessage(
          if (result.isSuccess) FeedbackMessage.IMPORT_SUCCESS else FeedbackMessage.BACKUP_ERROR
        )
      )
    }
  }

  fun resetDatabase() {
    viewModelScope.launch {
      recipeRepository.resetToSeed()
      _events.emit(UiFeedbackEvent.ShowMessage(FeedbackMessage.RESET_DONE))
    }
  }

  class Factory(
    private val pantryRepository: PantryRepository,
    private val recipeRepository: RecipeRepository,
    private val shoppingRepository: ShoppingRepository,
    private val settingsRepository: SettingsRepository,
    private val backupRepository: BackupRepository,
    private val recommendationEngine: RecommendationEngine,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return MainViewModel(
        pantryRepository = pantryRepository,
        recipeRepository = recipeRepository,
        shoppingRepository = shoppingRepository,
        settingsRepository = settingsRepository,
        backupRepository = backupRepository,
        recommendationEngine = recommendationEngine,
      ) as T
    }
  }
}

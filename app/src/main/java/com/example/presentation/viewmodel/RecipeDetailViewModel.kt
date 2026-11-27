package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.RecipeRecommendation
import com.example.domain.repository.PantryRepository
import com.example.domain.repository.RecipeRepository
import com.example.domain.repository.ShoppingRepository
import com.example.domain.service.RecommendationEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StepTimerState(
  val totalSeconds: Int,
  val remainingSeconds: Int,
  val isRunning: Boolean = false,
  val isCompleted: Boolean = false,
)

data class RecipeDetailUiState(
  val recommendation: RecipeRecommendation? = null,
  val desiredServings: Int = 4,
  val isLoading: Boolean = true,
)

class RecipeDetailViewModel(
  private val recipeId: Long,
  private val recipeRepository: RecipeRepository,
  pantryRepository: PantryRepository,
  private val shoppingRepository: ShoppingRepository,
  private val recommendationEngine: RecommendationEngine,
) : ViewModel() {

  private val _desiredServings = MutableStateFlow<Int?>(null)
  private val _timers = MutableStateFlow<Map<Int, StepTimerState>>(emptyMap())
  val timers: StateFlow<Map<Int, StepTimerState>> = _timers.asStateFlow()

  private val timerJobs = mutableMapOf<Int, Job>()

  private val _events = MutableSharedFlow<FeedbackMessage>()
  val events = _events.asSharedFlow()

  val uiState: StateFlow<RecipeDetailUiState> = combine(
    recipeRepository.observeRecipeById(recipeId),
    pantryRepository.observeAllItems(),
    _desiredServings,
  ) { recipe, pantry, overrideServings ->
    if (recipe == null) {
      RecipeDetailUiState(recommendation = null, isLoading = false)
    } else {
      val rec = recommendationEngine.scoreRecipe(recipe, pantry)
      initTimersIfNeeded(recipe.steps.mapNotNull { step ->
        step.durationSeconds?.let { step.stepNumber to it }
      })
      RecipeDetailUiState(
        recommendation = rec,
        desiredServings = overrideServings ?: recipe.servings,
        isLoading = false,
      )
    }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = RecipeDetailUiState(),
  )

  private fun initTimersIfNeeded(timedSteps: List<Pair<Int, Int>>) {
    _timers.update { current ->
      val updated = current.toMutableMap()
      timedSteps.forEach { (stepNumber, seconds) ->
        if (!updated.containsKey(stepNumber) && seconds > 0) {
          updated[stepNumber] = StepTimerState(
            totalSeconds = seconds,
            remainingSeconds = seconds,
          )
        }
      }
      updated
    }
  }

  fun changeServings(delta: Int) {
    val current = uiState.value.desiredServings
    val next = (current + delta).coerceIn(1, 20)
    _desiredServings.value = next
  }

  fun toggleTimer(stepNumber: Int) {
    val current = _timers.value[stepNumber] ?: return
    if (current.isRunning) {
      pauseTimer(stepNumber)
    } else {
      startTimer(stepNumber)
    }
  }

  private fun startTimer(stepNumber: Int) {
    timerJobs[stepNumber]?.cancel()
    _timers.update { map ->
      val state = map[stepNumber] ?: return@update map
      val startingRemaining = if (state.remainingSeconds <= 0) state.totalSeconds else state.remainingSeconds
      map + (stepNumber to state.copy(remainingSeconds = startingRemaining, isRunning = true, isCompleted = false))
    }

    timerJobs[stepNumber] = viewModelScope.launch {
      while (true) {
        delay(1_000L)
        val current = _timers.value[stepNumber] ?: break
        if (!current.isRunning) break
        val next = (current.remainingSeconds - 1).coerceAtLeast(0)
        val done = next == 0
        _timers.update { map ->
          val st = map[stepNumber] ?: return@update map
          map + (stepNumber to st.copy(remainingSeconds = next, isRunning = !done, isCompleted = done))
        }
        if (done) break
      }
    }
  }

  private fun pauseTimer(stepNumber: Int) {
    timerJobs[stepNumber]?.cancel()
    _timers.update { map ->
      val state = map[stepNumber] ?: return@update map
      map + (stepNumber to state.copy(isRunning = false))
    }
  }

  fun resetTimer(stepNumber: Int) {
    timerJobs[stepNumber]?.cancel()
    _timers.update { map ->
      val state = map[stepNumber] ?: return@update map
      map + (stepNumber to state.copy(
        remainingSeconds = state.totalSeconds,
        isRunning = false,
        isCompleted = false,
      ))
    }
  }

  fun addMissingToShoppingList() {
    val rec = uiState.value.recommendation ?: return
    if (rec.missingIngredients.isEmpty()) return
    val scale = rec.recipe.servings.takeIf { it > 0 }?.let {
      uiState.value.desiredServings.toDouble() / it.toDouble()
    } ?: 1.0

    val scaledMissing = rec.missingIngredients.map { ing ->
      ing.copy(quantity = (ing.quantity * scale).coerceAtLeast(0.1))
    }
    viewModelScope.launch {
      shoppingRepository.addMissingIngredients(rec.recipe.id, scaledMissing)
      _events.emit(FeedbackMessage.ADDED_TO_SHOPPING)
    }
  }

  fun deleteCustomRecipe(onDeleted: () -> Unit) {
    viewModelScope.launch {
      recipeRepository.deleteCustomRecipe(recipeId)
      onDeleted()
    }
  }

  override fun onCleared() {
    super.onCleared()
    timerJobs.values.forEach { it.cancel() }
  }

  class Factory(
    private val recipeId: Long,
    private val recipeRepository: RecipeRepository,
    private val pantryRepository: PantryRepository,
    private val shoppingRepository: ShoppingRepository,
    private val recommendationEngine: RecommendationEngine,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return RecipeDetailViewModel(
        recipeId = recipeId,
        recipeRepository = recipeRepository,
        pantryRepository = pantryRepository,
        shoppingRepository = shoppingRepository,
        recommendationEngine = recommendationEngine,
      ) as T
    }
  }
}

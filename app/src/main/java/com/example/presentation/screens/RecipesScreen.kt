package com.example.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.localization.LocalAppStrings
import com.example.core.model.Difficulty
import com.example.core.util.PersianTextNormalizer
import com.example.domain.model.RecipeFilter
import com.example.presentation.components.EmptyStateView
import com.example.presentation.components.RecommendationRecipeCard
import com.example.presentation.viewmodel.RecipesUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
  uiState: RecipesUiState,
  onQueryChange: (String) -> Unit,
  onUpdateFilter: ((RecipeFilter) -> RecipeFilter) -> Unit,
  onRecipeClick: (Long) -> Unit,
  onAddRecipeClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val isPersian = strings.isPersian
  var showFilterSheet by remember { mutableStateOf(false) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = strings.recipesTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
        },
        actions = {
          IconButton(
            onClick = { showFilterSheet = true },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("recipes_filter_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.FilterList,
              contentDescription = strings.filterTitle,
            )
          }
        },
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = onAddRecipeClick,
        modifier = Modifier.testTag("add_custom_recipe_fab"),
      ) {
        Icon(
          imageVector = Icons.Filled.Add,
          contentDescription = strings.addCustomRecipe,
        )
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 720.dp),
      ) {
        OutlinedTextField(
          value = uiState.filter.query,
          onValueChange = onQueryChange,
          placeholder = { Text(strings.searchRecipesHint) },
          leadingIcon = {
            Icon(imageVector = Icons.Filled.Search, contentDescription = strings.searchRecipesHint)
          },
          trailingIcon = {
            if (uiState.filter.query.isNotEmpty()) {
              IconButton(onClick = { onQueryChange("") }) {
                Icon(imageVector = Icons.Filled.Clear, contentDescription = strings.cancel)
              }
            }
          },
          singleLine = true,
          shape = MaterialTheme.shapes.large,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("recipes_search_input"),
        )

        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            FilterChip(
              selected = uiState.filter.onlyCookable,
              onClick = { onUpdateFilter { it.copy(onlyCookable = !it.onlyCookable) } },
              label = { Text(strings.cookableOnly) },
            )
          }
          item {
            FilterChip(
              selected = uiState.filter.vegetarianOnly,
              onClick = { onUpdateFilter { it.copy(vegetarianOnly = !it.vegetarianOnly) } },
              label = { Text(strings.vegetarianOnly) },
            )
          }
          item {
            FilterChip(
              selected = uiState.filter.maxTotalTimeMinutes == 30,
              onClick = {
                onUpdateFilter {
                  it.copy(maxTotalTimeMinutes = if (it.maxTotalTimeMinutes == 30) null else 30)
                }
              },
              label = {
                val mins = PersianTextNormalizer.formatDurationMinutes(30, isPersian)
                Text("≤ $mins")
              },
            )
          }
          item {
            FilterChip(
              selected = uiState.filter.difficulty == Difficulty.EASY,
              onClick = {
                onUpdateFilter {
                  it.copy(difficulty = if (it.difficulty == Difficulty.EASY) null else Difficulty.EASY)
                }
              },
              label = { Text(if (isPersian) Difficulty.EASY.labelFa else Difficulty.EASY.labelEn) },
            )
          }
        }

        if (uiState.recommendations.isEmpty() && !uiState.isLoading) {
          EmptyStateView(
            title = strings.emptyRecipesTitle,
            subtitle = strings.emptyRecipesSubtitle,
            action = {
              OutlinedButton(
                onClick = { onUpdateFilter { RecipeFilter() } }
              ) {
                Text(strings.allCategories)
              }
            },
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp, top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(uiState.recommendations, key = { it.recipe.id }) { recommendation ->
              RecommendationRecipeCard(
                recommendation = recommendation,
                onClick = { onRecipeClick(recommendation.recipe.id) },
              )
            }
          }
        }
      }
    }
  }

  if (showFilterSheet) {
    RecipeFilterSheet(
      currentFilter = uiState.filter,
      onDismiss = { showFilterSheet = false },
      onApply = { updated ->
        onUpdateFilter { updated }
        showFilterSheet = false
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RecipeFilterSheet(
  currentFilter: RecipeFilter,
  onDismiss: () -> Unit,
  onApply: (RecipeFilter) -> Unit,
) {
  val strings = LocalAppStrings.current
  val isPersian = strings.isPersian

  var maxTime by remember { mutableStateOf(currentFilter.maxTotalTimeMinutes) }
  var vegetarianOnly by remember { mutableStateOf(currentFilter.vegetarianOnly) }
  var cookableOnly by remember { mutableStateOf(currentFilter.onlyCookable) }
  var difficulty by remember { mutableStateOf(currentFilter.difficulty) }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = strings.filterTitle,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      Text(text = strings.maxTimeLabel, style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf<Int?>(null, 30, 60, 120).forEach { limit ->
          FilterChip(
            selected = maxTime == limit,
            onClick = { maxTime = limit },
            label = {
              Text(
                if (limit == null) strings.anyTime
                else PersianTextNormalizer.formatDurationMinutes(limit, isPersian)
              )
            },
          )
        }
      }

      Text(text = strings.difficultyLabel, style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = difficulty == null,
          onClick = { difficulty = null },
          label = { Text(strings.allDifficulties) },
        )
        Difficulty.entries.forEach { d ->
          FilterChip(
            selected = difficulty == d,
            onClick = { difficulty = d },
            label = { Text(if (isPersian) d.labelFa else d.labelEn) },
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(text = strings.vegetarianOnly, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = vegetarianOnly, onCheckedChange = { vegetarianOnly = it })
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(text = strings.cookableOnly, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = cookableOnly, onCheckedChange = { cookableOnly = it })
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = {
            onApply(RecipeFilter(query = currentFilter.query))
          },
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize(),
        ) {
          Text(strings.allCategories)
        }
        Button(
          onClick = {
            onApply(
              currentFilter.copy(
                maxTotalTimeMinutes = maxTime,
                vegetarianOnly = vegetarianOnly,
                onlyCookable = cookableOnly,
                difficulty = difficulty,
              )
            )
          },
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize(),
        ) {
          Text(strings.save)
        }
      }
    }
  }
}

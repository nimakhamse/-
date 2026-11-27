package com.example.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.localization.LocalAppStrings
import com.example.core.model.Difficulty
import com.example.core.model.MeasurementUnit
import com.example.core.util.PersianTextNormalizer
import com.example.domain.model.Recipe
import com.example.domain.model.RecipeIngredient
import com.example.domain.model.RecipeStep

private data class DraftIngredient(
  val name: String = "",
  val quantity: String = "1",
  val unit: MeasurementUnit = MeasurementUnit.PIECE,
  val isEssential: Boolean = true,
)

private data class DraftStep(
  val instruction: String = "",
  val timerMinutes: String = "",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddRecipeScreen(
  onBack: () -> Unit,
  onSaveRecipe: (Recipe) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val isPersian = strings.isPersian

  var title by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var prepMinutes by remember { mutableStateOf("15") }
  var cookMinutes by remember { mutableStateOf("30") }
  var servings by remember { mutableStateOf("4") }
  var difficulty by remember { mutableStateOf(Difficulty.EASY) }
  var isVegetarian by remember { mutableStateOf(false) }

  val draftIngredients = remember { mutableStateListOf(DraftIngredient()) }
  val draftSteps = remember { mutableStateListOf(DraftStep()) }

  val canSave = title.isNotBlank() &&
    draftIngredients.any { it.name.isNotBlank() } &&
    draftSteps.any { it.instruction.isNotBlank() }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = strings.addCustomRecipe,
            fontWeight = FontWeight.Bold,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = strings.cancel,
            )
          }
        },
      )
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
          .widthIn(max = 720.dp)
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text(strings.recipeTitleField) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_recipe_title_input"),
        )

        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text(strings.recipeDescField) },
          maxLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = prepMinutes,
            onValueChange = { prepMinutes = it },
            label = { Text(strings.prepMinutesField) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = cookMinutes,
            onValueChange = { cookMinutes = it },
            label = { Text(strings.cookMinutesField) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = servings,
            onValueChange = { servings = it },
            label = { Text(strings.servingsLabel) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }

        Text(text = strings.difficultyLabel, style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
          Switch(checked = isVegetarian, onCheckedChange = { isVegetarian = it })
        }

        Text(
          text = strings.ingredientsSection,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )

        draftIngredients.forEachIndexed { index, ing ->
          Card(
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedTextField(
                  value = ing.name,
                  onValueChange = { draftIngredients[index] = ing.copy(name = it) },
                  label = { Text(strings.ingredientName) },
                  singleLine = true,
                  modifier = Modifier.weight(1.4f),
                )
                OutlinedTextField(
                  value = ing.quantity,
                  onValueChange = { draftIngredients[index] = ing.copy(quantity = it) },
                  label = { Text(strings.quantityLabel) },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                  singleLine = true,
                  modifier = Modifier.weight(0.7f),
                )
                if (draftIngredients.size > 1) {
                  IconButton(onClick = { draftIngredients.removeAt(index) }) {
                    Icon(
                      imageVector = Icons.Filled.Delete,
                      contentDescription = strings.delete,
                      tint = MaterialTheme.colorScheme.error,
                    )
                  }
                }
              }
              FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MeasurementUnit.entries.take(6).forEach { unit ->
                  FilterChip(
                    selected = ing.unit == unit,
                    onClick = { draftIngredients[index] = ing.copy(unit = unit) },
                    label = { Text(if (isPersian) unit.labelFa else unit.labelEn) },
                  )
                }
              }
              Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                  checked = ing.isEssential,
                  onCheckedChange = { draftIngredients[index] = ing.copy(isEssential = it) },
                )
                Text(text = strings.essentialTag, style = MaterialTheme.typography.bodySmall)
              }
            }
          }
        }

        OutlinedButton(
          onClick = { draftIngredients.add(DraftIngredient()) },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(imageVector = Icons.Filled.Add, contentDescription = null)
          Text(text = strings.addIngredientRow)
        }

        Text(
          text = strings.stepsSection,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )

        draftSteps.forEachIndexed { index, step ->
          Card(
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "${PersianTextNormalizer.formatInt(index + 1, isPersian)}",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                )
                if (draftSteps.size > 1) {
                  IconButton(onClick = { draftSteps.removeAt(index) }) {
                    Icon(
                      imageVector = Icons.Filled.Delete,
                      contentDescription = strings.delete,
                      tint = MaterialTheme.colorScheme.error,
                    )
                  }
                }
              }
              OutlinedTextField(
                value = step.instruction,
                onValueChange = { draftSteps[index] = step.copy(instruction = it) },
                label = { Text(strings.stepInstructionHint) },
                modifier = Modifier.fillMaxWidth(),
              )
              OutlinedTextField(
                value = step.timerMinutes,
                onValueChange = { draftSteps[index] = step.copy(timerMinutes = it) },
                label = { Text(strings.stepTimerMinutesHint) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }

        OutlinedButton(
          onClick = { draftSteps.add(DraftStep()) },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(imageVector = Icons.Filled.Add, contentDescription = null)
          Text(text = strings.addStepRow)
        }

        Button(
          onClick = {
            val recipe = Recipe(
              title = title.trim(),
              description = description.trim().ifBlank { strings.customTag },
              prepTimeMinutes = prepMinutes.toIntOrNull()?.coerceAtLeast(0) ?: 15,
              cookTimeMinutes = cookMinutes.toIntOrNull()?.coerceAtLeast(0) ?: 30,
              difficulty = difficulty,
              servings = servings.toIntOrNull()?.coerceIn(1, 20) ?: 4,
              tags = buildList {
                add(strings.customTag)
                if (isVegetarian) add(strings.vegetarianTag)
              },
              isVegetarian = isVegetarian,
              isCustom = true,
              ingredients = draftIngredients.filter { it.name.isNotBlank() }.mapIndexed { idx, d ->
                RecipeIngredient(
                  name = d.name.trim(),
                  quantity = d.quantity.toDoubleOrNull()?.takeIf { it > 0 } ?: 1.0,
                  unit = d.unit,
                  isEssential = d.isEssential,
                  isOptional = !d.isEssential,
                  sortOrder = idx,
                )
              },
              steps = draftSteps.filter { it.instruction.isNotBlank() }.mapIndexed { idx, s ->
                val mins = s.timerMinutes.toIntOrNull()?.takeIf { it > 0 }
                RecipeStep(
                  stepNumber = idx + 1,
                  instruction = s.instruction.trim(),
                  durationSeconds = mins?.times(60),
                )
              },
            )
            onSaveRecipe(recipe)
          },
          enabled = canSave,
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("save_custom_recipe_button"),
        ) {
          Text(text = strings.save)
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }
}

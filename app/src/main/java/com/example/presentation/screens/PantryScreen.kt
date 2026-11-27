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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.core.model.IngredientCategory
import com.example.core.model.MeasurementUnit
import com.example.core.util.PersianTextNormalizer
import com.example.data.seed.BulkStaplesCatalog
import com.example.domain.model.BulkStapleTemplate
import com.example.domain.model.PantryItem
import com.example.domain.service.RecommendationEngine
import com.example.presentation.components.EmptyStateView
import com.example.presentation.components.ExpiryStatusBadge
import com.example.presentation.viewmodel.PantryUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantryScreen(
  uiState: PantryUiState,
  onQueryChange: (String) -> Unit,
  onCategorySelect: (IngredientCategory?) -> Unit,
  onSaveItem: (PantryItem) -> Unit,
  onBulkAdd: (List<BulkStapleTemplate>) -> Unit,
  onDeleteItem: (Long) -> Unit,
  onAdjustQuantity: (Long, Double) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val isPersian = strings.isPersian

  var editingItem by remember { mutableStateOf<PantryItem?>(null) }
  var showAddSheet by remember { mutableStateOf(false) }
  var showBulkSheet by remember { mutableStateOf(false) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = strings.pantryTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
        },
        actions = {
          TextButton(
            onClick = { showBulkSheet = true },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("bulk_add_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.PlaylistAddCheck,
              contentDescription = strings.bulkAddTitle,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(text = strings.bulkAddTitle)
          }
        },
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          editingItem = null
          showAddSheet = true
        },
        modifier = Modifier.testTag("add_pantry_fab"),
      ) {
        Icon(
          imageVector = Icons.Filled.Add,
          contentDescription = strings.addIngredient,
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
          value = uiState.searchQuery,
          onValueChange = onQueryChange,
          placeholder = { Text(strings.searchPantryHint) },
          leadingIcon = {
            Icon(imageVector = Icons.Filled.Search, contentDescription = strings.searchPantryHint)
          },
          trailingIcon = {
            if (uiState.searchQuery.isNotEmpty()) {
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
            .testTag("pantry_search_input"),
        )

        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            FilterChip(
              selected = uiState.selectedCategory == null,
              onClick = { onCategorySelect(null) },
              label = { Text(strings.allCategories) },
            )
          }
          items(IngredientCategory.entries) { category ->
            FilterChip(
              selected = uiState.selectedCategory == category,
              onClick = {
                onCategorySelect(if (uiState.selectedCategory == category) null else category)
              },
              label = {
                Text("${category.defaultEmoji} ${if (isPersian) category.labelFa else category.labelEn}")
              },
            )
          }
        }

        if (uiState.items.isEmpty()) {
          EmptyStateView(
            title = strings.emptyPantryTitle,
            subtitle = strings.emptyPantrySubtitle,
            action = {
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { showBulkSheet = true }) {
                  Text(strings.bulkAddTitle)
                }
                OutlinedButton(
                  onClick = {
                    editingItem = null
                    showAddSheet = true
                  }
                ) {
                  Text(strings.addIngredient)
                }
              }
            },
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp, top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(uiState.items, key = { it.id }) { item ->
              PantryItemCard(
                item = item,
                onEdit = {
                  editingItem = item
                  showAddSheet = true
                },
                onDelete = { onDeleteItem(item.id) },
                onIncrement = { onAdjustQuantity(item.id, stepDelta(item.unit)) },
                onDecrement = { onAdjustQuantity(item.id, -stepDelta(item.unit)) },
              )
            }
          }
        }
      }
    }
  }

  if (showAddSheet) {
    AddEditPantrySheet(
      initialItem = editingItem,
      onDismiss = { showAddSheet = false },
      onSave = { item ->
        onSaveItem(item)
        showAddSheet = false
      },
    )
  }

  if (showBulkSheet) {
    BulkAddPantrySheet(
      onDismiss = { showBulkSheet = false },
      onConfirm = { selected ->
        onBulkAdd(selected)
        showBulkSheet = false
      },
    )
  }
}

private fun stepDelta(unit: MeasurementUnit): Double = when (unit) {
  MeasurementUnit.GRAM, MeasurementUnit.MILLILITER -> 50.0
  MeasurementUnit.KILOGRAM, MeasurementUnit.LITER -> 0.5
  else -> 1.0
}

@Composable
private fun PantryItemCard(
  item: PantryItem,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onIncrement: () -> Unit,
  onDecrement: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val isPersian = strings.isPersian
  val unitLabel = if (isPersian) item.unit.labelFa else item.unit.labelEn
  val catLabel = if (isPersian) item.category.labelFa else item.category.labelEn

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("pantry_item_${item.id}"),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ),
    shape = MaterialTheme.shapes.medium,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = item.emoji,
            style = MaterialTheme.typography.headlineSmall,
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = item.name,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = catLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          ExpiryStatusBadge(expiryEpochDay = item.expiryEpochDay)
        }
      }

      Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onDecrement,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Filled.Remove,
              contentDescription = strings.quantityLabel,
              modifier = Modifier.size(18.dp),
            )
          }
          Text(
            text = "${PersianTextNormalizer.formatNumber(item.quantity, isPersian)} $unitLabel",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
          )
          IconButton(
            onClick = onIncrement,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = strings.quantityLabel,
              modifier = Modifier.size(18.dp),
            )
          }
        }
        Row {
          IconButton(
            onClick = onEdit,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = strings.editIngredient,
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Filled.Delete,
              contentDescription = strings.delete,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddEditPantrySheet(
  initialItem: PantryItem?,
  onDismiss: () -> Unit,
  onSave: (PantryItem) -> Unit,
) {
  val strings = LocalAppStrings.current
  val isPersian = strings.isPersian
  val today = RecommendationEngine.currentEpochDay()

  var name by remember { mutableStateOf(initialItem?.name ?: "") }
  var category by remember { mutableStateOf(initialItem?.category ?: IngredientCategory.VEGETABLES) }
  var quantityText by remember { mutableStateOf(initialItem?.quantity?.toString() ?: "1") }
  var unit by remember { mutableStateOf(initialItem?.unit ?: MeasurementUnit.PIECE) }
  var emoji by remember { mutableStateOf(initialItem?.emoji ?: category.defaultEmoji) }
  var expiryDays by remember {
    mutableStateOf(initialItem?.expiryEpochDay?.let { (it - today).toInt() })
  }

  val emojiChoices = listOf("🧅", "🍅", "🥔", "🥬", "🍗", "🥩", "🥚", "🧀", "🍚", "🫘", "🌺", "🫒", "🍋", "🧺")

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = if (initialItem == null) strings.addIngredient else strings.editIngredient,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text(strings.ingredientName) },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("pantry_name_field"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = quantityText,
          onValueChange = { quantityText = it },
          label = { Text(strings.quantityLabel) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }

      Text(text = strings.unitLabel, style = MaterialTheme.typography.labelLarge)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        MeasurementUnit.entries.forEach { u ->
          FilterChip(
            selected = unit == u,
            onClick = { unit = u },
            label = { Text(if (isPersian) u.labelFa else u.labelEn) },
          )
        }
      }

      Text(text = strings.categoryLabel, style = MaterialTheme.typography.labelLarge)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        IngredientCategory.entries.forEach { cat ->
          FilterChip(
            selected = category == cat,
            onClick = {
              category = cat
              if (initialItem == null) emoji = cat.defaultEmoji
            },
            label = { Text("${cat.defaultEmoji} ${if (isPersian) cat.labelFa else cat.labelEn}") },
          )
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        emojiChoices.forEach { e ->
          FilterChip(
            selected = emoji == e,
            onClick = { emoji = e },
            label = { Text(e) },
          )
        }
      }

      Text(text = strings.expiryLabel, style = MaterialTheme.typography.labelLarge)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        val options = listOf<Int?>(null, 2, 3, 7, 14, 30)
        options.forEach { d ->
          FilterChip(
            selected = expiryDays == d,
            onClick = { expiryDays = d },
            label = {
              Text(
                if (d == null) strings.noExpiry
                else "${PersianTextNormalizer.formatInt(d, isPersian)} ${strings.daysLater}"
              )
            },
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize(),
        ) {
          Text(strings.cancel)
        }
        Button(
          onClick = {
            val qty = quantityText.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1.0
            if (name.isNotBlank()) {
              onSave(
                PantryItem(
                  id = initialItem?.id ?: 0L,
                  name = name.trim(),
                  category = category,
                  quantity = qty,
                  unit = unit,
                  expiryEpochDay = expiryDays?.let { today + it },
                  emoji = emoji,
                  createdAt = initialItem?.createdAt ?: System.currentTimeMillis(),
                )
              )
            }
          },
          enabled = name.isNotBlank(),
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("save_pantry_button"),
        ) {
          Text(strings.save)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun BulkAddPantrySheet(
  onDismiss: () -> Unit,
  onConfirm: (List<BulkStapleTemplate>) -> Unit,
) {
  val strings = LocalAppStrings.current
  val selected = remember { mutableStateListOf<BulkStapleTemplate>() }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = strings.bulkAddTitle,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = strings.bulkAddSubtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        BulkStaplesCatalog.staples.forEach { template ->
          val isSelected = template in selected
          FilterChip(
            selected = isSelected,
            onClick = {
              if (isSelected) selected.remove(template) else selected.add(template)
            },
            label = { Text("${template.emoji} ${template.name}") },
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize(),
        ) {
          Text(strings.cancel)
        }
        Button(
          onClick = { onConfirm(selected.toList()) },
          enabled = selected.isNotEmpty(),
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("confirm_bulk_add_button"),
        ) {
          Text(strings.addSelectedToPantry)
        }
      }
    }
  }
}

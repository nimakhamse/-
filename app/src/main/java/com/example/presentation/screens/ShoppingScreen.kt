package com.example.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.localization.LocalAppStrings
import com.example.core.model.MeasurementUnit
import com.example.core.util.PersianTextNormalizer
import com.example.domain.model.ShoppingItem
import com.example.presentation.components.EmptyStateView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingScreen(
  items: List<ShoppingItem>,
  onAddItem: (String, Double, MeasurementUnit) -> Unit,
  onToggleChecked: (Long, Boolean) -> Unit,
  onDeleteItem: (Long) -> Unit,
  onClearChecked: () -> Unit,
  onMoveCheckedToPantry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val isPersian = strings.isPersian
  var newItemName by remember { mutableStateOf("") }
  var selectedUnit by remember { mutableStateOf(MeasurementUnit.PIECE) }
  val checkedCount = items.count { it.isChecked }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = strings.shoppingTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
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
          .widthIn(max = 720.dp),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = newItemName,
            onValueChange = { newItemName = it },
            placeholder = { Text(strings.addShoppingHint) },
            singleLine = true,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
              .weight(1f)
              .testTag("shopping_add_input"),
          )
          FilledIconButton(
            onClick = {
              if (newItemName.isNotBlank()) {
                onAddItem(newItemName.trim(), 1.0, selectedUnit)
                newItemName = ""
              }
            },
            enabled = newItemName.isNotBlank(),
            modifier = Modifier
              .size(52.dp)
              .testTag("shopping_add_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = strings.addIngredient,
            )
          }
        }

        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          items(MeasurementUnit.entries) { unit ->
            FilterChip(
              selected = selectedUnit == unit,
              onClick = { selectedUnit = unit },
              label = { Text(if (isPersian) unit.labelFa else unit.labelEn) },
            )
          }
        }

        if (checkedCount > 0) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onMoveCheckedToPantry,
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("move_to_pantry_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.DriveFileMove,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(text = strings.moveCheckedToPantry)
            }
            OutlinedButton(
              onClick = onClearChecked,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text(text = strings.clearChecked)
            }
          }
        }

        if (items.isEmpty()) {
          EmptyStateView(
            title = strings.emptyShoppingTitle,
            subtitle = strings.emptyShoppingSubtitle,
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(items, key = { it.id }) { item ->
              val unitLabel = if (isPersian) item.unit.labelFa else item.unit.labelEn
              Card(
                colors = CardDefaults.cardColors(
                  containerColor = if (item.isChecked) {
                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
                  } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                  },
                ),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.testTag("shopping_item_${item.id}"),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Checkbox(
                    checked = item.isChecked,
                    onCheckedChange = { checked -> onToggleChecked(item.id, checked) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = item.name,
                      style = MaterialTheme.typography.bodyLarge,
                      fontWeight = FontWeight.SemiBold,
                      textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                    )
                    Text(
                      text = "${PersianTextNormalizer.formatNumber(item.quantity, isPersian)} $unitLabel",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  IconButton(
                    onClick = { onDeleteItem(item.id) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Delete,
                      contentDescription = strings.delete,
                      tint = MaterialTheme.colorScheme.error,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

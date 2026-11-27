package com.example.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.localization.LocalAppStrings
import com.example.core.util.PersianTextNormalizer
import com.example.presentation.components.RecommendationRecipeCard
import com.example.presentation.components.StatsMetricCard
import com.example.presentation.viewmodel.HomeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  uiState: HomeUiState,
  onRecipeClick: (Long) -> Unit,
  onNavigatePantry: () -> Unit,
  onNavigateShopping: () -> Unit,
  onNavigateRecipes: () -> Unit,
  onNavigateSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val isPersian = strings.isPersian

  Column(modifier = modifier.fillMaxSize()) {
    TopAppBar(
      title = {
        Text(
          text = strings.appName,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
      },
      actions = {
        IconButton(
          onClick = onNavigateSettings,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("settings_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Settings,
            contentDescription = strings.settingsTitle,
          )
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.background,
      ),
    )

    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(176.dp)
              .clip(MaterialTheme.shapes.large),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_hero_kitchen),
              contentDescription = strings.appName,
              contentScale = ContentScale.Crop,
              modifier = Modifier.matchParentSize(),
            )
            Box(
              modifier = Modifier
                .matchParentSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.75f))
                  )
                )
            )
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              shape = RoundedCornerShape(50),
              modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp),
            ) {
              Text(
                text = strings.offlineBadge,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
            Column(
              modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = strings.homeGreeting,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = strings.homeSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f),
              )
            }
          }
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            StatsMetricCard(
              title = strings.pantryItemsCountLabel,
              value = PersianTextNormalizer.formatInt(uiState.stats.totalPantryItems, isPersian),
              icon = Icons.Filled.Inventory2,
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier
                .weight(1f)
                .testTag("stat_pantry_card"),
              onClick = onNavigatePantry,
            )
            StatsMetricCard(
              title = strings.cookableRecipesCountLabel,
              value = PersianTextNormalizer.formatInt(uiState.stats.cookableRecipesCount, isPersian),
              icon = Icons.Filled.Restaurant,
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier
                .weight(1f)
                .testTag("stat_cookable_card"),
              onClick = onNavigateRecipes,
            )
            StatsMetricCard(
              title = strings.expiringSoonCountLabel,
              value = PersianTextNormalizer.formatInt(uiState.stats.expiringSoonCount, isPersian),
              icon = Icons.Filled.Warning,
              containerColor = MaterialTheme.colorScheme.tertiaryContainer,
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier
                .weight(1f)
                .testTag("stat_expiring_card"),
              onClick = onNavigatePantry,
            )
          }
        }

        if (uiState.expiringSoonItems.isNotEmpty()) {
          item {
            Card(
              onClick = onNavigatePantry,
              colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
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
                Icon(
                  imageVector = Icons.Filled.Warning,
                  contentDescription = strings.expiringAlertTitle,
                  modifier = Modifier.size(28.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = strings.expiringAlertTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = uiState.expiringSoonItems.take(4).joinToString("، ") { "${it.emoji} ${it.name}" },
                    style = MaterialTheme.typography.bodySmall,
                  )
                }
              }
            }
          }
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            FilledTonalButton(
              onClick = onNavigatePantry,
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("quick_pantry_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Inventory2,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(text = strings.goToPantry)
            }
            FilledTonalButton(
              onClick = onNavigateShopping,
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("quick_shopping_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.ShoppingCart,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(text = strings.goToShopping)
            }
          }
        }

        item {
          Text(
            text = strings.todayTopRecommendations,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
        }

        items(uiState.topRecommendations, key = { it.recipe.id }) { recommendation ->
          RecommendationRecipeCard(
            recommendation = recommendation,
            onClick = { onRecipeClick(recommendation.recipe.id) },
          )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
      }
    }
  }
}

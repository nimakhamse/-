package com.example.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import com.example.presentation.components.MatchScorePill
import com.example.presentation.viewmodel.RecipeDetailUiState
import com.example.presentation.viewmodel.StepTimerState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipeDetailScreen(
  uiState: RecipeDetailUiState,
  timers: Map<Int, StepTimerState>,
  onBack: () -> Unit,
  onChangeServings: (Int) -> Unit,
  onAddMissingToShopping: () -> Unit,
  onToggleTimer: (Int) -> Unit,
  onResetTimer: (Int) -> Unit,
  onDeleteCustomRecipe: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val isPersian = strings.isPersian
  val recommendation = uiState.recommendation

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = recommendation?.recipe?.let {
              if (isPersian || it.titleEn.isBlank()) it.title else it.titleEn
            } ?: "",
            maxLines = 1,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("detail_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = strings.cancel,
            )
          }
        },
        actions = {
          if (recommendation?.recipe?.isCustom == true) {
            IconButton(
              onClick = onDeleteCustomRecipe,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = strings.delete,
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        },
      )
    },
  ) { innerPadding ->
    if (recommendation == null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        Text(text = strings.emptyRecipesTitle)
      }
      return@Scaffold
    }

    val recipe = recommendation.recipe
    val scaleFactor = if (recipe.servings > 0) {
      uiState.desiredServings.toDouble() / recipe.servings.toDouble()
    } else 1.0
    val matchedSet = recommendation.matchedIngredients.map { it.ingredient.id }.toSet()
    val coverRes = if (recipe.imageKey == "stew") R.drawable.img_hero_kitchen else R.drawable.img_persian_feast

    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(190.dp)
              .clip(MaterialTheme.shapes.large),
          ) {
            Image(
              painter = painterResource(id = coverRes),
              contentDescription = recipe.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.matchParentSize(),
            )
            Box(
              modifier = Modifier
                .matchParentSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.1f), Color.Black.copy(alpha = 0.72f))
                  )
                )
            )
            MatchScorePill(
              percentage = recommendation.matchPercentage,
              isCookable = recommendation.isCookable,
              modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp),
            )
            Column(
              modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = if (isPersian || recipe.titleEn.isBlank()) recipe.title else recipe.titleEn,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = recipe.description,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f),
              )
            }
          }
        }

        item {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerHigh,
              shape = RoundedCornerShape(10.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.AccessTime,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                  tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = PersianTextNormalizer.formatDurationMinutes(recipe.totalTimeMinutes, isPersian),
                  style = MaterialTheme.typography.labelMedium,
                )
              }
            }
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerHigh,
              shape = RoundedCornerShape(10.dp),
            ) {
              Text(
                text = if (isPersian) recipe.difficulty.labelFa else recipe.difficulty.labelEn,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
            recipe.tags.forEach { tag ->
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = RoundedCornerShape(10.dp),
              ) {
                Text(
                  text = tag,
                  style = MaterialTheme.typography.labelMedium,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
              }
            }
          }
        }

        item {
          Card(
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            shape = MaterialTheme.shapes.medium,
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = strings.servingsLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedIconButton(
                  onClick = { onChangeServings(-1) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(imageVector = Icons.Filled.Remove, contentDescription = "-")
                }
                Text(
                  text = PersianTextNormalizer.formatInt(uiState.desiredServings, isPersian),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                OutlinedIconButton(
                  onClick = { onChangeServings(1) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(imageVector = Icons.Filled.Add, contentDescription = "+")
                }
              }
            }
          }
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.ingredientsSection,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
            )
            if (recommendation.missingIngredients.isNotEmpty()) {
              FilledTonalButton(
                onClick = onAddMissingToShopping,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("add_missing_to_shopping_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.AddShoppingCart,
                  contentDescription = strings.addMissingToShopping,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(text = strings.addMissingToShopping)
              }
            }
          }
        }

        items(recipe.ingredients, key = { it.id }) { ing ->
          val isAvailable = ing.id in matchedSet
          val scaledQty = ing.quantity * scaleFactor
          val unitText = if (isPersian) ing.unit.labelFa else ing.unit.labelEn
          Surface(
            color = if (isAvailable) {
              MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
              MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
            },
            shape = MaterialTheme.shapes.medium,
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = if (isAvailable) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = if (isAvailable) strings.availableTag else strings.missingTag,
                tint = if (isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = ing.name,
                  style = MaterialTheme.typography.bodyLarge,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = if (ing.isOptional) strings.optionalTag else strings.essentialTag,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = "${PersianTextNormalizer.formatNumber(scaledQty, isPersian)} $unitText",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
              )
              Surface(
                color = if (isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                contentColor = if (isAvailable) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onTertiary,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = if (isAvailable) strings.availableTag else strings.missingTag,
                  style = MaterialTheme.typography.labelSmall,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = strings.stepsSection,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
        }

        items(recipe.steps, key = { it.id }) { step ->
          val timerState = timers[step.stepNumber]
          Card(
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            shape = MaterialTheme.shapes.medium,
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Surface(
                  color = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  shape = CircleShape,
                  modifier = Modifier.size(30.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = PersianTextNormalizer.formatInt(step.stepNumber, isPersian),
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
                Text(
                  text = step.instruction,
                  style = MaterialTheme.typography.bodyLarge,
                  modifier = Modifier.weight(1f),
                )
              }

              if (timerState != null) {
                val progress = if (timerState.totalSeconds > 0) {
                  (timerState.totalSeconds - timerState.remainingSeconds).toFloat() / timerState.totalSeconds.toFloat()
                } else 0f

                Surface(
                  color = if (timerState.isCompleted) {
                    MaterialTheme.colorScheme.primaryContainer
                  } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                  },
                  shape = RoundedCornerShape(14.dp),
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Filled.Timer,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                          text = if (timerState.isCompleted) {
                            strings.timerDone
                          } else {
                            PersianTextNormalizer.formatTimer(timerState.remainingSeconds, isPersian)
                          },
                          style = MaterialTheme.typography.titleMedium,
                          fontWeight = FontWeight.Bold,
                        )
                      }
                      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                          onClick = { onToggleTimer(step.stepNumber) },
                          modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("step_timer_toggle_${step.stepNumber}"),
                        ) {
                          Icon(
                            imageVector = if (timerState.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (timerState.isRunning) strings.timerPause else strings.timerStart,
                            modifier = Modifier.size(18.dp),
                          )
                          Spacer(modifier = Modifier.size(4.dp))
                          Text(text = if (timerState.isRunning) strings.timerPause else strings.timerStart)
                        }
                        IconButton(
                          onClick = { onResetTimer(step.stepNumber) },
                          modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                          Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = strings.timerReset,
                          )
                        }
                      }
                    }
                    LinearProgressIndicator(
                      progress = { progress },
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    )
                  }
                }
              }
            }
          }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
      }
    }
  }
}

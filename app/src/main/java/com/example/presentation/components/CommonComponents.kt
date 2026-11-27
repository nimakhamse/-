package com.example.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.localization.LocalAppStrings
import com.example.core.util.PersianTextNormalizer
import com.example.domain.model.RecipeRecommendation
import com.example.domain.service.RecommendationEngine

@Composable
fun StatsMetricCard(
  title: String,
  value: String,
  icon: ImageVector,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
) {
  Card(
    modifier = modifier,
    onClick = onClick ?: {},
    enabled = onClick != null,
    colors = CardDefaults.cardColors(
      containerColor = containerColor,
      contentColor = contentColor,
      disabledContainerColor = containerColor,
      disabledContentColor = contentColor,
    ),
    shape = MaterialTheme.shapes.medium,
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecommendationRecipeCard(
  recommendation: RecipeRecommendation,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val recipe = recommendation.recipe
  val isPersian = strings.isPersian
  val coverRes = if (recipe.imageKey == "stew") R.drawable.img_hero_kitchen else R.drawable.img_persian_feast

  Card(
    onClick = onClick,
    modifier = modifier
      .fillMaxWidth()
      .testTag("recipe_card_${recipe.id}"),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    shape = MaterialTheme.shapes.large,
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(132.dp),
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
                colors = listOf(Color.Black.copy(alpha = 0.15f), Color.Black.copy(alpha = 0.65f))
              )
            )
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .align(Alignment.TopStart),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          MatchScorePill(
            percentage = recommendation.matchPercentage,
            isCookable = recommendation.isCookable,
          )
          if (recommendation.expiringMatchedCount > 0) {
            Surface(
              color = MaterialTheme.colorScheme.tertiaryContainer,
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
              shape = CircleShape,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Warning,
                  contentDescription = strings.expiringSoonCountLabel,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = PersianTextNormalizer.formatInt(recommendation.expiringMatchedCount, isPersian),
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }

        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
          Text(
            text = if (isPersian || recipe.titleEn.isBlank()) recipe.title else recipe.titleEn,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = recipe.description,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.AccessTime,
              contentDescription = strings.prepAndCookTime,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = PersianTextNormalizer.formatDurationMinutes(recipe.totalTimeMinutes, isPersian),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = if (isPersian) recipe.difficulty.labelFa else recipe.difficulty.labelEn,
              style = MaterialTheme.typography.labelSmall,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }

          if (recipe.isVegetarian) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              shape = RoundedCornerShape(8.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Eco,
                  contentDescription = strings.vegetarianTag,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text = strings.vegetarianTag,
                  style = MaterialTheme.typography.labelSmall,
                )
              }
            }
          }
        }

        if (recommendation.missingIngredients.isEmpty()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = strings.allIngredientsAvailable,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = strings.allIngredientsAvailable,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
            )
          }
        } else {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = strings.missingPrefix,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.tertiary,
              modifier = Modifier.align(Alignment.CenterVertically),
            )
            recommendation.missingIngredients.take(4).forEach { missing ->
              Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                shape = RoundedCornerShape(8.dp),
              ) {
                Text(
                  text = missing.name,
                  style = MaterialTheme.typography.labelSmall,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            if (recommendation.missingIngredients.size > 4) {
              Text(
                text = "+${PersianTextNormalizer.formatInt(recommendation.missingIngredients.size - 4, isPersian)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.align(Alignment.CenterVertically),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun MatchScorePill(
  percentage: Int,
  isCookable: Boolean,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val bg = when {
    isCookable -> MaterialTheme.colorScheme.primary
    percentage >= 60 -> MaterialTheme.colorScheme.secondary
    else -> MaterialTheme.colorScheme.surfaceContainerHigh
  }
  val fg = when {
    isCookable -> MaterialTheme.colorScheme.onPrimary
    percentage >= 60 -> MaterialTheme.colorScheme.onSecondary
    else -> MaterialTheme.colorScheme.onSurface
  }
  Surface(
    color = bg,
    contentColor = fg,
    shape = CircleShape,
    modifier = modifier,
  ) {
    val label = if (isCookable) {
      "${strings.cookableBadge} • ${PersianTextNormalizer.formatInt(percentage, strings.isPersian)}${strings.matchPercentSuffix}"
    } else {
      "${PersianTextNormalizer.formatInt(percentage, strings.isPersian)}${strings.matchPercentSuffix}"
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
    )
  }
}

@Composable
fun ExpiryStatusBadge(
  expiryEpochDay: Long?,
  modifier: Modifier = Modifier,
) {
  if (expiryEpochDay == null) return
  val strings = LocalAppStrings.current
  val today = RecommendationEngine.currentEpochDay()
  val daysLeft = expiryEpochDay - today

  val (bg, fg, text) = when {
    daysLeft < 0 -> Triple(
      MaterialTheme.colorScheme.errorContainer,
      MaterialTheme.colorScheme.onErrorContainer,
      strings.expired,
    )
    daysLeft == 0L -> Triple(
      MaterialTheme.colorScheme.errorContainer,
      MaterialTheme.colorScheme.onErrorContainer,
      strings.expiresToday,
    )
    daysLeft <= 3L -> Triple(
      MaterialTheme.colorScheme.tertiaryContainer,
      MaterialTheme.colorScheme.onTertiaryContainer,
      "${PersianTextNormalizer.formatInt(daysLeft.toInt(), strings.isPersian)} ${strings.daysLeftSuffix}",
    )
    else -> Triple(
      MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
      MaterialTheme.colorScheme.onSecondaryContainer,
      "${PersianTextNormalizer.formatInt(daysLeft.toInt(), strings.isPersian)} ${strings.daysLeftSuffix}",
    )
  }

  Surface(
    color = bg,
    contentColor = fg,
    shape = RoundedCornerShape(8.dp),
    modifier = modifier,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}

@Composable
fun EmptyStateView(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  action: (@Composable () -> Unit)? = null,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp, vertical = 32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_empty_pantry),
      contentDescription = title,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .size(140.dp)
        .clip(CircleShape),
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    if (action != null) {
      Spacer(modifier = Modifier.height(4.dp))
      action()
    }
  }
}

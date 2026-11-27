package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Fts4
import androidx.room.FtsOptions
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.core.model.Difficulty
import com.example.core.model.IngredientCategory
import com.example.core.model.MeasurementUnit
import com.example.core.util.PersianTextNormalizer
import com.example.domain.model.PantryItem
import com.example.domain.model.Recipe
import com.example.domain.model.RecipeIngredient
import com.example.domain.model.RecipeStep
import com.example.domain.model.ShoppingItem
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(
  tableName = "pantry_items",
  indices = [
    Index(value = ["normalized_name"]),
    Index(value = ["category"]),
    Index(value = ["expiry_date_epoch_day"]),
  ],
)
data class PantryItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  @ColumnInfo(name = "normalized_name") val normalizedName: String,
  val category: String,
  val quantity: Double,
  val unit: String,
  @ColumnInfo(name = "expiry_date_epoch_day") val expiryDateEpochDay: Long?,
  val emoji: String,
  @ColumnInfo(name = "created_at") val createdAt: Long,
  @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

@Fts4(contentEntity = PantryItemEntity::class, tokenizer = FtsOptions.TOKENIZER_UNICODE61)
@Entity(tableName = "pantry_fts")
data class PantryItemFtsEntity(
  val name: String,
  val category: String,
)

@Entity(
  tableName = "recipes",
  indices = [
    Index(value = ["is_vegetarian", "difficulty"]),
  ],
)
data class RecipeEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  @ColumnInfo(name = "title_en") val titleEn: String,
  val description: String,
  @ColumnInfo(name = "prep_time_minutes") val prepTimeMinutes: Int,
  @ColumnInfo(name = "cook_time_minutes") val cookTimeMinutes: Int,
  val difficulty: String,
  val servings: Int,
  @ColumnInfo(name = "tags_json") val tagsJson: String,
  @ColumnInfo(name = "image_key") val imageKey: String,
  @ColumnInfo(name = "is_vegetarian") val isVegetarian: Boolean,
  @ColumnInfo(name = "is_custom") val isCustom: Boolean,
  @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Fts4(contentEntity = RecipeEntity::class, tokenizer = FtsOptions.TOKENIZER_UNICODE61)
@Entity(tableName = "recipes_fts")
data class RecipeFtsEntity(
  val title: String,
  @ColumnInfo(name = "title_en") val titleEn: String,
  val description: String,
  @ColumnInfo(name = "tags_json") val tagsJson: String,
)

@Entity(
  tableName = "recipe_ingredients",
  foreignKeys = [
    ForeignKey(
      entity = RecipeEntity::class,
      parentColumns = ["id"],
      childColumns = ["recipe_id"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [
    Index(value = ["recipe_id"]),
    Index(value = ["normalized_name"]),
  ],
)
data class RecipeIngredientEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  @ColumnInfo(name = "recipe_id") val recipeId: Long,
  val name: String,
  @ColumnInfo(name = "normalized_name") val normalizedName: String,
  val quantity: Double,
  val unit: String,
  @ColumnInfo(name = "is_essential") val isEssential: Boolean,
  @ColumnInfo(name = "is_optional") val isOptional: Boolean,
  @ColumnInfo(name = "sort_order") val sortOrder: Int,
)

@Entity(
  tableName = "recipe_steps",
  foreignKeys = [
    ForeignKey(
      entity = RecipeEntity::class,
      parentColumns = ["id"],
      childColumns = ["recipe_id"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [Index(value = ["recipe_id"])],
)
data class RecipeStepEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  @ColumnInfo(name = "recipe_id") val recipeId: Long,
  @ColumnInfo(name = "step_number") val stepNumber: Int,
  val instruction: String,
  @ColumnInfo(name = "duration_seconds") val durationSeconds: Int?,
)

data class RecipeWithDetails(
  @Embedded val recipe: RecipeEntity,
  @Relation(
    parentColumn = "id",
    entityColumn = "recipe_id",
  )
  val ingredients: List<RecipeIngredientEntity>,
  @Relation(
    parentColumn = "id",
    entityColumn = "recipe_id",
  )
  val steps: List<RecipeStepEntity>,
)

@Entity(
  tableName = "shopping_items",
  indices = [Index(value = ["is_checked"])],
)
data class ShoppingItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  @ColumnInfo(name = "normalized_name") val normalizedName: String,
  val category: String,
  val quantity: Double,
  val unit: String,
  @ColumnInfo(name = "source_recipe_id") val sourceRecipeId: Long?,
  @ColumnInfo(name = "is_checked") val isChecked: Boolean,
  @ColumnInfo(name = "created_at") val createdAt: Long,
)

private val jsonCodec = Json { ignoreUnknownKeys = true }

fun PantryItemEntity.toDomain(): PantryItem =
  PantryItem(
    id = id,
    name = name,
    category = IngredientCategory.fromKey(category),
    quantity = quantity,
    unit = MeasurementUnit.fromKey(unit),
    expiryEpochDay = expiryDateEpochDay,
    emoji = emoji,
    createdAt = createdAt,
    updatedAt = updatedAt,
  )

fun PantryItem.toEntity(): PantryItemEntity =
  PantryItemEntity(
    id = id,
    name = name.trim(),
    normalizedName = PersianTextNormalizer.canonicalKey(name),
    category = category.key,
    quantity = quantity,
    unit = unit.key,
    expiryDateEpochDay = expiryEpochDay,
    emoji = emoji.ifBlank { category.defaultEmoji },
    createdAt = createdAt,
    updatedAt = System.currentTimeMillis(),
  )

fun RecipeWithDetails.toDomain(): Recipe {
  val parsedTags = runCatching {
    jsonCodec.decodeFromString<List<String>>(recipe.tagsJson)
  }.getOrDefault(emptyList())

  return Recipe(
    id = recipe.id,
    title = recipe.title,
    titleEn = recipe.titleEn,
    description = recipe.description,
    prepTimeMinutes = recipe.prepTimeMinutes,
    cookTimeMinutes = recipe.cookTimeMinutes,
    difficulty = Difficulty.fromKey(recipe.difficulty),
    servings = recipe.servings,
    tags = parsedTags,
    imageKey = recipe.imageKey,
    isVegetarian = recipe.isVegetarian,
    isCustom = recipe.isCustom,
    ingredients = ingredients.sortedBy { it.sortOrder }.map {
      RecipeIngredient(
        id = it.id,
        recipeId = it.recipeId,
        name = it.name,
        quantity = it.quantity,
        unit = MeasurementUnit.fromKey(it.unit),
        isEssential = it.isEssential,
        isOptional = it.isOptional,
        sortOrder = it.sortOrder,
      )
    },
    steps = steps.sortedBy { it.stepNumber }.map {
      RecipeStep(
        id = it.id,
        recipeId = it.recipeId,
        stepNumber = it.stepNumber,
        instruction = it.instruction,
        durationSeconds = it.durationSeconds,
      )
    },
    createdAt = recipe.createdAt,
  )
}

fun Recipe.toEntity(): RecipeEntity =
  RecipeEntity(
    id = id,
    title = title.trim(),
    titleEn = titleEn.trim(),
    description = description.trim(),
    prepTimeMinutes = prepTimeMinutes,
    cookTimeMinutes = cookTimeMinutes,
    difficulty = difficulty.key,
    servings = servings,
    tagsJson = jsonCodec.encodeToString(tags),
    imageKey = imageKey,
    isVegetarian = isVegetarian,
    isCustom = isCustom,
    createdAt = createdAt,
  )

fun ShoppingItemEntity.toDomain(): ShoppingItem =
  ShoppingItem(
    id = id,
    name = name,
    category = IngredientCategory.fromKey(category),
    quantity = quantity,
    unit = MeasurementUnit.fromKey(unit),
    sourceRecipeId = sourceRecipeId,
    isChecked = isChecked,
    createdAt = createdAt,
  )

fun ShoppingItem.toEntity(): ShoppingItemEntity =
  ShoppingItemEntity(
    id = id,
    name = name.trim(),
    normalizedName = PersianTextNormalizer.canonicalKey(name),
    category = category.key,
    quantity = quantity,
    unit = unit.key,
    sourceRecipeId = sourceRecipeId,
    isChecked = isChecked,
    createdAt = createdAt,
  )

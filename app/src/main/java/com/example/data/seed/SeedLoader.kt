package com.example.data.seed

import android.content.Context
import androidx.room.withTransaction
import com.example.core.util.PersianTextNormalizer
import com.example.data.local.AppDatabase
import com.example.data.local.entity.RecipeEntity
import com.example.data.local.entity.RecipeIngredientEntity
import com.example.data.local.entity.RecipeStepEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class SeedRecipeDto(
  val title: String,
  val titleEn: String = "",
  val description: String,
  val prepTimeMinutes: Int,
  val cookTimeMinutes: Int,
  val difficulty: String,
  val servings: Int,
  val tags: List<String> = emptyList(),
  val imageKey: String = "feast",
  val isVegetarian: Boolean = false,
  val ingredients: List<SeedIngredientDto>,
  val steps: List<SeedStepDto>,
)

@Serializable
data class SeedIngredientDto(
  val name: String,
  val quantity: Double,
  val unit: String,
  val isEssential: Boolean = true,
  val isOptional: Boolean = false,
)

@Serializable
data class SeedStepDto(
  val instruction: String,
  val durationSeconds: Int? = null,
)

class SeedLoader(
  private val context: Context,
  private val database: AppDatabase,
) {
  private val json = Json { ignoreUnknownKeys = true }

  suspend fun seedIfEmpty() {
    val recipeDao = database.recipeDao()
    if (recipeDao.countRecipes() > 0) return
    insertSeedRecipes()
  }

  suspend fun resetAndReseed() {
    val recipeDao = database.recipeDao()
    val pantryDao = database.pantryDao()
    val shoppingDao = database.shoppingDao()

    val seedDtos = loadFromAssets()
    val now = System.currentTimeMillis()

    database.withTransaction {
      shoppingDao.deleteAll()
      pantryDao.deleteAll()
      recipeDao.deleteAllRecipes()
      insertDtos(seedDtos, now)
    }
  }

  private suspend fun insertSeedRecipes() {
    val seedDtos = loadFromAssets()
    val now = System.currentTimeMillis()
    database.withTransaction {
      insertDtos(seedDtos, now)
    }
  }

  private suspend fun insertDtos(seedDtos: List<SeedRecipeDto>, now: Long) {
    val recipeDao = database.recipeDao()
    seedDtos.forEach { dto ->
      val recipeId = recipeDao.insertRecipe(
        RecipeEntity(
          title = dto.title.trim(),
          titleEn = dto.titleEn.trim(),
          description = dto.description.trim(),
          prepTimeMinutes = dto.prepTimeMinutes,
          cookTimeMinutes = dto.cookTimeMinutes,
          difficulty = dto.difficulty,
          servings = dto.servings,
          tagsJson = json.encodeToString(dto.tags),
          imageKey = dto.imageKey,
          isVegetarian = dto.isVegetarian,
          isCustom = false,
          createdAt = now,
        )
      )

      val ingredientEntities = dto.ingredients.mapIndexed { index, ing ->
        RecipeIngredientEntity(
          recipeId = recipeId,
          name = ing.name.trim(),
          normalizedName = PersianTextNormalizer.canonicalKey(ing.name),
          quantity = ing.quantity,
          unit = ing.unit,
          isEssential = ing.isEssential,
          isOptional = ing.isOptional,
          sortOrder = index,
        )
      }
      recipeDao.insertIngredients(ingredientEntities)

      val stepEntities = dto.steps.mapIndexed { index, step ->
        RecipeStepEntity(
          recipeId = recipeId,
          stepNumber = index + 1,
          instruction = step.instruction.trim(),
          durationSeconds = step.durationSeconds,
        )
      }
      recipeDao.insertSteps(stepEntities)
    }
  }

  private fun loadFromAssets(): List<SeedRecipeDto> {
    val raw = context.assets.open("data/recipes_seed.json")
      .bufferedReader(Charsets.UTF_8)
      .use { it.readText() }
    return json.decodeFromString<List<SeedRecipeDto>>(raw)
  }
}

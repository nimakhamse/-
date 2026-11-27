package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.local.entity.PantryItemEntity
import com.example.data.local.entity.RecipeEntity
import com.example.data.local.entity.RecipeIngredientEntity
import com.example.data.local.entity.RecipeStepEntity
import com.example.data.local.entity.RecipeWithDetails
import com.example.data.local.entity.ShoppingItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PantryDao {
  @Query(
    """
    SELECT * FROM pantry_items
    ORDER BY
      CASE WHEN expiry_date_epoch_day IS NULL THEN 1 ELSE 0 END ASC,
      expiry_date_epoch_day ASC,
      updated_at DESC
    """
  )
  fun observeAll(): Flow<List<PantryItemEntity>>

  @Query("SELECT * FROM pantry_items")
  suspend fun getAllOnce(): List<PantryItemEntity>

  @Query(
    """
    SELECT pantry_items.* FROM pantry_items
    JOIN pantry_fts ON pantry_items.id = pantry_fts.rowid
    WHERE pantry_fts MATCH :ftsQuery
    ORDER BY
      CASE WHEN expiry_date_epoch_day IS NULL THEN 1 ELSE 0 END ASC,
      expiry_date_epoch_day ASC
    """
  )
  fun searchFts(ftsQuery: String): Flow<List<PantryItemEntity>>

  @Query("SELECT * FROM pantry_items WHERE normalized_name = :normalizedName LIMIT 1")
  suspend fun findByNormalizedName(normalizedName: String): PantryItemEntity?

  @Query("SELECT * FROM pantry_items WHERE id = :id LIMIT 1")
  suspend fun findById(id: Long): PantryItemEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(item: PantryItemEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<PantryItemEntity>)

  @Query("DELETE FROM pantry_items WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM pantry_items")
  suspend fun deleteAll()
}

@Dao
interface RecipeDao {
  @Transaction
  @Query("SELECT * FROM recipes ORDER BY is_custom DESC, id ASC")
  fun observeAllWithDetails(): Flow<List<RecipeWithDetails>>

  @Transaction
  @Query("SELECT * FROM recipes WHERE id = :id LIMIT 1")
  fun observeByIdWithDetails(id: Long): Flow<RecipeWithDetails?>

  @Transaction
  @Query(
    """
    SELECT recipes.* FROM recipes
    JOIN recipes_fts ON recipes.id = recipes_fts.rowid
    WHERE recipes_fts MATCH :ftsQuery
    ORDER BY recipes.is_custom DESC, recipes.id ASC
    """
  )
  fun searchFts(ftsQuery: String): Flow<List<RecipeWithDetails>>

  @Transaction
  @Query("SELECT * FROM recipes WHERE is_custom = 1")
  suspend fun getCustomRecipesOnce(): List<RecipeWithDetails>

  @Query("SELECT COUNT(*) FROM recipes")
  suspend fun countRecipes(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRecipe(recipe: RecipeEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertIngredients(ingredients: List<RecipeIngredientEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSteps(steps: List<RecipeStepEntity>)

  @Query("DELETE FROM recipes WHERE id = :id AND is_custom = 1")
  suspend fun deleteCustomRecipe(id: Long)

  @Query("DELETE FROM recipes")
  suspend fun deleteAllRecipes()

  @Transaction
  suspend fun insertFullRecipe(
    recipe: RecipeEntity,
    ingredients: List<RecipeIngredientEntity>,
    steps: List<RecipeStepEntity>,
  ): Long {
    val recipeId = insertRecipe(recipe)
    if (ingredients.isNotEmpty()) {
      insertIngredients(ingredients.map { it.copy(recipeId = recipeId) })
    }
    if (steps.isNotEmpty()) {
      insertSteps(steps.map { it.copy(recipeId = recipeId) })
    }
    return recipeId
  }
}

@Dao
interface ShoppingDao {
  @Query("SELECT * FROM shopping_items ORDER BY is_checked ASC, created_at DESC")
  fun observeAll(): Flow<List<ShoppingItemEntity>>

  @Query("SELECT * FROM shopping_items")
  suspend fun getAllOnce(): List<ShoppingItemEntity>

  @Query("SELECT * FROM shopping_items WHERE is_checked = 1")
  suspend fun getCheckedOnce(): List<ShoppingItemEntity>

  @Query("SELECT * FROM shopping_items WHERE normalized_name = :normalizedName AND is_checked = 0 LIMIT 1")
  suspend fun findUncheckedByNormalizedName(normalizedName: String): ShoppingItemEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(item: ShoppingItemEntity): Long

  @Query("UPDATE shopping_items SET is_checked = :isChecked WHERE id = :id")
  suspend fun updateChecked(id: Long, isChecked: Boolean)

  @Query("DELETE FROM shopping_items WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM shopping_items WHERE is_checked = 1")
  suspend fun deleteChecked()

  @Query("DELETE FROM shopping_items")
  suspend fun deleteAll()
}

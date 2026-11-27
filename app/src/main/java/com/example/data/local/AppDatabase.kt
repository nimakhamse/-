package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.PantryDao
import com.example.data.local.dao.RecipeDao
import com.example.data.local.dao.ShoppingDao
import com.example.data.local.entity.PantryItemEntity
import com.example.data.local.entity.PantryItemFtsEntity
import com.example.data.local.entity.RecipeEntity
import com.example.data.local.entity.RecipeFtsEntity
import com.example.data.local.entity.RecipeIngredientEntity
import com.example.data.local.entity.RecipeStepEntity
import com.example.data.local.entity.ShoppingItemEntity

@Database(
  entities = [
    PantryItemEntity::class,
    PantryItemFtsEntity::class,
    RecipeEntity::class,
    RecipeFtsEntity::class,
    RecipeIngredientEntity::class,
    RecipeStepEntity::class,
    ShoppingItemEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun pantryDao(): PantryDao
  abstract fun recipeDao(): RecipeDao
  abstract fun shoppingDao(): ShoppingDao

  companion object {
    const val DATABASE_NAME = "mypantry_offline.db"

    val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        // Reserved for future schema upgrades without data loss
      }
    }
  }
}

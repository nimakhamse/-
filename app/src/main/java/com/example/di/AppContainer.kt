package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.BackupRepositoryImpl
import com.example.data.repository.PantryRepositoryImpl
import com.example.data.repository.RecipeRepositoryImpl
import com.example.data.repository.SettingsRepositoryImpl
import com.example.data.repository.ShoppingRepositoryImpl
import com.example.data.seed.SeedLoader
import com.example.domain.repository.BackupRepository
import com.example.domain.repository.PantryRepository
import com.example.domain.repository.RecipeRepository
import com.example.domain.repository.SettingsRepository
import com.example.domain.repository.ShoppingRepository
import com.example.domain.service.RecommendationEngine

class AppContainer(context: Context) {
  private val appContext = context.applicationContext

  val database: AppDatabase by lazy {
    Room.databaseBuilder(
      appContext,
      AppDatabase::class.java,
      AppDatabase.DATABASE_NAME,
    )
      .addMigrations(AppDatabase.MIGRATION_1_2)
      .build()
  }

  val seedLoader: SeedLoader by lazy {
    SeedLoader(appContext, database)
  }

  val settingsDataStore: SettingsDataStore by lazy {
    SettingsDataStore(appContext)
  }

  val recommendationEngine: RecommendationEngine by lazy {
    RecommendationEngine()
  }

  val pantryRepository: PantryRepository by lazy {
    PantryRepositoryImpl(database.pantryDao())
  }

  val recipeRepository: RecipeRepository by lazy {
    RecipeRepositoryImpl(database.recipeDao(), seedLoader)
  }

  val shoppingRepository: ShoppingRepository by lazy {
    ShoppingRepositoryImpl(database, database.shoppingDao(), database.pantryDao())
  }

  val settingsRepository: SettingsRepository by lazy {
    SettingsRepositoryImpl(settingsDataStore)
  }

  val backupRepository: BackupRepository by lazy {
    BackupRepositoryImpl(
      context = appContext,
      database = database,
      pantryDao = database.pantryDao(),
      shoppingDao = database.shoppingDao(),
      recipeDao = database.recipeDao(),
    )
  }
}

package com.example.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.R
import com.example.core.model.IngredientCategory
import com.example.core.model.MeasurementUnit
import com.example.data.local.AppDatabase
import com.example.data.repository.PantryRepositoryImpl
import com.example.data.repository.RecipeRepositoryImpl
import com.example.data.repository.ShoppingRepositoryImpl
import com.example.data.seed.SeedLoader
import com.example.domain.model.ShoppingItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DatabaseSeedAndFtsTest {
  private lateinit var context: Context
  private lateinit var db: AppDatabase
  private lateinit var seedLoader: SeedLoader
  private lateinit var recipeRepo: RecipeRepositoryImpl
  private lateinit var pantryRepo: PantryRepositoryImpl
  private lateinit var shoppingRepo: ShoppingRepositoryImpl

  @Before
  fun setup() {
    context = ApplicationProvider.getApplicationContext()
    db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    seedLoader = SeedLoader(context, db)
    recipeRepo = RecipeRepositoryImpl(db.recipeDao(), seedLoader)
    pantryRepo = PantryRepositoryImpl(db.pantryDao())
    shoppingRepo = ShoppingRepositoryImpl(db, db.shoppingDao(), db.pantryDao())
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `app name matches localized Persian title`() {
    assertEquals("آشپزخانه من", context.getString(R.string.app_name))
  }

  @Test
  fun `seedLoader populates over 100 Iranian recipes and supports FTS4 search`() = runTest {
    val startMs = System.currentTimeMillis()
    recipeRepo.ensureSeeded()
    val elapsedMs = System.currentTimeMillis() - startMs

    val all = recipeRepo.observeAllRecipes().first()
    assertTrue("Expected >= 100 recipes, got ${all.size}", all.size >= 100)
    assertTrue("Seeding took too long: ${elapsedMs}ms", elapsedMs < 5000)

    val ftsHits = recipeRepo.searchRecipesFts("قورمه").first()
    assertTrue(ftsHits.any { it.title.contains("قورمه") })
  }

  @Test
  fun `moveCheckedToPantry transfers purchased shopping items into pantry`() = runTest {
    val id1 = shoppingRepo.addItem(
      ShoppingItem(
        name = "زعفران",
        category = IngredientCategory.SPICES,
        quantity = 2.0,
        unit = MeasurementUnit.GRAM,
      )
    )
    shoppingRepo.addItem(
      ShoppingItem(
        name = "پیاز",
        category = IngredientCategory.VEGETABLES,
        quantity = 3.0,
        unit = MeasurementUnit.PIECE,
      )
    )
    shoppingRepo.toggleChecked(id1, true)

    val moved = shoppingRepo.moveCheckedToPantry()
    assertEquals(1, moved)

    val pantryItems = pantryRepo.observeAllItems().first()
    assertEquals(1, pantryItems.size)
    assertEquals("زعفران", pantryItems.first().name)

    val remainingShopping = shoppingRepo.observeAllItems().first()
    assertEquals(1, remainingShopping.size)
    assertEquals("پیاز", remainingShopping.first().name)
  }
}

package com.example.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object PantryRoute

@Serializable
data object RecipesRoute

@Serializable
data object ShoppingRoute

@Serializable
data class RecipeDetailRoute(val recipeId: Long)

@Serializable
data object AddRecipeRoute

@Serializable
data object SettingsRoute

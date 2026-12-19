package kz.student.recipebox.presentation

import kz.student.recipebox.domain.model.Recipe

// Fake data only for @Preview and screenshot tests. Previews never touch the network, the repository
// or a ViewModel: they build a UiState by hand, so every state can be seen without running the app.
internal val previewRecipes = listOf(
 Recipe(52996, "Bakewell tart", "Dessert", "British",
  listOf("Plain flour — 175g", "Butter — 75g", "Raspberry jam — 1 tbsp", "Ground almonds — 125g", "Eggs — 2"),
  listOf("Make the pastry and chill it for 15 minutes.", "Roll out, line the tin and spread the jam.", "Top with the almond mixture and bake for 30 minutes.")),
 Recipe(52997, "Beef Banh Mi Bowls with Sriracha Mayo, Carrot & Pickled Cucumber", "Beef", "Vietnamese",
  listOf("Rice — 200g", "Beef mince — 400g", "Carrot — 1"), listOf("Cook the rice.", "Fry the beef with garlic.")),
 Recipe(52874, "Beef and Mustard Pie", "Beef", "British",
  listOf("Beef — 1kg", "Mustard — 2 tbsp", "Puff pastry — 400g"), listOf("Brown the beef.", "Bake under the pastry."))
)

internal val previewContentState = RecipesUiState.Success(
 recipes = previewRecipes,
 categories = listOf(ALL_CATEGORIES, "Beef", "Dessert", "Seafood", "Side"),
 favoriteIds = setOf(52996, 52874),
 favorites = listOf(previewRecipes[0], previewRecipes[2])
)
internal val previewLoadingState = RecipesUiState.Loading
internal val previewEmptyState = previewContentState.copy(searchQuery = "pizza", recipes = emptyList(), favoriteIds = emptySet(), favorites = emptyList())
internal val previewErrorState = RecipesUiState.Error("Нет подключения к интернету. Проверьте Wi-Fi и нажмите «Повторить».")

internal val previewDetailContent = DetailUiState.Success(previewRecipes[0], isFavorite = true)
internal val previewDetailLoading = DetailUiState.Loading
internal val previewDetailError = DetailUiState.Error("Нет подключения к интернету. Проверьте Wi-Fi и нажмите «Повторить».")

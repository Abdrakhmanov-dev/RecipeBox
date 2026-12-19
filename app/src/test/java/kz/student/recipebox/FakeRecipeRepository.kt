package kz.student.recipebox

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kz.student.recipebox.domain.model.Recipe
import kz.student.recipebox.domain.repository.RecipeRepository
import java.io.IOException

// A repository for unit tests: same interface as RecipeRepositoryImpl, but no internet and no Retrofit.
// This is why the ViewModel depends on the interface: we can swap the real one for this fake.
class FakeRecipeRepository(var shouldFail: Boolean = false) : RecipeRepository {
 val recipes = listOf(
  Recipe(1, "Beef Lo Mein", "Beef", "Chinese", listOf("Beef — 300g", "Noodles — 200g"), listOf("Fry the beef.", "Add the noodles.")),
  Recipe(2, "Bakewell tart", "Dessert", "British", listOf("Flour — 175g", "Almonds — 125g"), listOf("Make the pastry.", "Bake.")),
  Recipe(3, "Baba Ghanoush", "Side", "Egyptian", listOf("Aubergine — 2", "Tahini — 2 tbsp"), listOf("Roast the aubergine.", "Blend.")),
  Recipe(4, "Beef Bourguignon", "Beef", "French", listOf("Beef — 1kg", "Red wine — 750ml"), listOf("Brown the beef.", "Stew for 3 hours.")),
  Recipe(5, "Banana Pancakes", "Dessert", null, listOf("Banana — 1", "Eggs — 2"), listOf("Mash and mix.", "Fry."))
 )

 private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
 override val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

 override suspend fun getRecipes(): List<Recipe> {
  delay(1_000) // like a slow network; runTest skips it
  if (shouldFail) throw IOException("No internet")
  return recipes
 }

 override suspend fun getRecipe(id: Int): Recipe? {
  delay(500)
  if (shouldFail) throw IOException("No internet")
  return recipes.find { it.id == id }
 }

 override fun toggleFavorite(id: Int) {
  _favoriteIds.update { ids -> if (id in ids) ids - id else ids + id }
 }
}

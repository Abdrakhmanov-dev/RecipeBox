package kz.student.recipebox.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet
import kz.student.recipebox.data.local.FavoritesStorage
import kz.student.recipebox.data.remote.MealApi
import kz.student.recipebox.data.remote.MealDto
import kz.student.recipebox.domain.model.Recipe
import kz.student.recipebox.domain.repository.RecipeRepository

// The real repository: asks the server through Retrofit (MealApi) and turns the API class (MealDto)
// into the app's model (Recipe). If there is no internet, the api call throws an IOException;
// the repository lets it go up, and the ViewModel catches it and shows the Error state.
class RecipeRepositoryImpl(
 private val api: MealApi,
 private val storage: FavoritesStorage
) : RecipeRepository {

 private val _favoriteIds = MutableStateFlow(storage.load())
 override val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

 override suspend fun getRecipes(): List<Recipe> {
  val response = api.searchByFirstLetter(FIRST_LETTER)
  return response.meals.orEmpty().mapNotNull { it.toRecipe() }
 }

 override suspend fun getRecipe(id: Int): Recipe? {
  val response = api.lookupMeal(id.toString())
  return response.meals?.firstOrNull()?.toRecipe()
 }

 override fun toggleFavorite(id: Int) {
  val updated = _favoriteIds.updateAndGet { ids -> if (id in ids) ids - id else ids + id }
  storage.save(updated)
 }

 private companion object {
  // The free API has no "give me everything" call, so we load all meals starting with "b" (about 90 meals).
  const val FIRST_LETTER = "b"
 }
}

// API class -> model class. Returns null for a broken meal (no id or no name), so mapNotNull skips it.
private fun MealDto.toRecipe(): Recipe? {
 val id = idMeal?.toIntOrNull() ?: return null
 val title = strMeal?.trim()
 if (title.isNullOrEmpty()) return null

 return Recipe(
  id = id,
  title = title,
  category = strCategory?.trim().takeUnless { it.isNullOrEmpty() } ?: "Other",
  area = strArea?.trim().takeUnless { it.isNullOrEmpty() },
  ingredients = ingredients(),
  steps = steps(),
  imageUrl = strMealThumb?.trim()?.takeIf { it.startsWith("https://") }
 )
}

// 20 numbered fields -> one list like "Beef — 500g". Empty slots are skipped.
private fun MealDto.ingredients(): List<String> {
 val pairs = listOf(
  strIngredient1 to strMeasure1, strIngredient2 to strMeasure2, strIngredient3 to strMeasure3,
  strIngredient4 to strMeasure4, strIngredient5 to strMeasure5, strIngredient6 to strMeasure6,
  strIngredient7 to strMeasure7, strIngredient8 to strMeasure8, strIngredient9 to strMeasure9,
  strIngredient10 to strMeasure10, strIngredient11 to strMeasure11, strIngredient12 to strMeasure12,
  strIngredient13 to strMeasure13, strIngredient14 to strMeasure14, strIngredient15 to strMeasure15,
  strIngredient16 to strMeasure16, strIngredient17 to strMeasure17, strIngredient18 to strMeasure18,
  strIngredient19 to strMeasure19, strIngredient20 to strMeasure20
 )
 return pairs.mapNotNull { (name, measure) ->
  val n = name?.trim().orEmpty()
  val m = measure?.trim().orEmpty()
  when {
   n.isEmpty() -> null
   m.isEmpty() -> n
   else -> "$n — $m"
  }
 }
}

// One long text with line breaks -> list of steps. Lines like "STEP 1" or "2." are only numbers, so they are dropped.
private val stepNumberOnly = Regex("""^(step\s*)?\d+[.):]?$""", RegexOption.IGNORE_CASE)
// A number with punctuation at the start of a step ("1. ", "2) ", "Step 3: "). "2 cups of milk" has no punctuation, so it stays.
private val stepNumberPrefix = Regex("""^(step\s*)?\d+\s*[.):\-–]\s*""", RegexOption.IGNORE_CASE)

private fun MealDto.steps(): List<String> =
 strInstructions.orEmpty()
  .lines()
  .map { it.trim() }
  .filter { it.isNotEmpty() && !stepNumberOnly.matches(it) }
  // "1. Mix the flour" -> "Mix the flour": the screen already draws the step number in a circle.
  .map { it.replace(stepNumberPrefix, "") }
  .filter { it.isNotEmpty() }

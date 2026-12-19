package kz.student.recipebox.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.student.recipebox.domain.model.Recipe
import kz.student.recipebox.domain.repository.RecipeRepository
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

const val ALL_CATEGORIES = "Все"

// The screen is always in exactly ONE of three situations, so the state is a sealed interface.
// Empty is Success with an empty recipes list.
sealed interface RecipesUiState {
 data object Loading : RecipesUiState

 // Only val: a new state is made with copy().
 data class Success(
  val recipes: List<Recipe>,                 // already searched, filtered and sorted
  val searchQuery: String = "",
  val selectedCategory: String = ALL_CATEGORIES,
  val categories: List<String> = listOf(ALL_CATEGORIES),
  val sortByName: Boolean = false,
  val favoriteIds: Set<Int> = emptySet(),
  val favorites: List<Recipe> = emptyList()   // for the "Saved" screen
 ) : RecipesUiState

 data class Error(val message: String) : RecipesUiState
}

// One instance lives in MainActivity's ViewModelStore, so it survives rotation
// and keeps the loaded list, search text, category and sorting.
// SIS 6: the repository is ASKED FOR in the constructor, not built here.
// Koin passes it in (viewModel { RecipesViewModel(get()) } in di/AppModule.kt); tests pass a fake one.
class RecipesViewModel(private val repository: RecipeRepository) : ViewModel() {
 // The state starts as Loading.
 private val _uiState = MutableStateFlow<RecipesUiState>(RecipesUiState.Loading)
 val uiState: StateFlow<RecipesUiState> = _uiState.asStateFlow()

 // Full list from the server; the UI only gets the prepared copy in Success.recipes.
 private var allRecipes: List<Recipe> = emptyList()

 init {
  Log.d(TAG, "init: RecipesViewModel created")
  loadRecipes()
  viewModelScope.launch {
   repository.favoriteIds.collect { ids ->
    updateSuccess { it.copy(favoriteIds = ids, favorites = allRecipes.filter { recipe -> recipe.id in ids }) }
   }
  }
 }

 fun onSearchChange(query: String) {
  updateSuccess { it.copy(searchQuery = query, recipes = prepareRecipes(allRecipes, query, it.selectedCategory, it.sortByName)) }
 }

 fun onCategorySelected(category: String) {
  updateSuccess { it.copy(selectedCategory = category, recipes = prepareRecipes(allRecipes, it.searchQuery, category, it.sortByName)) }
 }

 fun onSortToggle() {
  updateSuccess {
   val sort = !it.sortByName
   it.copy(sortByName = sort, recipes = prepareRecipes(allRecipes, it.searchQuery, it.selectedCategory, sort))
  }
 }

 fun onFavoriteClick(id: Int) {
  repository.toggleFavorite(id)
 }

 fun onRetry() {
  loadRecipes()
 }

 private fun loadRecipes() {
  viewModelScope.launch {
   _uiState.value = RecipesUiState.Loading
   try {
    allRecipes = repository.getRecipes()
    val ids = repository.favoriteIds.value
    _uiState.value = RecipesUiState.Success(
     recipes = prepareRecipes(allRecipes, "", ALL_CATEGORIES, false),
     categories = listOf(ALL_CATEGORIES) + allRecipes.map { it.category }.distinct().sorted(),
     favoriteIds = ids,
     favorites = allRecipes.filter { it.id in ids }
    )
   } catch (e: CancellationException) {
    throw e // the ViewModel is being destroyed: let the coroutine stop, this is not an error
   } catch (e: Exception) {
    Log.d(TAG, "loadRecipes failed: $e")
    _uiState.value = RecipesUiState.Error(errorMessage(e))
   }
  }
 }

 // Search, filter and sort change only a loaded list. While Loading or Error there is nothing to change.
 private fun updateSuccess(transform: (RecipesUiState.Success) -> RecipesUiState.Success) {
  _uiState.update { state -> if (state is RecipesUiState.Success) transform(state) else state }
 }

 override fun onCleared() {
  Log.d(TAG, "onCleared: RecipesViewModel destroyed")
  super.onCleared()
 }

 companion object {
  private const val TAG = "RecipesViewModel"
 }
}

// No internet (Wi-Fi off, airplane mode) -> IOException. Anything else: server or data problem.
internal fun errorMessage(e: Exception): String =
 if (e is IOException) "Нет подключения к интернету. Проверьте Wi-Fi и нажмите «Повторить»."
 else "Не удалось загрузить данные с сервера. Попробуйте ещё раз."

// Search, filter and sort live here, not inside a composable.
fun prepareRecipes(recipes: List<Recipe>, query: String, category: String, sortByName: Boolean): List<Recipe> {
 val text = query.trim()
 val filtered = recipes.filter { recipe ->
  val categoryMatches = category == ALL_CATEGORIES || recipe.category == category
  val textMatches = text.isEmpty() || recipe.title.contains(text, ignoreCase = true) ||
   recipe.ingredients.any { it.contains(text, ignoreCase = true) }
  categoryMatches && textMatches
 }
 return if (sortByName) filtered.sortedBy { it.title.lowercase() } else filtered
}

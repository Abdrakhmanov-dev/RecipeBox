package kz.student.recipebox.domain.repository

import kotlinx.coroutines.flow.StateFlow
import kz.student.recipebox.domain.model.Recipe

// The contract: WHAT the app can ask for, not HOW it is fetched.
// ViewModels depend on this interface only. The real version (RecipeRepositoryImpl) uses Retrofit;
// unit tests use a fake one. No Retrofit and no Android code here.
interface RecipeRepository {
 suspend fun getRecipes(): List<Recipe>

 // null means the server has no recipe with this id.
 suspend fun getRecipe(id: Int): Recipe?

 // Saved recipes are needed by several screens, so the repository is their single source of truth.
 val favoriteIds: StateFlow<Set<Int>>

 fun toggleFavorite(id: Int)
}

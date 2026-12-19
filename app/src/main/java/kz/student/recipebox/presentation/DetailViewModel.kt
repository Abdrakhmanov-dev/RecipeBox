package kz.student.recipebox.presentation

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.student.recipebox.domain.model.Recipe
import kz.student.recipebox.domain.repository.RecipeRepository
import kotlin.coroutines.cancellation.CancellationException

sealed interface DetailUiState {
 data object Loading : DetailUiState
 data class Success(val recipe: Recipe, val isFavorite: Boolean) : DetailUiState
 data class Error(val message: String) : DetailUiState
}

// One DetailViewModel per opened recipe. Navigation puts the "id" argument into SavedStateHandle,
// so the ViewModel reads it itself; the screen never passes the id around.
// SIS 6: both constructor parameters come from Koin (viewModel { DetailViewModel(get(), get()) }).
class DetailViewModel(savedStateHandle: SavedStateHandle, private val repository: RecipeRepository) : ViewModel() {
 private val recipeId: Int = savedStateHandle.get<Int>("id") ?: -1

 private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
 val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

 init {
  Log.d(TAG, "init: DetailViewModel created for id=$recipeId")
  loadRecipe()
  viewModelScope.launch {
   repository.favoriteIds.collect { ids ->
    _uiState.update { state -> if (state is DetailUiState.Success) state.copy(isFavorite = recipeId in ids) else state }
   }
  }
 }

 fun onFavoriteClick() {
  repository.toggleFavorite(recipeId)
 }

 fun onRetry() {
  loadRecipe()
 }

 private fun loadRecipe() {
  viewModelScope.launch {
   _uiState.value = DetailUiState.Loading
   try {
    val recipe = repository.getRecipe(recipeId)
    _uiState.value = if (recipe == null) {
     DetailUiState.Error("Рецепт не найден на сервере.")
    } else {
     DetailUiState.Success(recipe, isFavorite = recipeId in repository.favoriteIds.value)
    }
   } catch (e: CancellationException) {
    throw e
   } catch (e: Exception) {
    Log.d(TAG, "loadRecipe failed: $e")
    _uiState.value = DetailUiState.Error(errorMessage(e))
   }
  }
 }

 override fun onCleared() {
  Log.d(TAG, "onCleared: DetailViewModel destroyed for id=$recipeId")
  super.onCleared()
 }

 companion object {
  private const val TAG = "DetailViewModel"
 }
}

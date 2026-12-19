package kz.student.recipebox.presentation

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

// Routes are the only composables that know about ViewModels.
// They read state with collectAsStateWithLifecycle() and pass ViewModel functions down as event lambdas.
// SIS 6: every ViewModel comes from Koin through koinViewModel(); there is no ViewModelProvider.Factory.

// The catalogue and the saved screen share ONE RecipesViewModel, so it is stored in the Activity,
// not in a navigation entry: same search, category and favourites on both tabs, and it survives rotation.
@Composable
private fun activityOwner(): ViewModelStoreOwner =
 checkNotNull(LocalActivity.current as? ComponentActivity) { "Routes must be hosted in a ComponentActivity" }

@Composable
fun RecipesRoute(
 onRecipeClick: (Int) -> Unit,
 onSavedClick: () -> Unit,
 onSignOut: () -> Unit,
 viewModel: RecipesViewModel = koinViewModel(viewModelStoreOwner = activityOwner())
) {
 val uiState by viewModel.uiState.collectAsStateWithLifecycle()
 RecipesScreen(
  uiState = uiState,
  onSearchChange = viewModel::onSearchChange,
  onCategorySelected = viewModel::onCategorySelected,
  onSortToggle = viewModel::onSortToggle,
  onRecipeClick = onRecipeClick,
  onFavoriteClick = viewModel::onFavoriteClick,
  onRetry = viewModel::onRetry,
  onSavedClick = onSavedClick,
  onSignOut = onSignOut
 )
}

@Composable
fun SavedRoute(
 onRecipeClick: (Int) -> Unit,
 onBack: () -> Unit,
 viewModel: RecipesViewModel = koinViewModel(viewModelStoreOwner = activityOwner())
) {
 val uiState by viewModel.uiState.collectAsStateWithLifecycle()
 SavedScreen(
  uiState = uiState,
  onRecipeClick = onRecipeClick,
  onFavoriteClick = viewModel::onFavoriteClick,
  onRetry = viewModel::onRetry,
  onBack = onBack
 )
}

// koinViewModel() here is scoped to this navigation entry, so each opened recipe gets its own DetailViewModel,
// and the "id" navigation argument reaches it through SavedStateHandle.
@Composable
fun DetailRoute(onBack: () -> Unit, viewModel: DetailViewModel = koinViewModel()) {
 val uiState by viewModel.uiState.collectAsStateWithLifecycle()
 DetailScreen(
  uiState = uiState,
  onFavoriteClick = viewModel::onFavoriteClick,
  onRetry = viewModel::onRetry,
  onBack = onBack
 )
}

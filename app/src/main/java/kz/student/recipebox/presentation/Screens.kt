package kz.student.recipebox.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kz.student.recipebox.presentation.theme.*

// Screens are stateless "waiters": they get uiState + event lambdas and do not know any ViewModel exists.
// Each screen picks what to draw with when (uiState): Loading -> spinner, Success -> list, Error -> message + Retry.

@Composable
fun RecipesScreen(
 uiState: RecipesUiState,
 onSearchChange: (String) -> Unit,
 onCategorySelected: (String) -> Unit,
 onSortToggle: () -> Unit,
 onRecipeClick: (Int) -> Unit,
 onFavoriteClick: (Int) -> Unit,
 onRetry: () -> Unit,
 onSavedClick: () -> Unit,
 onSignOut: (() -> Unit)? = null
) {
 Scaffold(topBar = { AppTopBar("RecipeBox", onSaved = onSavedClick, onSignOut = onSignOut) }) { padding ->
  LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
   item {
    Card(shape = RoundedCornerShape(Spacing.lg), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
     DishImage("Иллюстрация: дымящаяся миска супа", Modifier.fillMaxWidth().height(140.dp))
     Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
      Text("РЕЦЕПТЫ СО ВСЕГО МИРА", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
      Text("Что приготовим сегодня?", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
      Text("Рецепты загружаются из TheMealDB через интернет.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
     }
    }
   }
   when (uiState) {
    RecipesUiState.Loading -> item { LoadingState("Загружаем рецепты…") }
    is RecipesUiState.Error -> item { ErrorState(uiState.message, onRetry) }
    is RecipesUiState.Success -> {
     item {
      OutlinedTextField(
       value = uiState.searchQuery,
       onValueChange = onSearchChange,
       modifier = Modifier.fillMaxWidth(),
       label = { Text("Блюдо или ингредиент (по-английски)") },
       leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
       singleLine = true
      )
     }
     item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
       items(uiState.categories) { label -> CategoryChip(label, uiState.selectedCategory == label, { onCategorySelected(label) }) }
      }
     }
     if (uiState.recipes.isEmpty()) {
      item { EmptyState("Ничего не найдено", "Измените запрос или выберите другую категорию.") }
     } else {
      item {
       Row(verticalAlignment = Alignment.CenterVertically) {
        SectionHeader(if (uiState.sortByName) "По алфавиту" else "Все рецепты", recipesCountLabel(uiState.recipes.size), Modifier.weight(1f))
        TextButton(onClick = onSortToggle, modifier = Modifier.heightIn(min = Spacing.touch)) {
         Text(if (uiState.sortByName) "Без сортировки" else "А–Я")
        }
       }
      }
      items(uiState.recipes, key = { it.id }) { recipe ->
       RecipeCard(recipe, recipe.id in uiState.favoriteIds, { onRecipeClick(recipe.id) }, { onFavoriteClick(recipe.id) })
      }
     }
    }
   }
  }
 }
}

@Composable
fun DetailScreen(uiState: DetailUiState, onFavoriteClick: () -> Unit, onRetry: () -> Unit, onBack: () -> Unit) {
 // Only how the UI looks right now, not data: plain remember is fine here.
 var ingredientsExpanded by remember { mutableStateOf(true) }
 Scaffold(topBar = { AppTopBar("Рецепт", onBack = onBack) }) { padding ->
  LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
   when (uiState) {
    DetailUiState.Loading -> item { LoadingState("Загружаем рецепт…") }
    is DetailUiState.Error -> item { ErrorState(uiState.message, onRetry) }
    is DetailUiState.Success -> {
     val recipe = uiState.recipe
     item {
      Card(shape = RoundedCornerShape(Spacing.lg)) {
       DishImage("Фото блюда «${recipe.title}»", Modifier.fillMaxWidth().height(200.dp), recipe.imageUrl)
      }
     }
     item {
      Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
       Text(recipe.category.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
       Text(recipe.title, style = MaterialTheme.typography.headlineMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
      }
     }
     item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
       item { InfoBadge(recipe.category) }
       recipe.area?.let { area -> item { InfoBadge(area) } }
       item { InfoBadge(ingredientsLabel(recipe.ingredients.size)) }
      }
     }
     item {
      Column {
       TextButton(onClick = { ingredientsExpanded = !ingredientsExpanded }, modifier = Modifier.heightIn(min = Spacing.touch)) {
        Text("Ингредиенты (${recipe.ingredients.size})", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.width(Spacing.xs))
        Icon(if (ingredientsExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
         contentDescription = if (ingredientsExpanded) "Свернуть ингредиенты" else "Показать ингредиенты")
       }
       AnimatedVisibility(visible = ingredientsExpanded) {
        Column(Modifier.padding(start = Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
         recipe.ingredients.forEach { Text("•  $it", style = MaterialTheme.typography.bodyLarge) }
        }
       }
      }
     }
     item { SectionHeader("Приготовление", "Шагов: ${recipe.steps.size}") }
     itemsIndexed(recipe.steps) { index, step -> StepRow(index + 1, step) }
     item {
      Button(onClick = onFavoriteClick, modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.touch)) {
       Text(if (uiState.isFavorite) "Убрать из сохранённых" else "Сохранить рецепт")
      }
     }
    }
   }
  }
 }
}

@Composable
private fun StepRow(number: Int, text: String) {
 Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md), verticalAlignment = Alignment.Top) {
  Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(Spacing.lg + Spacing.xs)) {
   Box(contentAlignment = Alignment.Center) {
    Text("$number", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
   }
  }
  Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
 }
}

@Composable
fun SavedScreen(uiState: RecipesUiState, onRecipeClick: (Int) -> Unit, onFavoriteClick: (Int) -> Unit, onRetry: () -> Unit, onBack: () -> Unit) {
 Scaffold(topBar = { AppTopBar("Сохранённые", onBack = onBack) }) { padding ->
  LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
   when (uiState) {
    RecipesUiState.Loading -> item { LoadingState("Загружаем сохранённые…") }
    is RecipesUiState.Error -> item { ErrorState(uiState.message, onRetry) }
    is RecipesUiState.Success -> {
     if (uiState.favorites.isEmpty()) {
      item { EmptyState("Пока ничего не сохранено", "Нажмите на сердечко у рецепта, и он появится здесь.") }
     } else {
      item { SectionHeader("Моя кулинарная книга", recipesCountLabel(uiState.favorites.size)) }
      items(uiState.favorites, key = { it.id }) { recipe -> RecipeCard(recipe, true, { onRecipeClick(recipe.id) }, { onFavoriteClick(recipe.id) }) }
     }
    }
   }
  }
 }
}

// Previews for every screen in every state, built from fake UiState objects in PreviewData.kt.
@Preview(showBackground = true) @Composable private fun RecipesContentPreview() { RecipeBoxTheme { RecipesScreen(previewContentState, {}, {}, {}, {}, {}, {}, {}) } }
@Preview(showBackground = true) @Composable private fun RecipesLoadingPreview() { RecipeBoxTheme { RecipesScreen(previewLoadingState, {}, {}, {}, {}, {}, {}, {}) } }
@Preview(showBackground = true) @Composable private fun RecipesEmptyPreview() { RecipeBoxTheme { RecipesScreen(previewEmptyState, {}, {}, {}, {}, {}, {}, {}) } }
@Preview(showBackground = true) @Composable private fun RecipesErrorPreview() { RecipeBoxTheme { RecipesScreen(previewErrorState, {}, {}, {}, {}, {}, {}, {}) } }
@Preview(showBackground = true) @Composable private fun RecipesDarkPreview() { RecipeBoxTheme(true) { RecipesScreen(previewContentState, {}, {}, {}, {}, {}, {}, {}) } }

@Preview(showBackground = true) @Composable private fun DetailContentPreview() { RecipeBoxTheme { DetailScreen(previewDetailContent, {}, {}, {}) } }
@Preview(showBackground = true) @Composable private fun DetailLoadingPreview() { RecipeBoxTheme { DetailScreen(previewDetailLoading, {}, {}, {}) } }
@Preview(showBackground = true) @Composable private fun DetailErrorPreview() { RecipeBoxTheme { DetailScreen(previewDetailError, {}, {}, {}) } }
@Preview(showBackground = true) @Composable private fun DetailDarkPreview() { RecipeBoxTheme(true) { DetailScreen(previewDetailContent, {}, {}, {}) } }

@Preview(showBackground = true) @Composable private fun SavedContentPreview() { RecipeBoxTheme { SavedScreen(previewContentState, {}, {}, {}, {}) } }
@Preview(showBackground = true) @Composable private fun SavedLoadingPreview() { RecipeBoxTheme { SavedScreen(previewLoadingState, {}, {}, {}, {}) } }
@Preview(showBackground = true) @Composable private fun SavedEmptyPreview() { RecipeBoxTheme { SavedScreen(previewEmptyState, {}, {}, {}, {}) } }
@Preview(showBackground = true) @Composable private fun SavedErrorPreview() { RecipeBoxTheme { SavedScreen(previewErrorState, {}, {}, {}, {}) } }
@Preview(showBackground = true) @Composable private fun SavedDarkPreview() { RecipeBoxTheme(true) { SavedScreen(previewContentState, {}, {}, {}, {}) } }

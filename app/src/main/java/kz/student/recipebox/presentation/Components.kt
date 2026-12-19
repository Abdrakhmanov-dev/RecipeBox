package kz.student.recipebox.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kz.student.recipebox.R
import kz.student.recipebox.domain.model.Recipe
import kz.student.recipebox.presentation.theme.*

// Reusable building blocks. All colors come from MaterialTheme.colorScheme,
// all text styles from MaterialTheme.typography, all spacing from Spacing.

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(title: String, onBack: (() -> Unit)? = null, onSaved: (() -> Unit)? = null, onSignOut: (() -> Unit)? = null) {
 // Signing out can't be undone from this screen, so "Выйти" first asks for confirmation.
 // rememberSaveable keeps the dialog open after a screen rotation.
 var showSignOutDialog by rememberSaveable { mutableStateOf(false) }
 TopAppBar(
  title = { Text(title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis) },
  navigationIcon = { onBack?.let { IconButton(onClick = it, modifier = Modifier.size(Spacing.touch)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад") } } },
  actions = {
   onSaved?.let { IconButton(onClick = it, modifier = Modifier.size(Spacing.touch)) { Icon(Icons.Default.FavoriteBorder, "Открыть сохранённые рецепты") } }
   // SIS 7: "Sign out" returns to the login screen.
   if (onSignOut != null) {
    TextButton(onClick = { showSignOutDialog = true }, modifier = Modifier.heightIn(min = Spacing.touch)) { Text("Выйти") }
   }
  },
  colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
 )
 if (showSignOutDialog && onSignOut != null) {
  ConfirmDialog(
   title = "Выйти из аккаунта?",
   text = "Чтобы снова открыть рецепты, нужно будет войти по email и паролю.",
   confirmLabel = "Выйти",
   onConfirm = { showSignOutDialog = false; onSignOut() },
   onDismiss = { showSignOutDialog = false }
  )
 }
}

// Asks before an action that can't be undone. "Отмена" or a tap outside keeps everything as it was.
@Composable
fun ConfirmDialog(title: String, text: String, confirmLabel: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
 AlertDialog(
  onDismissRequest = onDismiss,
  containerColor = MaterialTheme.colorScheme.surfaceContainer, // the app's warm palette, not the default lilac
  title = { Text(title) },
  text = { Text(text) },
  confirmButton = { TextButton(onClick = onConfirm, modifier = Modifier.heightIn(min = Spacing.touch)) { Text(confirmLabel) } },
  dismissButton = { TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = Spacing.touch)) { Text("Отмена") } }
 )
}

@Composable
fun SectionHeader(title: String, subtitle: String, modifier: Modifier = Modifier) {
 Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
  Text(title, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
  Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
 }
}

@Composable
fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
 FilterChip(
  selected = selected, onClick = onClick, modifier = modifier.heightIn(min = Spacing.touch),
  label = { Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis) }
 )
}

// A small non-clickable label: cuisine, category, number of ingredients.
@Composable
fun InfoBadge(text: String, modifier: Modifier = Modifier) {
 Surface(modifier = modifier, shape = RoundedCornerShape(Spacing.sm), color = MaterialTheme.colorScheme.secondaryContainer) {
  Text(text, modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
   style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer, maxLines = 1)
 }
}

// Image from resources (res/drawable/dish.xml) with a meaningful description for screen readers.
@Composable
fun DishImage(description: String, modifier: Modifier = Modifier, imageUrl: String? = null) {
 val bowl = painterResource(R.drawable.dish)
 if (imageUrl == null) {
  Image(painter = bowl, contentDescription = description, modifier = modifier, contentScale = ContentScale.Crop)
 } else {
  // Coil downloads the photo in the background; the drawn bowl shows while it loads or if it fails.
  AsyncImage(model = imageUrl, contentDescription = description, modifier = modifier,
   placeholder = bowl, error = bowl, contentScale = ContentScale.Crop)
 }
}

@Composable
fun RecipeCard(recipe: Recipe, saved: Boolean, onOpen: () -> Unit, onToggleSaved: () -> Unit, modifier: Modifier = Modifier) {
 Card(onClick = onOpen, modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(Spacing.md),
  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
  Row(Modifier.padding(Spacing.sm), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
   DishImage("Фото блюда «${recipe.title}»", Modifier.size(width = 72.dp, height = 64.dp).clip(RoundedCornerShape(Spacing.sm)), recipe.imageUrl)
   Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
    Text(recipe.category.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    Text(recipe.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
     recipe.area?.let { InfoBadge(it) }
     InfoBadge(ingredientsLabel(recipe.ingredients.size))
    }
   }
   IconButton(onClick = onToggleSaved, modifier = Modifier.size(Spacing.touch)) {
    Icon(if (saved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
     if (saved) "Убрать «${recipe.title}» из сохранённых" else "Сохранить «${recipe.title}»", tint = MaterialTheme.colorScheme.primary)
   }
  }
 }
}

@Composable
fun EmptyState(title: String, message: String, modifier: Modifier = Modifier) {
 Column(modifier.fillMaxWidth().padding(Spacing.lg), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
  Icon(Icons.Default.FavoriteBorder, contentDescription = null, modifier = Modifier.size(Spacing.touch), tint = MaterialTheme.colorScheme.primary)
  Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
  Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
 }
}

// Loading state: a spinner while Retrofit waits for the server.
@Composable
fun LoadingState(message: String, modifier: Modifier = Modifier) {
 Column(modifier.fillMaxWidth().padding(Spacing.lg), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
  CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
  Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
 }
}

// Error state: the message from the ViewModel and a Retry button that sends onRetry up to the ViewModel.
@Composable
fun ErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
 Column(modifier.fillMaxWidth().padding(Spacing.lg), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
  Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(Spacing.touch), tint = MaterialTheme.colorScheme.error)
  Text("Что-то пошло не так", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
  Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
  Button(onClick = onRetry, modifier = Modifier.heightIn(min = Spacing.touch)) {
   Icon(Icons.Default.Refresh, contentDescription = null)
   Spacer(Modifier.width(Spacing.sm))
   Text("Повторить")
  }
 }
}

// Text formatting for the UI (not business logic).
fun ingredientsLabel(count: Int): String = "Ингредиентов: $count"

// Russian plural for the count line: 1 рецепт, 3 рецепта, 12 рецептов.
fun recipesCountLabel(count: Int): String {
 val mod100 = count % 100
 val mod10 = count % 10
 val word = when {
  mod100 in 11..14 -> "рецептов"
  mod10 == 1 -> "рецепт"
  mod10 in 2..4 -> "рецепта"
  else -> "рецептов"
 }
 return "$count $word"
}

@Preview @Composable private fun TopBarPreview() { RecipeBoxTheme { AppTopBar("Рецепт", onBack = {}) } }
@Preview(showBackground = true) @Composable private fun HeaderPreview() { RecipeBoxTheme { SectionHeader("Что приготовим?", "38 рецептов") } }
@Preview @Composable private fun ChipPreview() { RecipeBoxTheme { CategoryChip("Beef", true, {}) } }
@Preview @Composable private fun BadgePreview() { RecipeBoxTheme { InfoBadge("British") } }
@Preview @Composable private fun ImagePreview() { RecipeBoxTheme { DishImage("Иллюстрация блюда", Modifier.fillMaxWidth().height(140.dp)) } }
@Preview @Composable private fun CardPreview() { RecipeBoxTheme { RecipeCard(previewRecipes[1], true, {}, {}) } }
@Preview @Composable private fun CardDarkPreview() { RecipeBoxTheme(darkTheme = true) { RecipeCard(previewRecipes[0], false, {}, {}) } }
@Preview(showBackground = true) @Composable private fun EmptyPreview() { RecipeBoxTheme { EmptyState("Пока пусто", "Нажмите на сердечко у рецепта") } }
@Preview(showBackground = true) @Composable private fun LoadingPreview() { RecipeBoxTheme { LoadingState("Загружаем рецепты…") } }
@Preview(showBackground = true) @Composable private fun ErrorPreview() { RecipeBoxTheme { ErrorState("Нет подключения к интернету.", {}) } }

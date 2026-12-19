package kz.student.recipebox

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kz.student.recipebox.presentation.RecipesUiState
import kz.student.recipebox.presentation.RecipesViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecipesViewModelTest {
 private val dispatcher = StandardTestDispatcher()

 @Before fun setUp() { Dispatchers.setMain(dispatcher) }
 @After fun tearDown() { Dispatchers.resetMain() }

 // Reads the state and fails the test if it is not Success.
 private fun RecipesViewModel.success(): RecipesUiState.Success {
  val state = uiState.value
  assertTrue("Expected Success but was $state", state is RecipesUiState.Success)
  return state as RecipesUiState.Success
 }

 @Test
 fun startsAsLoading_thenSuccessWithAllRecipes() = runTest(dispatcher) {
  val repository = FakeRecipeRepository()
  val viewModel = RecipesViewModel(repository)
  assertEquals(RecipesUiState.Loading, viewModel.uiState.value)

  advanceUntilIdle() // skips the repository's delay()

  assertEquals(repository.recipes.size, viewModel.success().recipes.size)
 }

 @Test
 fun noInternet_givesErrorWithMessage() = runTest(dispatcher) {
  val viewModel = RecipesViewModel(FakeRecipeRepository(shouldFail = true))
  advanceUntilIdle()

  val state = viewModel.uiState.value
  assertTrue(state is RecipesUiState.Error)
  assertTrue((state as RecipesUiState.Error).message.contains("интернет"))
 }

 @Test
 fun onRetry_afterInternetIsBack_givesSuccess() = runTest(dispatcher) {
  val repository = FakeRecipeRepository(shouldFail = true)
  val viewModel = RecipesViewModel(repository)
  advanceUntilIdle()
  assertTrue(viewModel.uiState.value is RecipesUiState.Error)

  repository.shouldFail = false // Wi-Fi turned back on
  viewModel.onRetry()
  advanceUntilIdle()

  assertEquals(5, viewModel.success().recipes.size)
 }

 @Test
 fun onCategorySelected_keepsOnlyThatCategory() = runTest(dispatcher) {
  val viewModel = RecipesViewModel(FakeRecipeRepository())
  advanceUntilIdle()

  viewModel.onCategorySelected("Beef")

  val state = viewModel.success()
  assertEquals("Beef", state.selectedCategory)
  assertEquals(listOf("Beef Lo Mein", "Beef Bourguignon"), state.recipes.map { it.title })
 }

 @Test
 fun onSearchChange_findsByIngredient() = runTest(dispatcher) {
  val viewModel = RecipesViewModel(FakeRecipeRepository())
  advanceUntilIdle()

  viewModel.onSearchChange("tahini")

  assertEquals(listOf("Baba Ghanoush"), viewModel.success().recipes.map { it.title })
 }

 @Test
 fun onSearchChange_withNoMatches_givesEmptyList() = runTest(dispatcher) {
  val viewModel = RecipesViewModel(FakeRecipeRepository())
  advanceUntilIdle()

  viewModel.onSearchChange("pizza")

  assertTrue(viewModel.success().recipes.isEmpty())
 }

 @Test
 fun onSortToggle_sortsByName() = runTest(dispatcher) {
  val viewModel = RecipesViewModel(FakeRecipeRepository())
  advanceUntilIdle()

  viewModel.onSortToggle()

  val titles = viewModel.success().recipes.map { it.title }
  assertEquals(titles.sortedBy { it.lowercase() }, titles)
  assertEquals("Baba Ghanoush", titles.first())
 }

 @Test
 fun onFavoriteClick_savesRecipe() = runTest(dispatcher) {
  val viewModel = RecipesViewModel(FakeRecipeRepository())
  advanceUntilIdle()

  viewModel.onFavoriteClick(2)
  advanceUntilIdle()

  assertEquals(setOf(2), viewModel.success().favoriteIds)
  assertEquals("Bakewell tart", viewModel.success().favorites.single().title)
 }
}

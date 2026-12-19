package kz.student.recipebox

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kz.student.recipebox.presentation.DetailRoute
import kz.student.recipebox.presentation.LoginRoute
import kz.student.recipebox.presentation.RecipesRoute
import kz.student.recipebox.presentation.SavedRoute
import kz.student.recipebox.presentation.SessionViewModel
import kz.student.recipebox.presentation.theme.RecipeBoxTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
 // Koin creates it (viewModel { SessionViewModel(get()) }); the Activity builds nothing itself.
 // The screens' ViewModels come from koinViewModel() inside the routes.
 private val sessionViewModel: SessionViewModel by viewModel()

 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  Log.d(TAG, "onCreate (savedInstanceState = ${if (savedInstanceState == null) "null" else "present"})")
  enableEdgeToEdge()
  setContent { RecipeBoxTheme { RecipeBoxNavHost(sessionViewModel) } }
 }

 override fun onStart() { super.onStart(); Log.d(TAG, "onStart") }
 override fun onResume() { super.onResume(); Log.d(TAG, "onResume") }
 override fun onPause() { super.onPause(); Log.d(TAG, "onPause") }
 override fun onStop() { super.onStop(); Log.d(TAG, "onStop") }
 override fun onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy (isChangingConfigurations = $isChangingConfigurations)") }

 private companion object {
  const val TAG = "MainActivity"
 }
}

private const val ROUTE_LOGIN = "login"
private const val ROUTE_RECIPES = "recipes"
private const val ROUTE_SAVED = "saved"
private const val ROUTE_DETAIL = "detail/{id}"

@Composable
private fun RecipeBoxNavHost(sessionViewModel: SessionViewModel) {
 val navController = rememberNavController()
 // SIS 7: the first screen depends on the saved Firebase session. Picked once, when the NavHost is created.
 val startDestination = remember { if (sessionViewModel.isSignedIn) ROUTE_RECIPES else ROUTE_LOGIN }
 val backStackEntry by navController.currentBackStackEntryAsState()
 val currentRoute = backStackEntry?.destination?.route
 val openRecipe: (Int) -> Unit = { id -> navController.navigate("detail/$id") { launchSingleTop = true } }

 Scaffold(
  bottomBar = {
   // Bottom navigation between the two main sections; hidden on the recipe and login screens.
   if (currentRoute != ROUTE_DETAIL && currentRoute != ROUTE_LOGIN && currentRoute != null) {
    NavigationBar {
     NavigationBarItem(selected = currentRoute == ROUTE_RECIPES, onClick = { navController.openTab(ROUTE_RECIPES) },
      icon = { Icon(Icons.Default.Home, contentDescription = null) }, label = { Text("Рецепты") })
     NavigationBarItem(selected = currentRoute == ROUTE_SAVED, onClick = { navController.openTab(ROUTE_SAVED) },
      icon = { Icon(Icons.Default.Favorite, contentDescription = null) }, label = { Text("Сохранённые") })
    }
   }
  }
 ) { padding ->
  NavHost(navController, startDestination = startDestination, modifier = Modifier.padding(padding).consumeWindowInsets(padding)) {
   composable(ROUTE_LOGIN) {
    // After sign-in the login screen is removed from the back stack, so Back does not return to it.
    LoginRoute(onSignedIn = {
     navController.navigate(ROUTE_RECIPES) { popUpTo(ROUTE_LOGIN) { inclusive = true } }
    })
   }
   composable(ROUTE_RECIPES) {
    RecipesRoute(
     onRecipeClick = openRecipe,
     onSavedClick = { navController.openTab(ROUTE_SAVED) },
     onSignOut = {
      sessionViewModel.signOut()
      // Clear the whole back stack and show the login screen.
      navController.navigate(ROUTE_LOGIN) { popUpTo(navController.graph.id) { inclusive = true } }
     }
    )
   }
   composable(ROUTE_SAVED) {
    SavedRoute(onRecipeClick = openRecipe, onBack = { navController.popBackStack() })
   }
   composable(ROUTE_DETAIL, arguments = listOf(navArgument("id") { type = NavType.IntType })) {
    DetailRoute(onBack = { navController.popBackStack() })
   }
  }
 }
}

// Switch tabs without piling up copies of the same screen in the back stack.
// The recipes screen is always the bottom of the stack after sign-in, so we pop up to it.
private fun NavHostController.openTab(route: String) {
 navigate(route) {
  popUpTo(ROUTE_RECIPES) { saveState = true }
  launchSingleTop = true
  restoreState = true
 }
}

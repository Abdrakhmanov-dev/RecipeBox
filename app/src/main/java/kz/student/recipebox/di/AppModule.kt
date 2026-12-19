package kz.student.recipebox.di

import kz.student.recipebox.data.local.FavoritesStorage
import kz.student.recipebox.data.local.SharedPrefsFavoritesStorage
import kz.student.recipebox.data.repository.AuthRepositoryImpl
import kz.student.recipebox.data.repository.RecipeRepositoryImpl
import kz.student.recipebox.domain.repository.AuthRepository
import kz.student.recipebox.domain.repository.RecipeRepository
import kz.student.recipebox.presentation.DetailViewModel
import kz.student.recipebox.presentation.LoginViewModel
import kz.student.recipebox.presentation.RecipesViewModel
import kz.student.recipebox.presentation.SessionViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

// SIS 6/7: data and presentation layer. get() = "Koin, give me whatever type this parameter needs".
val appModule = module {
 // Saved recipes on the phone. androidContext() is the Application passed to startKoin.
 single<FavoritesStorage> { SharedPrefsFavoritesStorage(androidContext()) }

 // Bound to the INTERFACES: ViewModels never see the Impl classes.
 // RecipeRepositoryImpl(MealApi from networkModule, FavoritesStorage above).
 single<RecipeRepository> { RecipeRepositoryImpl(get(), get()) }
 // AuthRepositoryImpl(FirebaseAuth from firebaseModule).
 single<AuthRepository> { AuthRepositoryImpl(get()) }

 // viewModel (not single/factory): Koin stores it in the ViewModelStore, so it survives rotation.
 viewModel { RecipesViewModel(get()) }
 // The first get() is SavedStateHandle: Koin fills it with the navigation arguments ("id").
 viewModel { DetailViewModel(get(), get()) }
 viewModel { LoginViewModel(get()) }
 viewModel { SessionViewModel(get()) }
}

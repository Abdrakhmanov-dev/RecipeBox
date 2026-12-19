package kz.student.recipebox.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.student.recipebox.domain.repository.AuthRepository
import kotlin.coroutines.cancellation.CancellationException

// Everything the login screen shows. Only val: a new state is made with copy().
data class LoginUiState(
 val email: String = "",
 val password: String = "",
 val isLoading: Boolean = false,   // true while Firebase answers: the buttons are disabled
 val error: String? = null,        // readable message, never the raw e.message
 val isSignedIn: Boolean = false   // true -> the screen navigates to the recipes
)

// SIS 7, Step 3. Gets AuthRepository (the interface) from Koin; knows nothing about FirebaseAuth.
class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {
 private val _uiState = MutableStateFlow(LoginUiState())
 val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

 fun onEmailChange(email: String) = _uiState.update { it.copy(email = email, error = null) }
 fun onPasswordChange(password: String) = _uiState.update { it.copy(password = password, error = null) }

 fun onSignIn() = submit { email, password -> authRepository.signIn(email, password) }
 fun onSignUp() = submit { email, password -> authRepository.signUp(email, password) }

 // Sign in and sign up work the same way: check the fields, show loading, call Firebase,
 // then either mark the user as signed in or show a readable error.
 private fun submit(action: suspend (email: String, password: String) -> Unit) {
  val state = _uiState.value
  if (state.isLoading) return
  val email = state.email.trim()
  if (email.isEmpty() || state.password.isEmpty()) {
   _uiState.update { it.copy(error = "Введите email и пароль.") }
   return
  }
  viewModelScope.launch {
   _uiState.update { it.copy(isLoading = true, error = null) }
   try {
    action(email, state.password)
    _uiState.update { it.copy(isLoading = false, isSignedIn = true) }
   } catch (e: CancellationException) {
    throw e // the ViewModel is being destroyed: not an error
   } catch (e: Exception) {
    _uiState.update { it.copy(isLoading = false, error = e.toUserMessage()) }
   }
  }
 }
}

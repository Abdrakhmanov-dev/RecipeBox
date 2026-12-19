package kz.student.recipebox.presentation

import androidx.lifecycle.ViewModel
import kz.student.recipebox.domain.repository.AuthRepository

// SIS 7: knows whether someone is signed in (to pick the first screen) and signs out.
// Lives in MainActivity, so MainActivity itself never touches the repository.
class SessionViewModel(private val authRepository: AuthRepository) : ViewModel() {
 // Firebase keeps the session after the app is killed, so a signed-in user skips the login screen.
 val isSignedIn: Boolean
  get() = authRepository.currentUserId != null

 fun signOut() = authRepository.signOut()
}

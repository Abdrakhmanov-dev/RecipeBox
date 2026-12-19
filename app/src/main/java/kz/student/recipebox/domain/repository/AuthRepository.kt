package kz.student.recipebox.domain.repository

// SIS 7: the contract for signing in. Plain Kotlin: no Firebase here.
// Everything in the app hangs off the user's uid, so the repository exposes it.
interface AuthRepository {
 // null means nobody is signed in.
 val currentUserId: String?

 // Both throw if Firebase says no (wrong password, email already used, no network...).
 // The ViewModel catches the exception and turns it into a readable message.
 suspend fun signIn(email: String, password: String)
 suspend fun signUp(email: String, password: String)

 fun signOut()
}

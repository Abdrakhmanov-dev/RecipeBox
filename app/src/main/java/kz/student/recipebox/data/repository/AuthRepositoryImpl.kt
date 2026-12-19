package kz.student.recipebox.data.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import kz.student.recipebox.domain.repository.AuthRepository

// The real AuthRepository. FirebaseAuth comes from Koin through the constructor
// (see di/AppModule.kt), so this class never calls Firebase.auth itself.
class AuthRepositoryImpl(private val auth: FirebaseAuth) : AuthRepository {

 // Firebase keeps the session on the phone, so after the app is killed currentUser is still there.
 override val currentUserId: String?
  get() = auth.currentUser?.uid

 // signInWithEmailAndPassword returns a Task; await() (kotlinx-coroutines-play-services)
 // suspends until it finishes and throws the Firebase exception if it failed.
 override suspend fun signIn(email: String, password: String) {
  auth.signInWithEmailAndPassword(email, password).await()
 }

 // Creating an account also signs the user in.
 override suspend fun signUp(email: String, password: String) {
  auth.createUserWithEmailAndPassword(email, password).await()
 }

 override fun signOut() = auth.signOut()
}

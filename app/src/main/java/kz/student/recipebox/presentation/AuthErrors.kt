package kz.student.recipebox.presentation

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

// SIS 7: Firebase exception -> a sentence a user can understand. We never show the raw e.message.
// Order matters: FirebaseAuthWeakPasswordException is a subclass of FirebaseAuthInvalidCredentialsException,
// so it must be checked first, otherwise a weak password would show "wrong email or password".
fun Throwable.toUserMessage(): String = when (this) {
 is FirebaseAuthWeakPasswordException -> "Слишком простой пароль. Нужно минимум 6 символов."
 is FirebaseAuthInvalidCredentialsException ->
  if (errorCode == "ERROR_INVALID_EMAIL") "Неверный формат email." else "Неверный email или пароль."
 is FirebaseAuthInvalidUserException -> "Неверный email или пароль."          // no such user or account disabled
 is FirebaseAuthUserCollisionException -> "Аккаунт с этим email уже существует."
 is FirebaseNetworkException -> "Нет подключения к интернету. Попробуйте ещё раз."
 is FirebaseTooManyRequestsException -> "Слишком много попыток. Подождите немного и попробуйте снова."
 else -> "Что-то пошло не так. Попробуйте ещё раз."
}

package kz.student.recipebox.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kz.student.recipebox.presentation.theme.RecipeBoxTheme
import kz.student.recipebox.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel

// Route: knows the ViewModel, reads its state and opens the recipes after a successful sign-in.
@Composable
fun LoginRoute(onSignedIn: () -> Unit, viewModel: LoginViewModel = koinViewModel()) {
 val uiState by viewModel.uiState.collectAsStateWithLifecycle()
 LaunchedEffect(uiState.isSignedIn) {
  if (uiState.isSignedIn) onSignedIn()
 }
 LoginScreen(
  uiState = uiState,
  onEmailChange = viewModel::onEmailChange,
  onPasswordChange = viewModel::onPasswordChange,
  onSignIn = viewModel::onSignIn,
  onSignUp = viewModel::onSignUp
 )
}

// Screen: stateless, only draws LoginUiState and calls the lambdas.
@Composable
fun LoginScreen(
 uiState: LoginUiState,
 onEmailChange: (String) -> Unit,
 onPasswordChange: (String) -> Unit,
 onSignIn: () -> Unit,
 onSignUp: () -> Unit
) {
 Column(
  Modifier.fillMaxSize().padding(Spacing.lg),
  verticalArrangement = Arrangement.spacedBy(Spacing.md, Alignment.CenterVertically)
 ) {
  Text("RecipeBox", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
  Text("Войдите или создайте аккаунт, чтобы продолжить.", style = MaterialTheme.typography.bodyMedium)

  OutlinedTextField(
   value = uiState.email,
   onValueChange = onEmailChange,
   modifier = Modifier.fillMaxWidth(),
   label = { Text("Email") },
   singleLine = true,
   enabled = !uiState.isLoading,
   keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
  )
  OutlinedTextField(
   value = uiState.password,
   onValueChange = onPasswordChange,
   modifier = Modifier.fillMaxWidth(),
   label = { Text("Пароль (минимум 6 символов)") },
   singleLine = true,
   enabled = !uiState.isLoading,
   visualTransformation = PasswordVisualTransformation(),
   keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done)
  )

  uiState.error?.let { message ->
   Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
  }

  // While Firebase answers, both buttons are disabled so the user cannot send the request twice.
  Button(
   onClick = onSignIn,
   enabled = !uiState.isLoading,
   modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.touch)
  ) {
   if (uiState.isLoading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
   else Text("Войти")
  }
  OutlinedButton(
   onClick = onSignUp,
   enabled = !uiState.isLoading,
   modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.touch)
  ) {
   Text("Создать аккаунт")
  }
 }
}

@Preview(showBackground = true) @Composable private fun LoginPreview() {
 RecipeBoxTheme { LoginScreen(LoginUiState(email = "student@kbtu.kz"), {}, {}, {}, {}) }
}
@Preview(showBackground = true) @Composable private fun LoginErrorPreview() {
 RecipeBoxTheme { LoginScreen(LoginUiState(email = "student@kbtu.kz", error = "Неверный email или пароль."), {}, {}, {}, {}) }
}
@Preview(showBackground = true) @Composable private fun LoginLoadingPreview() {
 RecipeBoxTheme { LoginScreen(LoginUiState(email = "student@kbtu.kz", password = "secret", isLoading = true), {}, {}, {}, {}) }
}

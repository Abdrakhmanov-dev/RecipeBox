package kz.student.recipebox.domain.model

// The app's own model. Plain Kotlin: no Retrofit, no Gson, no Android.
// Screens and ViewModels only ever see this class, never the API class (MealDto).
data class Recipe(
 val id: Int,
 val title: String,
 val category: String,
 val area: String?,          // cuisine, e.g. "British"; the API sometimes has none
 val ingredients: List<String>,
 val steps: List<String>,
 val imageUrl: String? = null // photo of the dish from the server; null -> the drawn bowl is shown
)

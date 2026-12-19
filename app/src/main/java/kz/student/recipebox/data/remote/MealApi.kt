package kz.student.recipebox.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

// Describes the TheMealDB endpoints. Retrofit writes the real implementation of this interface.
// Full URL = BASE_URL from di/NetworkModule.kt + the path in @GET + the @Query parameters.
// Koin creates the real implementation once: single { get<Retrofit>().create(MealApi::class.java) }.
interface MealApi {
 // https://www.themealdb.com/api/json/v1/1/search.php?f=b  -> all meals starting with "b"
 @GET("search.php")
 suspend fun searchByFirstLetter(@Query("f") letter: String): MealsResponse

 // https://www.themealdb.com/api/json/v1/1/lookup.php?i=52795  -> one meal by id
 @GET("lookup.php")
 suspend fun lookupMeal(@Query("i") id: String): MealsResponse
}

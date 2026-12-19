package kz.student.recipebox.di

import kz.student.recipebox.data.remote.MealApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Must end with "/": the paths in MealApi ("search.php") are added after it.
private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

// SIS 6: network layer. Everything here is single: ONE OkHttpClient, ONE Retrofit and ONE MealApi
// for the whole app. Building them again for every screen would waste memory and connections.
val networkModule = module {
 // OkHttp sends the HTTP requests. The interceptor prints every request and response in Logcat (tag okhttp.OkHttpClient).
 single {
  OkHttpClient.Builder()
   .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
   .build()
 }

 // Retrofit turns MealApi into real HTTP calls. client(get()): Koin gives the OkHttpClient above.
 single {
  Retrofit.Builder()
   .baseUrl(BASE_URL)
   .client(get())
   .addConverterFactory(GsonConverterFactory.create())   // JSON -> MealsResponse / MealDto
   .build()
 }

 // The API interface. get<Retrofit>() asks Koin for the Retrofit above.
 single<MealApi> { get<Retrofit>().create(MealApi::class.java) }
}

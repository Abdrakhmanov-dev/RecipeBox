plugins {
 id("com.android.application")
 id("org.jetbrains.kotlin.android")
 id("org.jetbrains.kotlin.plugin.compose")
 id("io.github.takahirom.roborazzi")
 alias(libs.plugins.google.services)
}
android {
 namespace = "kz.student.recipebox"
 compileSdk = 35
 defaultConfig {
  applicationId = "kz.student.recipebox"
  minSdk = 24
  targetSdk = 35
  versionCode = 1
  versionName = "1.0"
 }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
 buildFeatures { compose = true }
 // android.util.Log returns default values in local unit tests instead of throwing.
 testOptions {
  unitTests.isReturnDefaultValues = true
  // Screenshot tests (Robolectric) need app resources such as res/drawable/dish.xml.
  unitTests.isIncludeAndroidResources = true
 }
}
dependencies {
 implementation(platform("androidx.compose:compose-bom:2025.04.01"))
 implementation("androidx.activity:activity-compose:1.10.1")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.ui:ui-tooling-preview")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.material:material-icons-core")
 implementation("androidx.navigation:navigation-compose:2.8.9")
 implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
 implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
 // Retrofit: HTTP calls to the recipe API; Gson converter turns JSON into Kotlin classes.
 implementation("com.squareup.retrofit2:retrofit:2.11.0")
 implementation("com.squareup.retrofit2:converter-gson:2.11.0")
 // SIS 6: OkHttp client with a logging interceptor (requests and responses in Logcat).
 implementation(libs.okhttp)
 implementation(libs.okhttp.logging)
 // Final project: Coil loads the dish photos from TheMealDB (with the drawn bowl as placeholder).
 implementation(libs.coil.compose)
 implementation(libs.coil.network.okhttp)
 // SIS 7: Firebase through the BoM (one version for all Firebase libraries). No -ktx artifacts.
 implementation(platform(libs.firebase.bom))
 implementation(libs.firebase.auth)
 implementation(libs.firebase.firestore)
 implementation(libs.firebase.messaging)
 implementation(libs.firebase.analytics)
 implementation(libs.kotlinx.coroutines.play.services) // for .await() on Firebase Tasks
 // SIS 6: Koin builds every dependency; SIS 7: it also provides Firebase.
 implementation(platform(libs.koin.bom))
 implementation(libs.koin.android)
 implementation(libs.koin.androidx.compose)
 testImplementation("junit:junit:4.13.2")
 testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
 // Screenshot tests: Robolectric runs Android in the JVM, Roborazzi saves composables as PNG.
 testImplementation("org.robolectric:robolectric:4.14.1")
 testImplementation("io.github.takahirom.roborazzi:roborazzi:1.43.0")
 testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.43.0")
 testImplementation("androidx.compose.ui:ui-test-junit4")
 debugImplementation("androidx.compose.ui:ui-test-manifest")
 debugImplementation("androidx.compose.ui:ui-tooling")
}

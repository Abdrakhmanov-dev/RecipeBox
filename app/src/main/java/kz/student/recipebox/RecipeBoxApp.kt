package kz.student.recipebox

import android.app.Application
import kz.student.recipebox.di.appModule
import kz.student.recipebox.di.firebaseModule
import kz.student.recipebox.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin

// Created once per app process. Starts Koin with all modules; from here on
// Koin decides which real implementation each interface gets (see the di/ package).
// Registered in AndroidManifest.xml: android:name=".RecipeBoxApp".
class RecipeBoxApp : Application() {
 override fun onCreate() {
  super.onCreate()
  // Robolectric screenshot tests create a new Application for every test in the same JVM,
  // and Koin may be started only once, so start it only if it is not running yet.
  if (GlobalContext.getOrNull() == null) {
   startKoin {
    androidLogger()                    // Koin writes what it creates to Logcat
    androidContext(this@RecipeBoxApp)  // needed for androidContext() in appModule
    modules(networkModule, firebaseModule, appModule)
   }
  }
 }
}

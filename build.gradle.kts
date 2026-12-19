plugins {
 id("com.android.application") version "8.9.2" apply false
 id("org.jetbrains.kotlin.android") version "2.1.20" apply false
 id("org.jetbrains.kotlin.plugin.compose") version "2.1.20" apply false
 id("io.github.takahirom.roborazzi") version "1.43.0" apply false
 // SIS 7: Google services plugin reads app/google-services.json.
 alias(libs.plugins.google.services) apply false
}

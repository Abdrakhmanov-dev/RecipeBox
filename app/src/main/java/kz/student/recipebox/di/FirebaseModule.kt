package kz.student.recipebox.di

import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import org.koin.dsl.module

// SIS 7, Step 2. The ONLY place that touches Firebase.auth / Firebase.firestore / Firebase.analytics.
// single = one shared instance for the whole app. Repositories get them through their constructors.
val firebaseModule = module {
 single { Firebase.auth }
 single { Firebase.firestore }   // used in Part 2 (Firestore)
 single { Firebase.analytics }   // used in Part 2 (Analytics)
}

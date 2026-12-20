package com.projectF.app.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException

/** Turns a Firebase error into a short text for the player. */
fun Throwable.toUserMessage(wrongCredentials: String = "Wrong email or password"): String =
    when (this) {
        // WeakPassword is a kind of InvalidCredentials, so it must come first.
        is FirebaseAuthWeakPasswordException -> "Password is too weak (at least 6 characters)"
        is FirebaseAuthUserCollisionException -> "This email is already registered"
        is FirebaseAuthInvalidUserException -> "No account with this email"
        is FirebaseAuthInvalidCredentialsException -> wrongCredentials
        is FirebaseNetworkException -> "No internet connection"
        is FirebaseTooManyRequestsException -> "Too many attempts. Try again later"
        is FirebaseFirestoreException -> when (code) {
            FirebaseFirestoreException.Code.UNAVAILABLE -> "No internet connection"
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "No permission. Check the Firestore rules"
            else -> "Server error (${code.name.lowercase()})"
        }
        else -> message ?: "Something went wrong"
    }

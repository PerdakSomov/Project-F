package com.projectF.app.data

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

/** Everything about the account: sign up, sign in, sign out, change email, delete. */
object AuthRepository {
    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    /** Id of the signed-in user, or null when nobody is signed in. */
    val currentUid: String? get() = auth.currentUser?.uid

    suspend fun register(email: String, password: String): String {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        return result.user?.uid ?: error("Registration failed")
    }

    suspend fun login(email: String, password: String): String {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        return result.user?.uid ?: error("Login failed")
    }

    fun logout() {
        auth.signOut()
    }

    /** Checks the password again. Needed before changing the email or deleting the account. */
    suspend fun reauthenticate(password: String) {
        val user = auth.currentUser ?: error("Not signed in")
        val email = user.email ?: error("This account has no email")
        user.reauthenticate(EmailAuthProvider.getCredential(email, password)).await()
    }

    /**
     * Sends a confirmation link to the NEW email. The email really changes
     * only after the player opens that link.
     */
    suspend fun changeEmail(newEmail: String, password: String) {
        reauthenticate(password)
        val user = auth.currentUser ?: error("Not signed in")
        user.verifyBeforeUpdateEmail(newEmail).await()
    }

    suspend fun deleteUser() {
        val user = auth.currentUser ?: error("Not signed in")
        user.delete().await()
    }
}

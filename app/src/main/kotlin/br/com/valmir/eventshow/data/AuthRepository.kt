package br.com.valmir.eventshow.data

import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

object AuthRepository {

    private val auth = Firebase.auth

    val isSignedIn: Boolean
        get() = auth.currentUser != null

    suspend fun signIn(email: String, password: String) {
        withAuthTimeout { auth.signInWithEmailAndPassword(email, password).await() }
    }

    suspend fun signUp(email: String, password: String) {
        withAuthTimeout { auth.createUserWithEmailAndPassword(email, password).await() }
    }

    suspend fun signInWithGoogle(idToken: String) {
        withAuthTimeout { auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await() }
    }

    fun signOut() {
        auth.signOut()
    }

    private suspend fun <T> withAuthTimeout(block: suspend () -> T): T =
        try {
            withTimeout(AUTH_TIMEOUT_MS) { block() }
        } catch (e: TimeoutCancellationException) {
            throw FirebaseNetworkException("Tempo de conexão esgotado.")
        }

    private const val AUTH_TIMEOUT_MS = 30_000L
}

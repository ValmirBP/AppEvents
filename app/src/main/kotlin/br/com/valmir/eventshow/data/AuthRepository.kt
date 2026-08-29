package br.com.valmir.eventshow.data

import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

object AuthRepository {

    private val auth = Firebase.auth

    private val _isSignedIn = MutableStateFlow<Boolean?>(null)

    /**
     * Null enquanto o Firebase ainda não confirmou a sessão restaurada (ou
     * a ausência dela). Também reage a um login que só se confirma depois
     * que a tela já mostrou um erro de timeout.
     */
    val isSignedInFlow: StateFlow<Boolean?> = _isSignedIn.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            _isSignedIn.value = firebaseAuth.currentUser != null
        }
    }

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

package br.com.valmir.eventshow.ui.login

import android.content.Context
import androidx.annotation.StringRes
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.valmir.eventshow.R
import br.com.valmir.eventshow.data.AuthRepository
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.firebase.FirebaseNetworkException
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    @StringRes val errorRes: Int? = null,
    val signedIn: Boolean = false,
)

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorRes = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorRes = null) }
    }

    fun signIn() {
        val state = _uiState.value
        if (state.loading) return
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(errorRes = R.string.error_fill_fields) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, errorRes = null) }
            try {
                AuthRepository.signIn(state.email.trim(), state.password)
                _uiState.update { it.copy(signedIn = true) }
            } catch (e: FirebaseNetworkException) {
                _uiState.update { it.copy(loading = false, errorRes = R.string.error_network) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(loading = false, errorRes = R.string.error_invalid_credentials) }
            }
        }
    }

    fun signInWithGoogle(context: Context) {
        if (_uiState.value.loading) return
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, errorRes = null) }
            try {
                val option = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(context.getString(R.string.default_web_client_id))
                    .build()
                val response = CredentialManager.create(context)
                    .getCredential(context, GetCredentialRequest(listOf(option)))
                val credential = response.credential
                require(
                    credential is CustomCredential &&
                        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                )
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                AuthRepository.signInWithGoogle(idToken)
                _uiState.update { it.copy(signedIn = true) }
            } catch (e: GetCredentialCancellationException) {
                _uiState.update { it.copy(loading = false) }
            } catch (e: NoCredentialException) {
                _uiState.update { it.copy(loading = false, errorRes = R.string.error_google_no_account) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(loading = false, errorRes = R.string.error_google_sign_in) }
            }
        }
    }
}

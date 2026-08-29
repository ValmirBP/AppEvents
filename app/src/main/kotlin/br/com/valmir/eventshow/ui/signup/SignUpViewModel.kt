package br.com.valmir.eventshow.ui.signup

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.valmir.eventshow.R
import br.com.valmir.eventshow.data.AuthRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignUpUiState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    @StringRes val errorRes: Int? = null,
    val signedUp: Boolean = false,
)

class SignUpViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorRes = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorRes = null) }
    }

    fun signUp() {
        val state = _uiState.value
        if (state.loading) return
        val errorRes = when {
            state.email.isBlank() || state.password.isBlank() -> R.string.error_fill_fields
            state.password.length < 6 -> R.string.error_short_password
            else -> null
        }
        if (errorRes != null) {
            _uiState.update { it.copy(errorRes = errorRes) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, errorRes = null) }
            try {
                AuthRepository.signUp(state.email.trim(), state.password)
                _uiState.update { it.copy(signedUp = true) }
            } catch (e: FirebaseAuthUserCollisionException) {
                _uiState.update { it.copy(loading = false, errorRes = R.string.error_email_in_use) }
            } catch (e: FirebaseNetworkException) {
                _uiState.update { it.copy(loading = false, errorRes = R.string.error_network) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(loading = false, errorRes = R.string.error_sign_up) }
            }
        }
    }
}

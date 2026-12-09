package com.pam.fintrack.viewmodel

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.pam.fintrack.data.remote.AuthRequest
import com.pam.fintrack.data.remote.GoogleIdTokenRequest
import com.pam.fintrack.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val userId: String? = null,
    val userName: String? = null,
    val userEmail: String? = null,
    val errorMessage: String? = null
)

class AuthViewModel : ViewModel() {

    private val _authState = MutableStateFlow(AuthUiState())
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val webClientId = "612614320338-980nmsrlts9n7crcd2k2ekilj8vudr90.apps.googleusercontent.com"

    fun loginWithEmail(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthUiState(errorMessage = "Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthUiState(isLoading = true)
            try {
                val res = RetrofitClient.apiService.signInWithEmail(AuthRequest(email, password))
                RetrofitClient.userAccessToken = res.accessToken

                val extractedName = (res.user?.userMetadata?.get("full_name") as? String)
                    ?: (res.user?.userMetadata?.get("name") as? String)
                    ?: email.substringBefore("@")

                _authState.value = AuthUiState(
                    isLoading = false,
                    isSuccess = true,
                    userId = res.user?.id,
                    userName = extractedName,
                    userEmail = res.user?.email ?: email
                )
            } catch (e: Exception) {
                _authState.value = AuthUiState(
                    isLoading = false,
                    errorMessage = "Login gagal: periksa email atau password"
                )
            }
        }
    }

    fun registerWithEmail(fullName: String, email: String, password: String, confirmPass: String) {
        if (fullName.isBlank() || email.isBlank() || password.length < 8) {
            _authState.value = AuthUiState(errorMessage = "Lengkapi data & password minimal 8 karakter")
            return
        }
        if (password != confirmPass) {
            _authState.value = AuthUiState(errorMessage = "Konfirmasi password tidak cocok")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthUiState(isLoading = true)
            try {
                val res = RetrofitClient.apiService.signUp(
                    AuthRequest(
                        email = email,
                        password = password,
                        data = mapOf("full_name" to fullName)
                    )
                )
                RetrofitClient.userAccessToken = res.accessToken

                _authState.value = AuthUiState(
                    isLoading = false,
                    isSuccess = true,
                    userId = res.user?.id,
                    userName = fullName,
                    userEmail = res.user?.email ?: email
                )
            } catch (e: Exception) {
                _authState.value = AuthUiState(
                    isLoading = false,
                    errorMessage = "Pendaftaran gagal: ${e.localizedMessage}"
                )
            }
        }
    }

    fun loginWithGoogle(context: Context) {
        viewModelScope.launch {
            _authState.value = AuthUiState(isLoading = true)
            try {
                val credentialManager = CredentialManager.create(context)
                val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(
                    serverClientId = webClientId
                ).build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(signInWithGoogleOption)
                    .build()

                val result = credentialManager.getCredential(context = context, request = request)
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
                val idToken = googleIdTokenCredential.idToken

                val res = RetrofitClient.apiService.signInWithGoogle(
                    GoogleIdTokenRequest(idToken = idToken)
                )
                RetrofitClient.userAccessToken = res.accessToken

                val email = res.user?.email ?: ""
                val extractedName = (res.user?.userMetadata?.get("full_name") as? String)
                    ?: (res.user?.userMetadata?.get("name") as? String)
                    ?: googleIdTokenCredential.displayName
                    ?: email.substringBefore("@")

                _authState.value = AuthUiState(
                    isLoading = false,
                    isSuccess = true,
                    userId = res.user?.id,
                    userName = extractedName,
                    userEmail = email
                )
            } catch (e: Exception) {
                _authState.value = AuthUiState(
                    isLoading = false,
                    errorMessage = "Google Sign-In gagal: ${e.localizedMessage}"
                )
            }
        }
    }

    fun resetState() {
        _authState.value = AuthUiState()
    }

    fun clearNavigationFlag() {
        _authState.value = _authState.value.copy(isSuccess = false, errorMessage = null)
    }

    fun logout() {
        RetrofitClient.userAccessToken = null
        _authState.value = AuthUiState()
    }
}
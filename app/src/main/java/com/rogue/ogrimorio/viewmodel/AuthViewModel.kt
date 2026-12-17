package com.rogue.ogrimorio.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rogue.ogrimorio.repository.AuthRepository
import com.rogue.ogrimorio.repository.SignInResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    /** null enquanto o Firebase ainda restaura a sessão; depois true (logado) ou false. */
    val isSignedIn: StateFlow<Boolean?> =
        repository.isSignedIn.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun signIn(activityContext: Context) {
        if (_isLoading.value) return
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            when (val result = repository.signInWithGoogle(activityContext)) {
                SignInResult.Success, SignInResult.Cancelled -> Unit
                is SignInResult.Error -> _error.value = result.message
            }
            _isLoading.value = false
        }
    }

    fun signOut() {
        viewModelScope.launch { repository.signOut() }
    }

    /** Chamado quando há usuário logado: registra o perfil e o último acesso. */
    fun touchProfile() {
        viewModelScope.launch { repository.touchProfile() }
    }

    fun clearError() {
        _error.value = null
    }
}

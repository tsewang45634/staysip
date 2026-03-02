package com.example.staysip.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.staysip.model.User
import com.example.staysip.repository.AuthRepository
import com.example.staysip.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<Resource<User>>(Resource.Loading())
    val authState: StateFlow<Resource<User>> = _authState.asStateFlow()

    private val _registerState = MutableStateFlow<Resource<String>?>(null)
    val registerState: StateFlow<Resource<String>?> = _registerState.asStateFlow()

    init {
        getCurrentUser()
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            repository.registerUser(name, email, password).collect {
                _registerState.value = it
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            repository.loginUser(email, password).collect {
                _authState.value = it
            }
        }
    }

    fun logout() {
        repository.logout()
        _authState.value = Resource.Error("Logged out")
    }

    fun getCurrentUser() {
        viewModelScope.launch {
            repository.getCurrentUser().collect {
                _authState.value = it
            }
        }
    }
    
    fun resetRegisterState() {
        _registerState.value = null
    }
}

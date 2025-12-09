package com.asm.dev.furnitureapp.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.asm.dev.furnitureapp.models.User
import com.asm.dev.furnitureapp.retrofit.RetrofitService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserViewModel : ViewModel() {
    private val retrofitService = RetrofitService.service

    private val _userState = MutableStateFlow<UserState>(UserState.Idle)
    val userState: StateFlow<UserState> = _userState.asStateFlow()

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _userState.value = UserState.Loading
            try {
                // json-server returns a list when filtering
                val users = retrofitService.checkLogin(email, pass)
                if (users.isNotEmpty()) {
                    _userState.value = UserState.Success(users[0])
                } else {
                    _userState.value = UserState.Error("Invalid email or password")
                }
            } catch (e: Exception) {
                _userState.value = UserState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun register(name: String, email: String, pass: String, confirmPass: String) {
        if (pass != confirmPass) {
            _userState.value = UserState.Error("Passwords do not match")
            return
        }
        viewModelScope.launch {
            _userState.value = UserState.Loading
            try {
                // Check if user already exists
                // Note: checkLogin is not ideal for checking existence if we want to just check email, 
                // but relying on json-server capabilities for now.
                // ideally: retrofitService.getUsers().find { it.email == email }
                
                val newUser = User(name = name, email = email, password = pass)
                val createdUser = retrofitService.registerUser(newUser)
                _userState.value = UserState.Success(createdUser)
            } catch (e: Exception) {
                _userState.value = UserState.Error(e.message ?: "Registration failed")
            }
        }
    }
}

sealed class UserState {
    object Idle : UserState()
    object Loading : UserState()
    data class Success(val user: User) : UserState()
    data class Error(val message: String) : UserState()
}

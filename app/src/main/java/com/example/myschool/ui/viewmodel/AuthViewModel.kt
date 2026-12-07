package com.example.myschool.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myschool.data.local.entity.UserEntity
import com.example.myschool.data.repository.SchoolRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: SchoolRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    fun login(identifier: String, password: String) {
        viewModelScope.launch {
            _loginError.value = null
            val trimmedId = identifier.trim()
            val targetEmail = com.example.myschool.data.remote.FirestoreSyncManager.generateLoginEmail(trimmedId)

            val directResult = repository.authenticateDirectEmail(targetEmail, password)
            if (directResult.isSuccess) {
                val user = directResult.getOrThrow()
                if (user.role.equals("ADMIN", ignoreCase = true) && user.email.lowercase() != "dayush898@gmail.com") {
                    FirebaseAuth.getInstance().signOut()
                    _loginError.value = "Access denied: Unauthorized Admin email"
                    return@launch
                }
                _currentUser.value = user
            } else {
                val errorMsg = directResult.exceptionOrNull()?.message ?: "Authentication failed"
                _loginError.value = errorMsg
            }
        }
    }

    fun updateUserProfile(updatedUser: UserEntity) {
        viewModelScope.launch {
            repository.updateUser(updatedUser)
            _currentUser.value = updatedUser
        }
    }

    fun loginAsDemoUser(role: String) {
        viewModelScope.launch {
            _loginError.value = null
            val identifier = when (role) {
                "ADMIN" -> "dayush898@gmail.com"
                "TEACHER" -> "teacher"
                else -> "student"
            }
            var user = repository.getUserByIdentifier(identifier)
            if (user == null && role == "ADMIN") {
                user = repository.getUserByIdentifier("admin")
            }
            if (user != null) {
                val firebaseResult = repository.syncFirebaseUserAuth(user, user.password)
                if (firebaseResult.isSuccess) {
                    if (user.role == "ADMIN") {
                        val trustedRole = repository.getTrustedFirestoreRole(FirebaseAuth.getInstance().currentUser?.uid)
                        if (trustedRole != "ADMIN") {
                            FirebaseAuth.getInstance().signOut()
                            _loginError.value = "Access denied: Firestore role is not ADMIN"
                            return@launch
                        }
                    }
                    _currentUser.value = user
                } else {
                    val errorMsg = firebaseResult.exceptionOrNull()?.message ?: "Account not provisioned in Firebase"
                    _loginError.value = "Firebase login failed: $errorMsg"
                }
            } else if (identifier.contains("@")) {
                val directResult = repository.authenticateDirectEmail(identifier, "admin123")
                if (directResult.isSuccess) {
                    val fetchedUser = directResult.getOrThrow()
                    if (fetchedUser.role == "ADMIN") {
                        val trustedRole = repository.getTrustedFirestoreRole(FirebaseAuth.getInstance().currentUser?.uid)
                        if (trustedRole != "ADMIN") {
                            FirebaseAuth.getInstance().signOut()
                            _loginError.value = "Access denied: Firestore role is not ADMIN"
                            return@launch
                        }
                    }
                    _currentUser.value = fetchedUser
                } else {
                    val errorMsg = directResult.exceptionOrNull()?.message ?: "Account not provisioned in Firebase"
                    _loginError.value = "Firebase login failed: $errorMsg"
                }
            } else {
                _loginError.value = "User profile not found in local database"
            }
        }
    }

    fun logout() {
        FirebaseAuth.getInstance().signOut()
        _currentUser.value = null
        _loginError.value = null
    }
}

class AuthViewModelFactory(private val repository: SchoolRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

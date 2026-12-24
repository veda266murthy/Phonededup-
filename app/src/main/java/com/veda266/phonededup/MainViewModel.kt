package com.veda266.phonededup

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.veda266.phonededup.data.FirestoreSpamRepository
import com.veda266.phonededup.data.SpamNumber
import com.veda266.phonededup.data.SpamRepository
import com.veda266.phonededup.domain.normalizePhoneNumber
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SpamRepository = FirestoreSpamRepository()
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        Firebase.auth.signInAnonymously().addOnFailureListener {
            _uiState.update { it.copy(message = "Could not connect to Firebase.") }
        }
    }

    fun lookup(number: String) {
        val normalized = normalizePhoneNumber(number)
        if (normalized.isBlank()) {
            _uiState.update { it.copy(message = "Enter a valid phone number.") }
            return
        }
        _uiState.update { it.copy(isLoading = true, normalizedNumber = normalized, lookupResult = null, message = null) }
        viewModelScope.launch {
            try {
                val result = repository.lookup(normalized)
                _uiState.update { it.copy(isLoading = false, lookupResult = result) }
            } catch (error: Exception) {
                _uiState.update { it.copy(isLoading = false, message = "Could not check the number.") }
            }
        }
    }

    fun report(number: String, reason: String) {
        val normalized = normalizePhoneNumber(number)
        if (normalized.isBlank()) {
            _uiState.update { it.copy(message = "Enter a valid phone number.") }
            return
        }
        _uiState.update { it.copy(isLoading = true, normalizedNumber = normalized, message = null) }
        viewModelScope.launch {
            try {
                val result = repository.report(normalized, reason)
                _uiState.update { it.copy(isLoading = false, lookupResult = result, message = "Report submitted.") }
            } catch (error: Exception) {
                _uiState.update { it.copy(isLoading = false, message = "Could not submit the report.") }
            }
        }
    }

    fun clearMessage() { _uiState.update { it.copy(message = null) } }
}

data class AppUiState(
    val isLoading: Boolean = false,
    val normalizedNumber: String = "",
    val lookupResult: SpamNumber? = null,
    val message: String? = null
)

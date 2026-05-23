package com.example.projectpam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectpam.data.model.Pelanggan
import com.example.projectpam.data.repository.PelangganRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PelangganUiState {
    data object Loading : PelangganUiState
    data class Success(val data: List<Pelanggan>) : PelangganUiState
    data class Error(val message: String) : PelangganUiState
}

class PelangganViewModel : ViewModel() {
    private val repository = PelangganRepository()

    private val _uiState = MutableStateFlow<PelangganUiState>(PelangganUiState.Loading)
    val uiState: StateFlow<PelangganUiState> = _uiState.asStateFlow()

    init {
        fetchPelanggan()
    }

    fun fetchPelanggan() {
        viewModelScope.launch {
            _uiState.value = PelangganUiState.Loading
            try {
                val data = repository.getAllPelanggan()
                _uiState.value = PelangganUiState.Success(data)
            } catch (e: Exception) {
                _uiState.value = PelangganUiState.Error(e.message ?: "Gagal menampilkan data pelanggan")
            }
        }
    }

    fun addPelanggan(pelanggan: Pelanggan) {
        viewModelScope.launch {
            try {
                repository.insertPelanggan(pelanggan)
                fetchPelanggan()
            } catch (e: Exception) {
                _uiState.value = PelangganUiState.Error(e.message ?: "Gagal menambah pelanggan")
            }
        }
    }

    fun updatePelanggan(pelanggan: Pelanggan) {
        viewModelScope.launch {
            try {
                repository.updatePelanggan(pelanggan)
                fetchPelanggan()
            } catch (e: Exception) {
                _uiState.value = PelangganUiState.Error(e.message ?: "Gagal memperbarui pelanggan")
            }
        }
    }

    fun deletePelanggan(id: String) {
        viewModelScope.launch {
            try {
                repository.deletePelanggan(id)
                fetchPelanggan()
            } catch (e: Exception) {
                _uiState.value = PelangganUiState.Error(e.message ?: "Gagal menghapus pelanggan")
            }
        }
    }
}
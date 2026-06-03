package com.example.projectpam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectpam.data.model.Pet
import com.example.projectpam.data.repository.PetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PetUiState {
    data object Loading : PetUiState
    data class Success(val data: List<Pet>) : PetUiState
    data class Error(val message: String) : PetUiState
}

class PetViewModel : ViewModel() {
    private val repository = PetRepository()

    private val _uiState = MutableStateFlow<PetUiState>(PetUiState.Loading)
    val uiState : StateFlow<PetUiState> = _uiState.asStateFlow()

    init {
        fetchPet()
    }

    fun fetchPet() {
        viewModelScope.launch {
            _uiState.value = PetUiState.Loading
            try {
                val data = repository.getAllPet()
                _uiState.value = PetUiState.Success(data)
            } catch (e: Exception) {
                _uiState.value = PetUiState.Error(e.message ?: "Gagal menampilkan data pet")
            }
        }
    }

    fun addPet(name: String,
               description: String,
               imageBytes: ByteArray,
               cost: Double,
               idPelanggan: String
    ) {
        viewModelScope.launch {
            _uiState.value = PetUiState.Loading
            try {
                val imageUrl = repository.uploadImage(imageBytes)

                val petBaru = Pet(
                    name = name,
                    description = description,
                    imageUrl = imageUrl,
                    cost = cost,
                    idPelanggan = idPelanggan
                )
                repository.insertPet(petBaru)
                fetchPet()
            } catch (e: Exception) {
                _uiState.value = PetUiState.Error(e.message ?: "Gagal menambah data pet beserta gambar")
            }
        }
    }

    fun updatePet(pet : Pet) {
        viewModelScope.launch {
            try {
                repository.updatePet(pet)
                fetchPet()
            } catch (e: Exception) {
                _uiState.value = PetUiState.Error(e.message ?: "Gagal memperbarui data pet")
            }
        }
    }

    fun updatePetWithImage(
        petId: String,
        name: String,
        description: String,
        cost: Double,
        idPelanggan: String,
        imageBytes: ByteArray,
        oldImageUrl: String
    ) {
        viewModelScope.launch {
            _uiState.value = PetUiState.Loading
            try {
                if (oldImageUrl.isNotEmpty()) {
                    val oldFileName = oldImageUrl.substringAfterLast("/")
                    repository.deleteImage(oldFileName)
                }

                val newImageUrl = repository.uploadImage(imageBytes)

                val updatedPet = Pet(
                    idPet = petId,
                    name = name,
                    description = description,
                    imageUrl = newImageUrl,
                    cost = cost,
                    idPelanggan = idPelanggan
                )
                repository.updatePet(updatedPet)
                fetchPet()
            } catch (e: Exception) {
                _uiState.value = PetUiState.Error(e.message ?: "Gagal memperbarui data pet beserta gambar")
            }
        }
    }

    fun deletePet(id: String) {
        viewModelScope.launch {
            try {
                repository.deletePet(id)
                fetchPet()
            } catch (e: Exception) {
                _uiState.value = PetUiState.Error(e.message ?: "Gagal menghapus data pet")
            }
        }
    }

    fun deletePetComplete(pet: Pet) {
        viewModelScope.launch {
            try {
                val fileName = pet.imageUrl.substringAfterLast("/")
                repository.deleteImage(fileName)

                repository.deletePet(pet.idPet!!)
                fetchPet()
            } catch (e: Exception) {
                _uiState.value = PetUiState.Error(e.message ?: "Gagal menghapus data hewan")
            }
        }
    }
}
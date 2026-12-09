package com.example.ucp2pam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanUiState(
    val hewanList: List<Hewan> = emptyList(),
    val filteredHewanList: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isOperationSuccess: Boolean = false,
    val successMessage: String? = null
)

class HewanViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    init {
        loadHewanList()
    }

    fun loadHewanList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = hewanRepository.getAllHewan()
            result.onSuccess { list ->
                _uiState.update { currentState ->
                    val filtered = filterHewan(list, currentState.searchQuery)
                    currentState.copy(
                        isLoading = false,
                        hewanList = list,
                        filteredHewanList = filtered
                    )
                }
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Gagal memuat data hewan"
                    )
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { currentState ->
            val filtered = filterHewan(currentState.hewanList, query)
            currentState.copy(
                searchQuery = query,
                filteredHewanList = filtered
            )
        }
    }

    private fun filterHewan(list: List<Hewan>, query: String): List<Hewan> {
        if (query.isBlank()) return list
        return list.filter { hewan ->
            hewan.nama.contains(query, ignoreCase = true) ||
                    hewan.jenis.contains(query, ignoreCase = true) ||
                    hewan.status.contains(query, ignoreCase = true)
        }
    }

    fun getHewanById(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = hewanRepository.getHewanById(id)
            result.onSuccess { hewan ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        selectedHewan = hewan
                    )
                }
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Data hewan tidak ditemukan"
                    )
                }
            }
        }
    }

    fun addHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        harga: Int,
        status: String
    ) {
        if (nama.isBlank() || jenis.isBlank() || status.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama, jenis, dan status wajib diisi") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isOperationSuccess = false) }
            val request = HewanRequest(
                nama = nama,
                jenis = jenis,
                tanggalLahir = tanggalLahir,
                harga = harga,
                status = status
            )
            val result = hewanRepository.createHewan(request)
            result.onSuccess { response ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isOperationSuccess = true,
                        successMessage = response.message ?: "Berhasil menambah data hewan"
                    )
                }
                loadHewanList()
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Gagal menambah data hewan"
                    )
                }
            }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        harga: Int,
        status: String
    ) {
        if (nama.isBlank() || jenis.isBlank() || status.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama, jenis, dan status wajib diisi") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isOperationSuccess = false) }
            val request = HewanRequest(
                nama = nama,
                jenis = jenis,
                tanggalLahir = tanggalLahir,
                harga = harga,
                status = status
            )
            val result = hewanRepository.updateHewan(id, request)
            result.onSuccess { response ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isOperationSuccess = true,
                        successMessage = response.message ?: "Berhasil memperbarui data hewan"
                    )
                }
                loadHewanList()
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Gagal memperbarui data hewan"
                    )
                }
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isOperationSuccess = false) }
            val result = hewanRepository.deleteHewan(id)
            result.onSuccess { response ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isOperationSuccess = true,
                        successMessage = response.message ?: "Berhasil menghapus data hewan"
                    )
                }
                loadHewanList()
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Gagal menghapus data hewan"
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetOperationState() {
        _uiState.update { it.copy(isOperationSuccess = false, successMessage = null) }
    }

    companion object {
        fun Factory(repository: HewanRepository): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HewanViewModel(repository) as T
            }
        }
    }
}

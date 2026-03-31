package com.example.parteincidenciacompose.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.parteincidenciacompose.data.ParteDatabase
import com.example.parteincidenciacompose.data.ParteEntity
import com.example.parteincidenciacompose.repository.ParteRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

class ParteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ParteRepository
    
    // Observar directamente el Flow de la base de datos
    val partes: StateFlow<List<ParteEntity>>

    init {
        val dao = ParteDatabase.getDatabase(application).parteDao()
        repository = ParteRepository(dao)
        
        // Convertir el Flow en StateFlow para la UI
        partes = repository.getAllPartes()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    fun finalizarParte(parte: ParteEntity, kmsFinales: String) {
        android.util.Log.d("ParteViewModel", "Finalizando parte: $parte con kmsFinales=$kmsFinales")
        viewModelScope.launch {
            val parteFinalizado = parte.copy(
                kmsFinales = kmsFinales,
                estado = "FINALIZADO" // Siempre asegurar que el estado es FINALIZADO
            )
            android.util.Log.d("ParteViewModel", "Actualizando parte finalizado: $parteFinalizado")
            repository.updateParte(parteFinalizado)
            // Ya no necesitamos loadPartes() porque el Flow se actualiza automáticamente
        }
    }

    fun insertParte(parte: ParteEntity) {
        android.util.Log.d("ParteViewModel", "Insertando parte: $parte")
        viewModelScope.launch {
            // Si el parte ya existe y está finalizado, mantener el estado FINALIZADO
            val existente = partes.value.find { it.id == parte.id }
            val estadoFinal = when {
                existente?.estado == "FINALIZADO" -> "FINALIZADO"
                else -> parte.estado
            }
            val parteAGuardar = parte.copy(estado = estadoFinal)
            repository.insertParte(parteAGuardar)
            // Ya no necesitamos loadPartes() porque el Flow se actualiza automáticamente
        }
    }

    fun deleteParteById(id: Int) {
        viewModelScope.launch {
            repository.deleteParteById(id)
            // Ya no necesitamos loadPartes() porque el Flow se actualiza automáticamente
        }
    }
}

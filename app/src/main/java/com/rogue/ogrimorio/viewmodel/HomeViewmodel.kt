package com.rogue.ogrimorio.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rogue.ogrimorio.models.CategoryModel
import com.rogue.ogrimorio.models.Critical
import com.rogue.ogrimorio.models.TypeModel
import com.rogue.ogrimorio.repository.CategoryRepository
import com.rogue.ogrimorio.repository.CriticalRepository
import com.rogue.ogrimorio.repository.TypeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewmodel(
    typeRepository: TypeRepository,
    categoryRepository: CategoryRepository,
    private val criticalRepository: CriticalRepository
) : ViewModel() {
    val types: StateFlow<List<TypeModel>> =
        typeRepository.getTypes()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    val categories: StateFlow<List<CategoryModel>> =
        categoryRepository.getCategories()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    private val _criticalRolled = MutableStateFlow<Critical?>(null)
    val criticalRolled: StateFlow<Critical?> = _criticalRolled.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun makeARoll(
        type: Int,
        category: Int
    ) =
        viewModelScope.launch {
            try {
                val list = criticalRepository.getAllByTypeAndCategory(type, category)
                _criticalRolled.value =
                    if (list.isNotEmpty()) list.random() else null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("HomeViewmodel", "Falha ao buscar críticos", e)
                _errorMessage.value = "Não foi possível buscar o crítico. Verifique sua conexão."
            }
        }

    fun rollReset() {
        _criticalRolled.value = null
    }

    fun errorShown() {
        _errorMessage.value = null
    }
}

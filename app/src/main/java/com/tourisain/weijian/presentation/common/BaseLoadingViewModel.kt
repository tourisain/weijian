package com.tourisain.weijian.presentation.common

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach

abstract class BaseLoadingViewModel : ViewModel() {
    protected val _isLoaded = MutableStateFlow(false)
    val isLoaded = _isLoaded.asStateFlow()

    protected val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    protected fun <T> Flow<T>.trackLoadingAndCatch(
        getErrorMessage: (Throwable) -> String = { it.message ?: "" },
        defaultValue: T
    ): Flow<T> = onEach {
        _isLoaded.value = true
        _error.value = null
    }.catch {
        _isLoaded.value = true
        _error.value = getErrorMessage(it)
        emit(defaultValue)
    }
}

package com.tourisain.weijian.presentation.notebook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tourisain.weijian.data.repository.GraphData
import com.tourisain.weijian.data.repository.GraphRepository
import com.tourisain.weijian.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** 关系图的数据源：进入页面时拉一次快照。 */
@HiltViewModel
class GraphViewModel @Inject constructor(
    private val graphRepository: GraphRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _graph = MutableStateFlow<GraphData?>(null)
    val graph: StateFlow<GraphData?> = _graph.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            val userId = userRepository.currentUserId.first()
            _graph.value = graphRepository.buildGraph(userId)
            _isLoading.value = false
        }
    }
}

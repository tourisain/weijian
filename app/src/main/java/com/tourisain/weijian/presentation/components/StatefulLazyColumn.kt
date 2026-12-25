package com.tourisain.weijian.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun StatefulLazyColumn(
    isLoading: Boolean,
    isEmpty: Boolean,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(0.dp),
    loadingContent: @Composable () -> Unit = {},
    emptyContent: @Composable () -> Unit = {},
    errorContent: @Composable () -> Unit = {},
    hasError: Boolean = false,
    header: (@Composable LazyItemScope.() -> Unit)? = null,
    content: LazyListScope.() -> Unit
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = verticalArrangement
    ) {
        header?.let { item(content = it) }
        when {
            hasError -> item { errorContent() }
            isLoading -> item { loadingContent() }
            isEmpty -> item { emptyContent() }
            else -> content()
        }
    }
}

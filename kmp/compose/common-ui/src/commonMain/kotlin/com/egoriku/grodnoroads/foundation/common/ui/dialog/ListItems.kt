package com.egoriku.grodnoroads.foundation.common.ui.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Suppress("ktlint:compose:content-slot-reused")
@Composable
fun <T> ListItems(
    list: List<T>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    listState: LazyListState = rememberLazyListState(),
    onClick: (index: Int, item: T) -> Unit = { _, _ -> },
    footer: @Composable () -> Unit = {},
    item: @Composable (index: Int, T) -> Unit = { _, _ -> }
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        state = listState
    ) {
        itemsIndexed(list) { index, it ->
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable(
                            onClick = {
                                onClick(index, it)
                            }
                        )
            ) {
                item(index, it)
            }
        }
        item {
            footer()
        }
    }
}

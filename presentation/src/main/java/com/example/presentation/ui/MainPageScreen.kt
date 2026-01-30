package com.example.presentation.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.PageData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPageScreen(viewModel: MainPageViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    var showBottomSheet by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showBottomSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "Stats")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {

                item {
                    val currentPage: PageData? = state.pages.getOrNull(state.pageIndex)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .pointerInput(currentPage) {
                                detectHorizontalDragGestures { change, dragAmount ->
                                    change.consume()
                                    currentPage?.let {
                                        if (dragAmount < -50) {
                                            if (state.pageIndex < state.pages.lastIndex) {
                                                viewModel.handleEvent(
                                                    MainPageUiEvent.PageChangedEvent(state.pageIndex + 1)
                                                )
                                            }
                                        } else if (dragAmount > 50) {
                                            if (state.pageIndex > 0) {
                                                viewModel.handleEvent(
                                                    MainPageUiEvent.PageChangedEvent(state.pageIndex - 1)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                    ) {
                        currentPage?.carouselImage?.let { imageRes ->
                            Image(
                                painter = painterResource(id = imageRes),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        repeat(state.pages.size) { idx ->
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (idx == state.pageIndex) Color.Blue else Color.LightGray)
                            )
                            if (idx != state.pages.lastIndex) Spacer(modifier = Modifier.width(6.dp))
                        }
                    }
                }

                stickyHeader {
                    TextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.handleEvent(MainPageUiEvent.SearchChangedEvent(it)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        placeholder = { Text("Search") },
                        singleLine = true
                    )
                }

                items(state.filteredItems) { item ->
                    val currentPage = state.pages.getOrNull(state.pageIndex)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .background(Color(0xFFF0F0F0), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        currentPage?.avatar?.let {
                            Image(
                                painter = painterResource(id = it),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                            )
                        } ?: Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.Gray)
                        )

                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item, fontWeight = FontWeight.Bold)
                            Text("Subtitle for $item", color = Color.DarkGray)
                        }
                    }
                }
            }

            if (showBottomSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showBottomSheet = false }
                ) {
                    val itemsOnPage = state.pages.getOrNull(state.pageIndex)?.items.orEmpty()
                    val stats = calculateStats(itemsOnPage)

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Statistics", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Item count: ${stats.itemCount}")
                        Spacer(modifier = Modifier.height(8.dp))
                        stats.topChars.forEach { (char, count) ->
                            Text("$char = $count")
                        }
                    }
                }
            }
        }
    }
}

data class Stats(val itemCount: Int, val topChars: List<Pair<Char, Int>>)

private fun calculateStats(items: List<String>): Stats {
    val map = mutableMapOf<Char, Int>()
    items.forEach { text ->
        text.forEach { char ->
            map[char] = (map[char] ?: 0) + 1
        }
    }
    val top3 = map.toList()
        .sortedByDescending { it.second }
        .take(3)
    return Stats(items.size, top3)
}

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
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.PageLocalDataSource
import com.example.data.repository.PageRepositoryImpl
import com.example.domain.usecase.GetPageUseCase
import com.example.presentation.R
import com.example.presentation.util.DRAG_THRESHOLD

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPageScreen() {
    val viewModel: MainPageViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = PageRepositoryImpl(PageLocalDataSource())
                val useCase = GetPageUseCase(repository)
                return MainPageViewModel(useCase) as T
            }
        }
    )
    val state by viewModel.state.collectAsState()
    var isBottomSheetVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                MainPageUiEffect.ShowBottomSheetEffect -> {
                    isBottomSheetVisible = true
                }
                MainPageUiEffect.HideBottomSheetEffect -> {
                    isBottomSheetVisible = false
                }
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.handleEvent(MainPageUiEvent.FabClickedEvent) }
            ) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.fab_description)
                )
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
                    val currentPage = state.pages.getOrNull(state.pageIndex)

                    Box(
                        modifier = Modifier
                            .padding(dimensionResource(R.dimen.padding_medium))
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.carousel_height))
                            .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius)))
                            .pointerInput(state.pageIndex) {
                                detectHorizontalDragGestures { change, dragAmount ->
                                    change.consume()
                                    if (dragAmount < -DRAG_THRESHOLD) {
                                        viewModel.handleEvent(
                                            MainPageUiEvent.PageChangedEvent(isNext = true)
                                        )
                                    } else if (dragAmount > DRAG_THRESHOLD) {
                                        viewModel.handleEvent(
                                            MainPageUiEvent.PageChangedEvent(isNext = false)
                                        )
                                    }
                                }
                            }
                    ) {
                        currentPage?.carouselImage?.let {
                            Image(
                                painter = painterResource(id = it),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        repeat(state.pages.size) { index ->
                            Box(
                                modifier = Modifier
                                    .size(dimensionResource(R.dimen.dot_size))
                                    .clip(CircleShape)
                                    .background(
                                        if (index == state.pageIndex) Color.Blue else Color.LightGray
                                    )
                            )
                            if (index != state.pages.lastIndex) {
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.dot_spacing)))
                            }
                        }
                    }
                }

                stickyHeader {
                    TextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.handleEvent(MainPageUiEvent.SearchChangedEvent(it)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.padding_medium)),
                        placeholder = { Text(stringResource(R.string.search_placeholder)) },
                        singleLine = true
                    )
                }

                items(state.filteredItems) { item ->
                    val currentPage = state.pages.getOrNull(state.pageIndex)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimensionResource(R.dimen.padding_medium),
                                vertical = dimensionResource(R.dimen.padding_small))
                            .background(Color(0xFFF0F0F0), RoundedCornerShape(dimensionResource(R.dimen.corner_radius)))
                            .padding(dimensionResource(R.dimen.padding_small)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        currentPage?.avatar?.let {
                            Image(
                                painter = painterResource(id = it),
                                contentDescription = null,
                                modifier = Modifier.size(dimensionResource(R.dimen.avatar_size))
                                    .clip(CircleShape)
                            )
                        } ?: Box(
                            modifier = Modifier
                                .size(dimensionResource(R.dimen.avatar_size))
                                .clip(CircleShape)
                                .background(Color.Gray)
                        )

                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small)))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item, fontWeight = FontWeight.Bold)
                            Text(
                                stringResource(R.string.subtitle_template, item),
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }

            if (isBottomSheetVisible) {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.handleEvent(MainPageUiEvent.BottomSheetDismissedEvent) }
                ) {
                    val stats = state.stats ?: return@ModalBottomSheet

                    Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))) {
                        Text(stringResource(R.string.statistics_title),
                            style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
                        Text(stringResource(R.string.item_count, stats.itemCount))
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
                        stats.topChars.forEach { (char, count) ->
                            Text("$char = $count")
                        }
                    }
                }
            }
        }
    }
}

package com.xiutai.pokequiz.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CatchingPokemon
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.xiutai.pokequiz.R
import com.xiutai.pokequiz.core.ui.PokemonColorMapper
import com.xiutai.pokequiz.core.ui.components.LoadingPokemon
import com.xiutai.pokequiz.data.model.PokemonSpecies
import com.xiutai.pokequiz.data.model.PokemonSummary
import com.xiutai.pokequiz.data.repository.PokemonRepository

@Composable
fun HomeScreenRoute(
    repository: PokemonRepository,
    onPokemonSelected: (String) -> Unit
) {
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(repository))
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lazyPagingItems = viewModel.speciesPagingData.collectAsLazyPagingItems()
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = state.scrollIndex,
        initialFirstVisibleItemScrollOffset = state.scrollOffset
    )

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            viewModel.onListPositionChange(index, offset)
        }
    }

    HomeScreen(
        state = state,
        listState = listState,
        lazyPagingItems = lazyPagingItems,
        onSearchInputChange = viewModel::onSearchInputChange,
        onPokemonSelected = onPokemonSelected
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    state: HomeSearchState,
    listState: LazyListState,
    lazyPagingItems: LazyPagingItems<PokemonSpecies>,
    onSearchInputChange: (String) -> Unit,
    onPokemonSelected: (String) -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        val focusManager = LocalFocusManager.current
        val keyboardController = LocalSoftwareKeyboardController.current
        var searchFieldFocused by remember { mutableStateOf(false) }
        val isAtTop by remember(listState) {
            derivedStateOf {
                listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
            }
        }
        val isRefreshing = lazyPagingItems.loadState.refresh is LoadState.Loading
        val showExpandedHeader = isAtTop || searchFieldFocused

        LaunchedEffect(listState.isScrollInProgress) {
            if (listState.isScrollInProgress) {
                searchFieldFocused = false
                focusManager.clearFocus(force = true)
                keyboardController?.hide()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFFBF7), Color(0xFFF3EFE8), Color(0xFFE9EFF5))
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                AnimatedVisibility(visible = showExpandedHeader) {
                    Column {
                        Text(
                            text = stringResource(R.string.home_title),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F2533)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.home_hint_default),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF586577)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(if (showExpandedHeader) 18.dp else 6.dp))
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 10.dp,
                    tonalElevation = 2.dp,
                    color = Color(0xCCFFFFFF)
                ) {
                    OutlinedTextField(
                        value = state.input,
                        onValueChange = { input ->
                            if (input.length <= 50) {
                                onSearchInputChange(input)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { focusState ->
                                searchFieldFocused = focusState.isFocused
                            },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = if (state.input.isBlank()) Color(0xFFF2F3F6) else Color(0xCCFFFFFF),
                            unfocusedContainerColor = if (state.input.isBlank()) Color(0xFFF2F3F6) else Color(0xCCFFFFFF),
                            disabledContainerColor = if (state.input.isBlank()) Color(0xFFF2F3F6) else Color(0xCCFFFFFF),
                            focusedBorderColor = Color(0xFF9EA7B3),
                            unfocusedBorderColor = Color(0xFFD4DAE2),
                            focusedLeadingIconColor = Color(0xFF6E7784),
                            unfocusedLeadingIconColor = Color(0xFF9AA3AE),
                            cursorColor = Color(0xFF1F2533),
                            focusedTextColor = Color(0xFF1F2533),
                            unfocusedTextColor = Color(0xFF1F2533),
                            focusedPlaceholderColor = Color(0xFF8E97A3),
                            unfocusedPlaceholderColor = Color(0xFF8E97A3)
                        ),
                        leadingIcon = {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF6E7784)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null
                                )
                            }
                        },
                        placeholder = {
                            Text(text = stringResource(R.string.home_search_placeholder))
                        },
                        trailingIcon = {
                            if (state.input.isNotEmpty()) {
                                IconButton(onClick = { onSearchInputChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.common_clear)
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions.Default,
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                focusManager.clearFocus(force = true)
                                keyboardController?.hide()
                            }
                        ),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true
                    )
                }
                Spacer(modifier = Modifier.height(if (showExpandedHeader) 18.dp else 10.dp))

                when {
                    lazyPagingItems.loadState.refresh is LoadState.Loading && lazyPagingItems.itemCount == 0 -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                LoadingPokemon()
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = stringResource(R.string.home_loading),
                                    color = Color(0xFF4F5B6B)
                                )
                            }
                        }
                    }

                    lazyPagingItems.loadState.refresh is LoadState.Error && lazyPagingItems.itemCount == 0 -> {
                        val message = (lazyPagingItems.loadState.refresh as LoadState.Error).error.message
                            ?: stringResource(R.string.home_error_load)
                        ErrorState(
                            message = message,
                            onRetry = lazyPagingItems::retry
                        )
                    }

                    lazyPagingItems.itemCount == 0 -> {
                        EmptyState(query = state.input)
                    }

                    else -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 28.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(
                                    count = lazyPagingItems.itemCount,
                                    key = { index -> lazyPagingItems[index]?.id ?: index }
                                ) { index ->
                                    lazyPagingItems[index]?.let { species ->
                                        SpeciesCard(
                                            species = species,
                                            onPokemonSelected = onPokemonSelected
                                        )
                                    }
                                }

                                if (lazyPagingItems.loadState.append is LoadState.Loading) {
                                    item {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 12.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            CircularProgressIndicator(strokeWidth = 2.dp)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(text = stringResource(R.string.home_loading_more))
                                        }
                                    }
                                }

                                if (lazyPagingItems.loadState.append is LoadState.Error) {
                                    item {
                                        ErrorState(
                                            message = stringResource(R.string.home_error_load_more),
                                            onRetry = lazyPagingItems::retry,
                                            compact = true
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeciesCard(
    species: PokemonSpecies,
    onPokemonSelected: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = PokemonColorMapper.resolve(species.colorName)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = species.name.replaceFirstChar(Char::uppercase),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1F2533)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val captureRateText = species.captureRate?.toString() ?: "-"
                    Text(
                        text = stringResource(R.string.home_capture_rate, captureRateText),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF425062)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.CatchingPokemon,
                    contentDescription = null,
                    tint = Color(0xAA1F2533)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            if (species.pokemons.isEmpty()) {
                Text(
                    text = stringResource(R.string.home_no_records),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF586577)
                )
            } else {
                PokemonChipRow(
                    pokemons = species.pokemons,
                    onPokemonSelected = onPokemonSelected
                )
            }
        }
    }
}

@Composable
private fun PokemonChipRow(
    pokemons: List<PokemonSummary>,
    onPokemonSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        pokemons.forEach { pokemon ->
            AssistChip(
                onClick = { onPokemonSelected(pokemon.name) },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = Color.White.copy(alpha = 0.74f)
                ),
                label = {
                    Text(text = pokemon.name.replaceFirstChar(Char::uppercase))
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.CatchingPokemon,
                        contentDescription = null,
                        modifier = Modifier.height(18.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun EmptyState(query: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (query.isBlank()) {
                    stringResource(R.string.home_empty_default)
                } else {
                    stringResource(R.string.home_empty_query, query.trim())
                },
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF1F2533)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.home_empty_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF586577)
            )
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    compact: Boolean = false
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.86f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compact) 16.dp else 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = message,
                color = Color(0xFF1F2533)
            )
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onRetry) {
                Text(text = stringResource(R.string.common_retry))
            }
        }
    }
}
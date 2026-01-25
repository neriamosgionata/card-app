package com.cardapp.presentation.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cardapp.domain.model.Code
import com.cardapp.presentation.components.CodeCard
import com.cardapp.presentation.components.EmptyState
import com.cardapp.presentation.components.LoadingIndicator
import com.cardapp.presentation.viewmodel.HomeTab
import com.cardapp.presentation.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToScanner: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToCodeDetails: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Codes") },
                actions = {
                    IconButton(onClick = onNavigateToSearch) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToScanner) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = "Scan Code"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = uiState.selectedTab.ordinal
            ) {
                Tab(
                    selected = uiState.selectedTab == HomeTab.ALL,
                    onClick = { viewModel.selectTab(HomeTab.ALL) },
                    text = { Text("All (${uiState.allCodes.size})") }
                )
                Tab(
                    selected = uiState.selectedTab == HomeTab.FAVORITES,
                    onClick = { viewModel.selectTab(HomeTab.FAVORITES) },
                    text = { Text("Favorites (${uiState.favoriteCodes.size})") }
                )
            }

            when {
                uiState.isLoading -> {
                    LoadingIndicator()
                }
                else -> {
                    val codes = when (uiState.selectedTab) {
                        HomeTab.ALL -> uiState.allCodes
                        HomeTab.FAVORITES -> uiState.favoriteCodes
                    }

                    if (codes.isEmpty()) {
                        EmptyState(
                            icon = Icons.Default.QrCodeScanner,
                            title = if (uiState.selectedTab == HomeTab.FAVORITES) {
                                "No favorites yet"
                            } else {
                                "No codes yet"
                            },
                            subtitle = if (uiState.selectedTab == HomeTab.FAVORITES) {
                                "Mark codes as favorites to see them here"
                            } else {
                                "Scan your first barcode or QR code"
                            }
                        )
                    } else {
                        CodeList(
                            codes = codes,
                            onCodeClick = { code -> onNavigateToCodeDetails(code.id) },
                            onFavoriteClick = { code -> viewModel.toggleFavorite(code.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeList(
    codes: List<Code>,
    onCodeClick: (Code) -> Unit,
    onFavoriteClick: (Code) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(codes, key = { it.id }) { code ->
            CodeCard(
                code = code,
                onClick = { onCodeClick(code) },
                onFavoriteClick = { onFavoriteClick(code) }
            )
        }
    }
}

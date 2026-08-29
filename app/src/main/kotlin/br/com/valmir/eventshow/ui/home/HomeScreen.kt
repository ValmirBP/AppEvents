package br.com.valmir.eventshow.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.valmir.eventshow.R
import br.com.valmir.eventshow.ui.events.EventsScreen
import br.com.valmir.eventshow.ui.events.EventsViewModel
import br.com.valmir.eventshow.ui.map.MapScreen
import br.com.valmir.eventshow.ui.purchases.PurchasesScreen

private enum class HomeTab(
    @StringRes val titleRes: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    Events(R.string.tab_events, Icons.Outlined.ConfirmationNumber, Icons.Filled.ConfirmationNumber),
    Map(R.string.tab_map, Icons.Outlined.Map, Icons.Filled.Map),
    Purchases(R.string.tab_purchases, Icons.Outlined.ReceiptLong, Icons.Filled.ReceiptLong),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onEventClick: (String) -> Unit,
    onPurchaseClick: (String) -> Unit,
    onSignOut: () -> Unit,
    viewModel: EventsViewModel = viewModel(),
) {
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.Events) }
    val events by viewModel.events.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                title = { Text(stringResource(selectedTab.titleRes)) },
                actions = {
                    IconButton(onClick = onSignOut) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = stringResource(R.string.sign_out),
                        )
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                HomeTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == selectedTab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = if (tab == selectedTab) tab.selectedIcon else tab.icon,
                                contentDescription = null,
                            )
                        },
                        label = { Text(stringResource(tab.titleRes)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (selectedTab) {
            HomeTab.Events -> EventsScreen(
                onEventClick = onEventClick,
                viewModel = viewModel,
                modifier = contentModifier,
            )
            HomeTab.Map -> MapScreen(
                events = events.orEmpty(),
                onEventClick = onEventClick,
                modifier = contentModifier,
                initialLat = viewModel.mapCameraLat,
                initialLng = viewModel.mapCameraLng,
                initialZoom = viewModel.mapCameraZoom,
                onCameraChange = { lat, lng, zoom ->
                    viewModel.mapCameraLat = lat
                    viewModel.mapCameraLng = lng
                    viewModel.mapCameraZoom = zoom
                },
            )
            HomeTab.Purchases -> PurchasesScreen(
                onPurchaseClick = onPurchaseClick,
                viewModel = viewModel,
                modifier = contentModifier,
            )
        }
    }
}

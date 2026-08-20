package br.com.valmir.eventshow.ui.purchases

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.valmir.eventshow.R
import br.com.valmir.eventshow.data.Event
import br.com.valmir.eventshow.ui.events.EventList
import br.com.valmir.eventshow.ui.events.EventsViewModel

@Composable
fun PurchasesScreen(
    onPurchaseClick: (String) -> Unit,
    viewModel: EventsViewModel,
    modifier: Modifier = Modifier,
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    EventList(
        events = events?.filter(Event::purchased),
        emptyMessage = stringResource(R.string.purchases_empty),
        onItemClick = onPurchaseClick,
        modifier = modifier,
    )
}

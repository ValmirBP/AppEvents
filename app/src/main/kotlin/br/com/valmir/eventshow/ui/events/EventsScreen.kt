package br.com.valmir.eventshow.ui.events

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.valmir.eventshow.R
import br.com.valmir.eventshow.data.Event
import br.com.valmir.eventshow.ui.components.EventListItem

@Composable
fun EventsScreen(
    onEventClick: (String) -> Unit,
    viewModel: EventsViewModel,
    modifier: Modifier = Modifier,
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    EventList(
        events = events,
        emptyMessage = stringResource(R.string.events_empty),
        onItemClick = onEventClick,
        modifier = modifier,
    )
}

@Composable
fun EventList(
    events: List<Event>?,
    emptyMessage: String,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        events == null -> Box(modifier, contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        events.isEmpty() -> Box(modifier, contentAlignment = Alignment.Center) {
            Text(
                text = emptyMessage,
                modifier = Modifier.padding(24.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        else -> LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(events, key = Event::id) { event ->
                EventListItem(
                    event = event,
                    onClick = { onItemClick(event.id) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

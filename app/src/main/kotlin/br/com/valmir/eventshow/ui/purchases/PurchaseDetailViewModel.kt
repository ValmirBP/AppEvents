package br.com.valmir.eventshow.ui.purchases

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.valmir.eventshow.data.Event
import br.com.valmir.eventshow.data.EventRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class PurchaseDetailViewModel(eventId: String) : ViewModel() {

    val event: StateFlow<Event?> = EventRepository.events
        .map { events -> events.firstOrNull { it.id == eventId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

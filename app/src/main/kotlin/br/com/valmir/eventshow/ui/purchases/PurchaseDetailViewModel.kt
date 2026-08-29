package br.com.valmir.eventshow.ui.purchases

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.valmir.eventshow.data.EventRepository
import br.com.valmir.eventshow.ui.events.EventLookupState
import br.com.valmir.eventshow.ui.events.lookupState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class PurchaseDetailViewModel(eventId: String) : ViewModel() {

    val uiState: StateFlow<EventLookupState> = EventRepository.events
        .map { events -> events.lookupState(eventId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EventLookupState.Loading)
}

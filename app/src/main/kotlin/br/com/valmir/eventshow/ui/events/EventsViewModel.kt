package br.com.valmir.eventshow.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.valmir.eventshow.data.Event
import br.com.valmir.eventshow.data.EventRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn

class EventsViewModel : ViewModel() {

    val events: StateFlow<List<Event>?> = EventRepository.events
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

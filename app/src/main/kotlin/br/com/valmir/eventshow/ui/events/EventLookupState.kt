package br.com.valmir.eventshow.ui.events

import br.com.valmir.eventshow.data.Event

sealed interface EventLookupState {
    data object Loading : EventLookupState
    data object NotFound : EventLookupState
    data class Found(val event: Event) : EventLookupState
}

fun List<Event>.lookupState(eventId: String): EventLookupState =
    firstOrNull { it.id == eventId }?.let(EventLookupState::Found) ?: EventLookupState.NotFound

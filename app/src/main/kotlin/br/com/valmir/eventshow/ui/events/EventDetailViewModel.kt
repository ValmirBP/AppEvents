package br.com.valmir.eventshow.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.valmir.eventshow.data.BoletoGenerator
import br.com.valmir.eventshow.data.Event
import br.com.valmir.eventshow.data.EventRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EventDetailViewModel(private val eventId: String) : ViewModel() {

    val event: StateFlow<Event?> = EventRepository.events
        .map { events -> events.firstOrNull { it.id == eventId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _quantity = MutableStateFlow(1)
    val quantity: StateFlow<Int> = _quantity.asStateFlow()

    private val _generating = MutableStateFlow(false)
    val generating: StateFlow<Boolean> = _generating.asStateFlow()

    fun increaseQuantity() {
        _quantity.update { it + 1 }
    }

    fun decreaseQuantity() {
        _quantity.update { (it - 1).coerceAtLeast(1) }
    }

    fun generateBoleto() {
        if (_generating.value) return
        viewModelScope.launch {
            _generating.value = true
            try {
                EventRepository.saveBoleto(eventId, BoletoGenerator.generate())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // A tela continua exibindo o botão; o usuário pode tentar de novo.
            } finally {
                _generating.value = false
            }
        }
    }
}

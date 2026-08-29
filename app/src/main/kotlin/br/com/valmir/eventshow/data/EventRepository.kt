package br.com.valmir.eventshow.data

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await

object EventRepository {

    private val eventsRef get() = Firebase.database.reference.child("evento")

    // Sobrepõe a compra feita localmente por cima da lista vigente, para que
    // ela nunca desapareça mesmo que a escrita no Firebase falhe ou demore.
    private data class PurchaseOverride(val boleto: String, val quantidade: Int)

    private val localPurchases = MutableStateFlow<Map<String, PurchaseOverride>>(emptyMap())

    // null = Firebase ainda não respondeu; lista vazia = respondeu sem dados.
    // Em ambos os casos cai no catálogo local, para o app funcionar mesmo
    // sem banco configurado ou se o nó "evento" for esvaziado depois.
    private val remoteEvents: Flow<List<Event>?> = callbackFlow<List<Event>?> {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val events = snapshot.children.mapNotNull { child ->
                    val key = child.key ?: return@mapNotNull null
                    child.getValue(Event::class.java)?.copy(id = key)
                }
                trySend(events)
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(emptyList())
            }
        }
        eventsRef.addValueEventListener(listener)
        awaitClose { eventsRef.removeEventListener(listener) }
    }.onStart { emit(null) }

    val events: Flow<List<Event>> = combine(remoteEvents, localPurchases) { remote, overrides ->
        val base = if (remote.isNullOrEmpty()) EventCatalog.events else remote
        if (overrides.isEmpty()) {
            base
        } else {
            base.map { event ->
                overrides[event.id]?.let { event.copy(boleto = it.boleto, quantidade = it.quantidade) } ?: event
            }
        }
    }

    suspend fun purchase(eventId: String, boleto: String, quantidade: Int) {
        localPurchases.update { it + (eventId to PurchaseOverride(boleto, quantidade)) }
        runCatching {
            eventsRef.child(eventId)
                .updateChildren(mapOf("boleto" to boleto, "quantidade" to quantidade))
                .await()
        }
    }
}

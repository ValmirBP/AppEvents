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
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

object EventRepository {

    private val eventsRef get() = Firebase.database.reference.child("evento")

    private val localEvents = MutableStateFlow(EventCatalog.events)

    private val remoteEvents: Flow<List<Event>> = callbackFlow {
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
    }

    // O catálogo local aparece de imediato; os dados do Firebase assumem
    // assim que existirem, para o app funcionar mesmo sem banco configurado.
    val events: Flow<List<Event>> = channelFlow {
        var remoteHasData = false
        launch {
            localEvents.collect { if (!remoteHasData) send(it) }
        }
        remoteEvents.collect { remote ->
            if (remote.isNotEmpty()) {
                remoteHasData = true
                send(remote)
            }
        }
    }

    suspend fun saveBoleto(eventId: String, boleto: String) {
        localEvents.update { list ->
            list.map { if (it.id == eventId) it.copy(boleto = boleto) else it }
        }
        runCatching { eventsRef.child(eventId).child("boleto").setValue(boleto).await() }
    }
}

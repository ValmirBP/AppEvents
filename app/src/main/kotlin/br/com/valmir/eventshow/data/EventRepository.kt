package br.com.valmir.eventshow.data

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

object EventRepository {

    private val eventsRef get() = Firebase.database.reference.child("evento")

    val events: Flow<List<Event>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val events = snapshot.children.mapNotNull { child ->
                    val key = child.key ?: return@mapNotNull null
                    child.getValue(Event::class.java)?.copy(id = key)
                }
                trySend(events)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        eventsRef.addValueEventListener(listener)
        awaitClose { eventsRef.removeEventListener(listener) }
    }

    suspend fun saveBoleto(eventId: String, boleto: String) {
        eventsRef.child(eventId).child("boleto").setValue(boleto).await()
    }
}

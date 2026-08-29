package br.com.valmir.eventshow.data

import com.google.firebase.database.Exclude

data class Event(
    @get:Exclude val id: String = "",
    val nome: String = "",
    val data: String = "",
    val endereco: String = "",
    val sobre: String = "",
    val codigo: String = "",
    val boleto: String = "",
    val quantidade: Int = 1,
    val img: Int = 0,
    val lat: Double = 0.0,
    val lng: Double = 0.0,
) {
    @get:Exclude
    val purchased: Boolean
        get() = boleto.isNotBlank()

    @get:Exclude
    val hasLocation: Boolean
        get() = lat != 0.0 || lng != 0.0
}

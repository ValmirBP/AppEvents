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
    val img: Int = 0,
) {
    @get:Exclude
    val purchased: Boolean
        get() = boleto.isNotBlank()
}

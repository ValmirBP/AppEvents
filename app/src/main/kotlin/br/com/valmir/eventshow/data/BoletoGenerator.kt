package br.com.valmir.eventshow.data

import kotlin.random.Random

object BoletoGenerator {

    /** Gera uma linha digitável fictícia no formato usado por boletos bancários. */
    fun generate(random: Random = Random.Default): String {
        fun digits(count: Int) = buildString {
            repeat(count) { append(random.nextInt(10)) }
        }
        return "${digits(5)}.${digits(6)} ${digits(5)}.${digits(6)} ${digits(5)}.${digits(6)} ${digits(1)} ${digits(14)}"
    }
}

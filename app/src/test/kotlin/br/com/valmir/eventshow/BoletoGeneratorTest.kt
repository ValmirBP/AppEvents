package br.com.valmir.eventshow

import br.com.valmir.eventshow.data.BoletoGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoletoGeneratorTest {

    private val format = Regex("""\d{5}\.\d{6} \d{5}\.\d{6} \d{5}\.\d{6} \d \d{14}""")

    @Test
    fun `linha digitavel segue o formato de boleto`() {
        val boleto = BoletoGenerator.generate()
        assertTrue("Formato inválido: $boleto", format.matches(boleto))
    }

    @Test
    fun `mesma seed gera o mesmo boleto`() {
        assertEquals(BoletoGenerator.generate(Random(42)), BoletoGenerator.generate(Random(42)))
    }
}

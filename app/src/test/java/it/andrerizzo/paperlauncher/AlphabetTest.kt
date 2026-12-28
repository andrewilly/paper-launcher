package it.andrerizzo.paperlauncher

import it.andrerizzo.paperlauncher.data.Alphabet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AlphabetTest {

    @Test
    fun sectionOf_usesFirstLetterUppercased() {
        assertEquals('T', Alphabet.sectionOf("Telefono"))
        assertEquals('W', Alphabet.sectionOf("whatsapp"))
        assertEquals('T', Alphabet.sectionOf("  Telefono"))
    }

    @Test
    fun sectionOf_fallsBackToHash() {
        assertEquals('#', Alphabet.sectionOf(""))
        assertEquals('#', Alphabet.sectionOf("   "))
        assertEquals('#', Alphabet.sectionOf("3D Viewer"))
        // Le lettere accentate maiuscole fuori da A-Z finiscono nella sezione '#'
        assertEquals('#', Alphabet.sectionOf("èclair"))
    }

    @Test
    fun buildIndex_collapsesRepeatedSections() {
        val index = Alphabet.buildIndex(listOf('B', 'B', 'C', 'C', 'C', 'T'))
        assertEquals(listOf('B' to 0, 'C' to 2, 'T' to 5), index)
    }

    @Test
    fun buildIndex_emptyListGivesEmptyIndex() {
        assertTrue(Alphabet.buildIndex(emptyList()).isEmpty())
    }

    @Test
    fun matchesQuery_isCaseInsensitiveAndIgnoresBlanks() {
        assertTrue(Alphabet.matchesQuery("Telefono", ""))
        assertTrue(Alphabet.matchesQuery("Telefono", "   "))
        assertTrue(Alphabet.matchesQuery("Telefono", "LEF"))
        assertFalse(Alphabet.matchesQuery("Telefono", "sms"))
    }
}

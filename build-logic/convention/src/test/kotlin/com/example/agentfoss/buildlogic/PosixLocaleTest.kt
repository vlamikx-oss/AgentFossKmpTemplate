package com.example.agentfoss.buildlogic

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PosixLocaleTest {
    @Test
    fun `reads the language and the country of a locale name`() {
        assertEquals(JvmLocale(language = "de", country = "DE"), jvmLocaleOf("de_DE.UTF-8"))
        assertEquals(JvmLocale(language = "pt", country = "BR"), jvmLocaleOf("pt_BR"))
        assertEquals(JvmLocale(language = "ca", country = "ES"), jvmLocaleOf("ca_ES.UTF-8@valencia"))
        assertEquals(JvmLocale(language = "de", country = ""), jvmLocaleOf("de"))
    }

    @Test
    fun `has no locale for the C locale or nothing`() {
        assertNull(jvmLocaleOf("C"))
        assertNull(jvmLocaleOf("C.UTF-8"))
        assertNull(jvmLocaleOf("POSIX"))
        assertNull(jvmLocaleOf(""))
    }

    @Test
    fun `takes the variable that decides the language of messages`() {
        val all = mapOf("LC_ALL" to "fr_FR.UTF-8", "LC_MESSAGES" to "de_DE.UTF-8", "LANG" to "en_US.UTF-8")

        assertEquals("fr_FR.UTF-8", messagesLocaleName(all::get))
        assertEquals("de_DE.UTF-8", messagesLocaleName((all - "LC_ALL")::get))
        assertEquals("en_US.UTF-8", messagesLocaleName(mapOf("LC_ALL" to "", "LANG" to "en_US.UTF-8")::get))
        assertNull(messagesLocaleName(emptyMap<String, String>()::get))
    }
}

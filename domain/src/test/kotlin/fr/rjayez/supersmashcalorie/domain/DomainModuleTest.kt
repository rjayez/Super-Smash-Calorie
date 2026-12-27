package fr.rjayez.supersmashcalorie.domain

import org.junit.Assert.assertThrows
import org.junit.Test

class DomainModuleTest {
    @Test
    fun `le module domaine se teste sans Android`() {
        assertThrows(ClassNotFoundException::class.java) {
            Class.forName("android.os.Build")
        }
    }
}

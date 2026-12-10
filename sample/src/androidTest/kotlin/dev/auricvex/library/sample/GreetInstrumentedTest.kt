package dev.auricvex.library.sample

import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.auricvex.library.Formality
import dev.auricvex.library.Greeter
import dev.auricvex.library.greet
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Exercises the library on device. Runs on the x86_64 emulator,
 * locally only — never in CI (see README.md).
 */
@RunWith(AndroidJUnit4::class)
class GreetInstrumentedTest {
    @Test
    fun greetReturnsHelloMessage() {
        val greeting = greet("Ade")
        assertEquals("Hello, Ade!", greeting.message)
    }

    @Test
    fun greeterCountsGreetings() {
        val greeter = Greeter(Formality.Formal)
        greeter.greet("Ade")
        assertEquals(1, greeter.greetingsServed)
    }
}

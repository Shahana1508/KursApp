package az.example.kurs

import az.example.kurs.domain.validation.AmountParseResult
import az.example.kurs.domain.validation.AmountParser
import org.junit.Test

import org.junit.Assert.*
import java.math.BigDecimal

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class AmountParserTest {

    @Test
    fun `empty input returns Empty`() {
        assertEquals(
            AmountParseResult.Empty,
            AmountParser.parse("")
        )
    }

    @Test
    fun `whitespace input returns Empty`() {
        assertEquals(
            AmountParseResult.Empty,
            AmountParser.parse("   ")
        )
    }

    @Test
    fun `comma decimal is accepted`() {
        assertEquals(
            AmountParseResult.Valid(BigDecimal("12.5")),
            AmountParser.parse("12,5")
        )
    }

    @Test
    fun `three decimal places return Invalid`() {
        assertEquals(
            AmountParseResult.Invalid,
            AmountParser.parse("12.555")
        )
    }

    @Test
    fun `amount above maximum returns TooLarge`() {
        assertEquals(
            AmountParseResult.TooLarge,
            AmountParser.parse("1000000000.01")
        )
    }

    @Test
    fun `zero returns Invalid`() {
        assertEquals(
            AmountParseResult.Invalid,
            AmountParser.parse("0")
        )
    }
}
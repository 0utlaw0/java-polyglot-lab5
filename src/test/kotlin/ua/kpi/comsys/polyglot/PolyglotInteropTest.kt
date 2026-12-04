package ua.kpi.comsys.polyglot

import java.math.BigDecimal
import kotlin.system.measureTimeMillis
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import ua.kpi.comsys.polyglot.java.ConversionRequest
import ua.kpi.comsys.polyglot.java.JavaRateRepository
import ua.kpi.comsys.polyglot.kotlin.CurrencyRiskProcessor
import ua.kpi.comsys.polyglot.kotlin.formattedHeader

class PolyglotInteropTest {

    @Test
    fun `should calculate known and fallback rates with fee policy`() {
        val repo = JavaRateRepository()
        assertEquals("[PROVIDER: FX-RISK-25]", repo.formattedHeader())

        val requests = listOf(
            ConversionRequest("USD", "UAH", BigDecimal("100.00")), // 100 * 41.50 * 1.01 = 4191.5000
            ConversionRequest("UNKNOWN", "UAH", BigDecimal("10.00")) // 10 * 2.00 * 1.01 = 20.2000
        )

        CurrencyRiskProcessor(repo).use { processor ->
            val results = processor.convertBatchAsync(
                requests = requests,
                fallbackRate = BigDecimal("2.00")
            ).join()

            assertEquals(2, results.size)
            assertEquals(BigDecimal("4191.5000"), results[0])
            assertEquals(BigDecimal("20.2000"), results[1])
        }
    }

    @Test
    fun `should execute batch requests in parallel over virtual threads`() {
        val repo = JavaRateRepository()
        val requests = List(10) {
            ConversionRequest("EUR", "UAH", BigDecimal("10.00"))
        }

        CurrencyRiskProcessor(repo).use { processor ->
            val elapsed = measureTimeMillis {
                val res = processor.convertBatchAsync(requests).join()
                assertEquals(10, res.size)
            }
            // 10 запитів по 150-250 мс паралельно мають виконатись значно швидше за послідовні 1500+ мс
            assertTrue(elapsed < 900, "Expected parallel execution under 900ms, got ${elapsed}ms")
        }
    }

    @Test
    fun `should throw IllegalArgumentException on invalid inputs`() {
        assertThrows(IllegalArgumentException::class.java) {
            ConversionRequest("USD", "UAH", BigDecimal("-5.00"))
        }

        val repo = JavaRateRepository()
        CurrencyRiskProcessor(repo).use { processor ->
            assertThrows(IllegalArgumentException::class.java) {
                processor.convertBatchAsync(emptyList())
            }
        }
    }
}
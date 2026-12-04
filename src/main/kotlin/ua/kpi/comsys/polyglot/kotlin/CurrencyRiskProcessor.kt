package ua.kpi.comsys.polyglot.kotlin

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.future.future
import ua.kpi.comsys.polyglot.java.ConversionRequest
import ua.kpi.comsys.polyglot.java.JavaRateRepository

class CurrencyRiskProcessor(
    private val repository: JavaRateRepository
) : AutoCloseable {

    private val virtualExecutor = Executors.newVirtualThreadPerTaskExecutor()
    private val loomDispatcher = virtualExecutor.asCoroutineDispatcher()

    suspend fun processBatchConversions(
        requests: List<ConversionRequest>,
        fallbackRate: BigDecimal,
        clientTier: String = "STANDARD"
    ): List<BigDecimal> = coroutineScope {
        require(requests.isNotEmpty()) { "Requests list must not be empty" }
        require(fallbackRate > BigDecimal.ZERO) { "Fallback rate must be positive" }

        val feePolicy = repository.getFeePolicy(clientTier)
        val feeMultiplier = BigDecimal.ONE.add(feePolicy.feePercent())

        requests.map { req ->
            async(loomDispatcher) {
                // findExchangeRate повертає @Nullable BigDecimal -> компілятор Kotlin змушує обробити null через ?:
                val effectiveRate: BigDecimal =
                    repository.findExchangeRate(req.sourceCurrency(), req.targetCurrency()) ?: fallbackRate

                val baseAmount = req.amount().multiply(effectiveRate)
                baseAmount.multiply(feeMultiplier).setScale(4, RoundingMode.HALF_UP)
            }
        }.awaitAll()
    }

    @JvmOverloads
    @Throws(IllegalArgumentException::class)
    fun convertBatchAsync(
        requests: List<ConversionRequest>,
        fallbackRate: BigDecimal = BigDecimal.ONE,
        clientTier: String = "STANDARD"
    ): CompletableFuture<List<BigDecimal>> {
        if (requests.isEmpty()) {
            throw IllegalArgumentException("Requests list must not be empty")
        }
        if (fallbackRate <= BigDecimal.ZERO) {
            throw IllegalArgumentException("Fallback rate must be positive")
        }

        return kotlinx.coroutines.CoroutineScope(loomDispatcher).future {
            processBatchConversions(requests, fallbackRate, clientTier)
        }
    }

    override fun close() {
        loomDispatcher.close()
        virtualExecutor.shutdown()
    }
}
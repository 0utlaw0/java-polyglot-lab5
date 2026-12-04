package ua.kpi.comsys.java;

import ua.kpi.comsys.polyglot.java.ConversionRequest;
import ua.kpi.comsys.polyglot.java.JavaRateRepository;
import ua.kpi.comsys.polyglot.kotlin.CurrencyRiskProcessor;
import ua.kpi.comsys.polyglot.kotlin.ExtensionsKt;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class HybridApp {
    public static void main(String[] args) {
        System.out.println("=== Java 25 - Kotlin Polyglot Interop Application ===");

        var repo = new JavaRateRepository();

        // Статичний виклик Kotlin extension-функції через згенерований клас ExtensionsKt
        String badge = ExtensionsKt.formattedHeader(repo);
        System.out.println("Extension Result: " + badge);

        var requests = List.of(
                new ConversionRequest("USD", "UAH", new BigDecimal("100.00")),
                new ConversionRequest("EUR", "USD", new BigDecimal("250.00")),
                new ConversionRequest("USD", "JPY", new BigDecimal("50.00")) // Невідома пара -> спрацює fallbackRate
        );

        try (var service = new CurrencyRiskProcessor(repo)) {
            long startMs = System.currentTimeMillis();

            // Виклик перевантаженого методу з дефолтними параметрами завдяки @JvmOverloads
            CompletableFuture<List<BigDecimal>> future = service.convertBatchAsync(requests);
            var result = future.join();

            long elapsedMs = System.currentTimeMillis() - startMs;
            System.out.println("Processed result: " + result + " (in " + elapsedMs + " ms)");
        }
    }
}
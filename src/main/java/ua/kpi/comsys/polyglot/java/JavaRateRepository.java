package ua.kpi.comsys.polyglot.java;

import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class JavaRateRepository {

    public static final String MODULE_CODE = "FX-RISK-25";

    private final Map<String, BigDecimal> exchangeRates;

    public JavaRateRepository() {
        this.exchangeRates = Map.of(
                "USD->UAH", new BigDecimal("41.50"),
                "EUR->UAH", new BigDecimal("44.80"),
                "EUR->USD", new BigDecimal("1.08"),
                "GBP->USD", new BigDecimal("1.27"),
                "USD->PLN", new BigDecimal("4.02")
        );
    }

    public @Nullable BigDecimal findExchangeRate(String from, String to) {
        Objects.requireNonNull(from, "Source currency must not be null");
        Objects.requireNonNull(to, "Target currency must not be null");

        int delayMs = ThreadLocalRandom.current().nextInt(150, 251);
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Database request interrupted", e);
        }

        String pairKey = from.toUpperCase() + "->" + to.toUpperCase();
        return exchangeRates.get(pairKey);
    }

    public RateFeePolicy getFeePolicy(String clientTier) {
        Objects.requireNonNull(clientTier, "Client tier must not be null");
        return new RateFeePolicy(new BigDecimal("0.01"), "VIP".equalsIgnoreCase(clientTier));
    }
}
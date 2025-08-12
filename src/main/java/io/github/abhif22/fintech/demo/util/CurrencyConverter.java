package io.github.abhif22.fintech.demo.util;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class CurrencyConverter {
    private static final Map<String, BigDecimal> rates = Map.of(
            "USD_EUR", BigDecimal.valueOf(0.9),
            "EUR_USD", BigDecimal.valueOf(1.1));

    public BigDecimal convert(BigDecimal amount, Currency from, Currency to) {
        if (from.equals(to))
            return amount;
        return amount.multiply(rates.getOrDefault(from + "_" + to, BigDecimal.ONE));
    }
}

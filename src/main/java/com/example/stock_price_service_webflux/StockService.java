package com.example.stock_price_service_webflux;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class StockService {
    private final Map<String, Double> stockBasePrices = Map.of(
            "AAPL", 150.00,
            "GOOG", 2800.00,
            "MSFT", 300.00,
            "AMZN", 3400.00,
            "TSLA", 700.00
    );

    public Double getBasePrice(String symbol) {
        return stockBasePrices.get(symbol);
    }

    public boolean symbolExists(String symbol) {
        return stockBasePrices.containsKey(symbol);
    }
}
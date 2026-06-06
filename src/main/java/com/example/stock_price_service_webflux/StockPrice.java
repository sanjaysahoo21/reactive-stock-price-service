package com.example.stock_price_service_webflux;

public record StockPrice(String symbol, Double price, Long timestamp) {
}
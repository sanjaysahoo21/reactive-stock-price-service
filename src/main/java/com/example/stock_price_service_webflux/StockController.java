package com.example.stock_price_service_webflux;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/stocks")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping("/{symbol}")
    public Mono<StockPrice> getSingleStock(@PathVariable String symbol) {
        return Mono.justOrEmpty(stockService.getBasePrice(symbol))
                .map(price -> new StockPrice(symbol, price, System.currentTimeMillis()))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Symbol not found: " + symbol)));
    }

    @GetMapping
    public Flux<StockPrice> getMultipleStocks(@RequestParam("symbols") String symbolsStr) {
        return Flux.fromIterable(Arrays.asList(symbolsStr.split(",")))
                .map(String::trim)
                .filter(stockService::symbolExists)
                .map(symbol -> new StockPrice(symbol, stockService.getBasePrice(symbol), System.currentTimeMillis()));
    }

    @GetMapping(value = "/stream/{symbol}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<StockPrice>> streamStock(@PathVariable String symbol) {
        return Mono.justOrEmpty(stockService.getBasePrice(symbol))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Symbol not found: " + symbol)))
                .flatMapMany(basePrice ->
                        Flux.interval(Duration.ofSeconds(2))
                                .map(sequence -> {
                                    double fluctuation = basePrice * 0.05 * (ThreadLocalRandom.current().nextDouble() * 2 - 1);
                                    double newPrice = Math.round((basePrice + fluctuation) * 100.0) / 100.0;
                                    return ServerSentEvent.<StockPrice>builder()
                                            .data(new StockPrice(symbol, newPrice, System.currentTimeMillis()))
                                            .build();
                                })
                );
    }
}
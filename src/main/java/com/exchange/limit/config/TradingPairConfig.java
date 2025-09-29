package com.exchange.limit.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@Data
@Component
@ConfigurationProperties(prefix = "exchange")
public class TradingPairConfig {
    private Set<String> tradingPairs = new HashSet<>();

    @PostConstruct
    public void initialize() {
        if (tradingPairs.isEmpty()) {
            throw new IllegalStateException("TradingPairConfig: No trading pairs configured");
        }
        log.info("Loaded {} trading pairs: {}", tradingPairs.size(), tradingPairs);
    }

    public boolean isValidTradingPair(String pair) {
        return tradingPairs.contains(pair);
    }
}
package com.exchange.limit.cache;

import com.exchange.limit.config.TradingPairConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class ListedSymbolCache {
    
    private final TradingPairConfig tradingPairConfig;
    private static Set<String> listedSymbols;

    @PostConstruct
    public void initCache() {
        listedSymbols = new HashSet<>();
        
        for (String pair : tradingPairConfig.getTradingPairs()) {
            String[] symbols = pair.split("_");
            listedSymbols.add(symbols[0]);
        }
        log.info("Initialized symbol cache with {} symbols: {}", listedSymbols.size(), listedSymbols);
    }

    public static boolean isValidSymbol(String symbol) {
        return listedSymbols != null && listedSymbols.contains(symbol);
    }
}
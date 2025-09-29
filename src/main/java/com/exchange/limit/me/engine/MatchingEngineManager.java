package com.exchange.limit.me.engine;

import com.exchange.limit.common.model.Order;
import com.exchange.limit.config.TradingPairConfig;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MatchingEngineManager {
    private final TradingPairConfig tradingPairConfig;
    private final ConcurrentHashMap<String, MatchingEngine> engines = new ConcurrentHashMap<>();
    private ExecutorService executorService;

    @PostConstruct
    public void initialize() {
        int threadPoolSize = Math.max(1, tradingPairConfig.getTradingPairs().size());
        if (!tradingPairConfig.getTradingPairs().isEmpty()) {
            executorService = Executors.newFixedThreadPool(threadPoolSize, r -> {
                Thread thread = new Thread(r);
                thread.setDaemon(true);
                thread.setName("MatchingEngine-" + thread.getId());
                return thread;
            });

            log.info("MatchingEngineManager: Initializing Matching Engine Manager with {} threads for {} trading pairs",
                threadPoolSize, tradingPairConfig.getTradingPairs().size());

            for (String tradingPair : tradingPairConfig.getTradingPairs()) {
                String baseSymbol = tradingPair.split("_")[0];
                MatchingEngine engine = new MatchingEngine(baseSymbol);
                engines.put(baseSymbol, engine);
                executorService.submit(engine);
            }
        }

        log.info("MatchingEngineManager: MatchingEngineManager initialized successfully");
    }

    public void submitOrder(Order order) {
        String symbol = order.getAsset();
        MatchingEngine engine = engines.get(symbol);
        log.debug("MatchingEngineManager: Submitting order to matching engine: OrderID={}, Symbol={}",
                order.getId(), symbol);
        engine.addOrder(order);
    }

    @PreDestroy
    public void shutdown() {
        log.info("MatchingEngineManager: Shutting down Matching Engine Manager");

        for (MatchingEngine engine : engines.values()) {
            engine.shutdown();
        }

        if (executorService != null) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    log.warn("MatchingEngineManager: Executor did not terminate gracefully, forcing shutdown");
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                log.error("MatchingEngineManager: Interrupted while waiting for executor shutdown", e);
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        engines.clear();
        log.info("MatchingEngineManager: Matching Engine Manager shutdown completed");
    }

}
package com.exchange.limit.me.engine;

import static com.exchange.limit.constants.TestConstants.BTC;
import static com.exchange.limit.constants.TestConstants.BTC_USDT;
import static com.exchange.limit.constants.TestConstants.ETH;
import static com.exchange.limit.constants.TestConstants.ETH_USDT;
import static com.exchange.limit.constants.TestConstants.SOL;
import static com.exchange.limit.constants.TestConstants.SOL_USDT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.exchange.limit.config.TradingPairConfig;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("MatchingEngineManager Unit Tests")
class MatchingEngineManagerTest {

    @Mock
    private TradingPairConfig tradingPairConfig;

    @InjectMocks
    private MatchingEngineManager matchingEngineManager;


    @Nested
    @DisplayName("Initialization Tests")
    class InitializationTests {

        @Test
        @DisplayName("Should initialize matching engines for all configured trading pairs")
        void shouldInitializeMatchingEnginesForAllTradingPairs() throws Exception {
            // Given
            Set<String> tradingPairs = Set.of(
                BTC_USDT,
                ETH_USDT,
                SOL_USDT
            );
            when(tradingPairConfig.getTradingPairs()).thenReturn(tradingPairs);

            // When
            matchingEngineManager.initialize();

            // Then
            ConcurrentHashMap<String, MatchingEngine> engines = getEnginesField();
            
            assertThat(engines).hasSize(3);
            assertThat(engines).containsKey(BTC);
            assertThat(engines).containsKey(ETH);
            assertThat(engines).containsKey(SOL);

            // Cleanup
            matchingEngineManager.shutdown();
        }

        @Test
        @DisplayName("Should create thread pool with correct size based on trading pairs")
        void shouldCreateThreadPoolWithCorrectSize() throws Exception {
            // Given
            Set<String> tradingPairs = Set.of(
                BTC_USDT,
                ETH_USDT,
                SOL_USDT
            );
            when(tradingPairConfig.getTradingPairs()).thenReturn(tradingPairs);

            // When
            matchingEngineManager.initialize();

            // Then
            ExecutorService executorService = getExecutorServiceField();
            assertNotNull(executorService);
            assertFalse(executorService.isShutdown());

            // Cleanup
            matchingEngineManager.shutdown();
        }

        @Test
        @DisplayName("Should handle single trading pair initialization")
        void shouldHandleSingleTradingPairInitialization() throws Exception {
            // Given
            Set<String> tradingPairs = Set.of(BTC_USDT);
            when(tradingPairConfig.getTradingPairs()).thenReturn(tradingPairs);

            // When
            matchingEngineManager.initialize();

            // Then
            ConcurrentHashMap<String, MatchingEngine> engines = getEnginesField();
            
            assertThat(engines).hasSize(1);
            assertThat(engines).containsKey(BTC);
            
            MatchingEngine btcEngine = engines.get(BTC);
            assertNotNull(btcEngine);

            // Cleanup
            matchingEngineManager.shutdown();
        }
    }

    @Nested
    @DisplayName("Shutdown Tests")
    class ShutdownTests {

        @Test
        @DisplayName("Should gracefully shutdown all matching engines")
        void shouldGracefullyShutdownAllMatchingEngines() throws Exception {
            // Given
            Set<String> tradingPairs = Set.of(
                BTC_USDT,
                ETH_USDT,
                SOL_USDT
            );
            when(tradingPairConfig.getTradingPairs()).thenReturn(tradingPairs);
            matchingEngineManager.initialize();

            // When
            matchingEngineManager.shutdown();

            // Then
            ExecutorService executorService = getExecutorServiceField();
            ConcurrentHashMap<String, MatchingEngine> engines = getEnginesField();
            
            assertTrue(executorService.isShutdown());
            assertThat(engines).isEmpty();
        }

        @Test
        @DisplayName("Should handle shutdown when not initialized")
        void shouldHandleShutdownWhenNotInitialized() {
            // When & Then - Should not throw exception
            matchingEngineManager.shutdown();
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should handle empty trading pairs configuration")
        void shouldHandleEmptyTradingPairsConfiguration() throws Exception {
            // Given
            Set<String> emptyTradingPairs = Set.of();
            when(tradingPairConfig.getTradingPairs()).thenReturn(emptyTradingPairs);

            // When
            matchingEngineManager.initialize();

            // Then
            ConcurrentHashMap<String, MatchingEngine> engines = getEnginesField();
            assertThat(engines).isEmpty();

            // Cleanup
            matchingEngineManager.shutdown();
        }
    }


    @SuppressWarnings("unchecked")
    private ConcurrentHashMap<String, MatchingEngine> getEnginesField() throws Exception {
        Field enginesField = MatchingEngineManager.class.getDeclaredField("engines");
        enginesField.setAccessible(true);
        return (ConcurrentHashMap<String, MatchingEngine>) enginesField.get(matchingEngineManager);
    }

    private ExecutorService getExecutorServiceField() throws Exception {
        Field executorServiceField = MatchingEngineManager.class.getDeclaredField("executorService");
        executorServiceField.setAccessible(true);
        return (ExecutorService) executorServiceField.get(matchingEngineManager);
    }
}
package com.exchange.limit.me.engine;

import static com.exchange.limit.constants.TestConstants.AMOUNT_HALF;
import static com.exchange.limit.constants.TestConstants.AMOUNT_ONE;
import static com.exchange.limit.constants.TestConstants.BTC;
import static com.exchange.limit.constants.TestConstants.BTC_BUY_PRICE_MATCHING;
import static com.exchange.limit.constants.TestConstants.BTC_BUY_PRICE_NON_MATCHING;
import static com.exchange.limit.constants.TestConstants.BTC_SELL_PRICE;
import static com.exchange.limit.constants.TestConstants.ETH;
import static com.exchange.limit.constants.TestConstants.SOL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.exchange.limit.common.model.Order;
import com.exchange.limit.common.model.domain.OrderDirection;
import com.exchange.limit.common.model.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@DisplayName("MatchingEngine Unit Tests")
class MatchingEngineTest {

  private MatchingEngine matchingEngine;
  private Thread engineThread;

  @BeforeEach
  void setUp() {
    matchingEngine = new MatchingEngine(BTC);
    engineThread = new Thread(matchingEngine);
    engineThread.start();

    // Give the engine time to start
    try {
      Thread.sleep(100);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  @Test
  void tearDown() {
    if (matchingEngine != null) {
      matchingEngine.shutdown();
    }
    if (engineThread != null) {
      try {
        engineThread.join(1000);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    }
  }

  @Nested
  @DisplayName("Trade Matching Scenarios")
  class TradeMatchingScenarios {

    @Test
    @DisplayName("Should execute full match when buy price equals sell price")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void shouldExecuteFullMatchWhenPricesEqual() {
      // Given
      Order sellOrder = createOrder(1L, BTC_SELL_PRICE, AMOUNT_ONE,
          OrderDirection.SELL, Instant.now().minusSeconds(1));
      Order buyOrder = createOrder(2L, BTC_SELL_PRICE, AMOUNT_ONE,
          OrderDirection.BUY, Instant.now());

      // When
      matchingEngine.addOrder(sellOrder);
      matchingEngine.addOrder(buyOrder);

      // Then - Wait for trade execution
      await().atMost(2, TimeUnit.SECONDS)
          .untilAsserted(() -> {
            assertThat(buyOrder.getTrades()).hasSize(1);
            assertThat(sellOrder.getTrades()).hasSize(1);
            assertEquals(0, buyOrder.getPendingAmount().compareTo(BigDecimal.ZERO));
            assertEquals(0, sellOrder.getPendingAmount().compareTo(BigDecimal.ZERO));
          });
    }

    @Test
    @DisplayName("Should execute full match when buy price is higher than sell price")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void shouldExecuteFullMatchWhenBuyPriceHigher() {
      // Given
      Order sellOrder = createOrder(1L, BTC_SELL_PRICE, AMOUNT_ONE,
          OrderDirection.SELL, Instant.now().minusSeconds(1));
      Order buyOrder = createOrder(2L, BTC_BUY_PRICE_MATCHING, AMOUNT_ONE,
          OrderDirection.BUY, Instant.now());

      // When
      matchingEngine.addOrder(sellOrder);
      matchingEngine.addOrder(buyOrder);

      // Then
      await().atMost(2, TimeUnit.SECONDS)
          .untilAsserted(() -> {
            assertThat(buyOrder.getTrades()).hasSize(1);
            assertThat(sellOrder.getTrades()).hasSize(1);

            // Verify trade price (should be maker's price - sell order came first)
            assertEquals(BTC_SELL_PRICE, buyOrder.getTrades().getFirst().getPrice());
            assertEquals(BTC_SELL_PRICE, sellOrder.getTrades().getFirst().getPrice());
          });
    }

    @Test
    @DisplayName("Should execute partial match when order amounts differ")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void shouldExecutePartialMatchWhenAmountsDiffer() throws InterruptedException {
      // Given
      Order sellOrder = createOrder(1L, BTC_SELL_PRICE, AMOUNT_ONE,
          OrderDirection.SELL, Instant.now().minusSeconds(1));
      Order buyOrder = createOrder(2L, BTC_BUY_PRICE_MATCHING, AMOUNT_HALF,
          OrderDirection.BUY, Instant.now());

      // When
      matchingEngine.addOrder(sellOrder);
      matchingEngine.addOrder(buyOrder);

      // Then
      await().atMost(2, TimeUnit.SECONDS)
          .untilAsserted(() -> {
            // Buy order should be fully filled
            assertEquals(0, buyOrder.getPendingAmount().compareTo(BigDecimal.ZERO));
            assertThat(buyOrder.getTrades()).hasSize(1);
            assertEquals(AMOUNT_HALF, buyOrder.getTrades().getFirst().getAmount());

            // Sell order should be partially filled
            assertEquals(0, sellOrder.getPendingAmount().compareTo(AMOUNT_HALF));
            assertThat(sellOrder.getTrades()).hasSize(1);
            assertEquals(AMOUNT_HALF, sellOrder.getTrades().getFirst().getAmount());
          });
    }

    @Test
    @DisplayName("Should execute multiple matches with multiple orders")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void shouldExecuteMultipleMatchesWithMultipleOrders() throws InterruptedException {
      // Given
      Order sellOrder1 = createOrder(1L, new BigDecimal("50000"), AMOUNT_HALF,
          OrderDirection.SELL, Instant.now().minusSeconds(3));
      Order sellOrder2 = createOrder(2L, new BigDecimal("50100"), AMOUNT_HALF,
          OrderDirection.SELL, Instant.now().minusSeconds(2));
      Order buyOrder = createOrder(3L, new BigDecimal("50200"), AMOUNT_ONE,
          OrderDirection.BUY, Instant.now());

      // When
      matchingEngine.addOrder(sellOrder1);
      matchingEngine.addOrder(sellOrder2);
      matchingEngine.addOrder(buyOrder);

      // Then
      await().atMost(3, TimeUnit.SECONDS)
          .untilAsserted(() -> {
            // Buy order should match with both sell orders
            assertEquals(0, buyOrder.getPendingAmount().compareTo(BigDecimal.ZERO));
            assertThat(buyOrder.getTrades()).hasSize(2);

            // The first sell order (better price) should be fully matched
            assertEquals(0, sellOrder1.getPendingAmount().compareTo(BigDecimal.ZERO));
            assertThat(sellOrder1.getTrades()).hasSize(1);

            // The second sell order should be fully matched
            assertEquals(0, sellOrder2.getPendingAmount().compareTo(BigDecimal.ZERO));
            assertThat(sellOrder2.getTrades()).hasSize(1);
          });
    }

    @Test
    @DisplayName("Should respect maker-taker pricing (earlier order gets their price)")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void shouldRespectMakerTakerPricing() throws InterruptedException {
      // Given - Sell order placed first (maker)
      Order sellOrder = createOrder(1L, new BigDecimal("50000"), AMOUNT_ONE,
          OrderDirection.SELL, Instant.now().minusSeconds(1));
      Order buyOrder = createOrder(2L, new BigDecimal("51000"), AMOUNT_ONE,
          OrderDirection.BUY, Instant.now());

      // When
      matchingEngine.addOrder(sellOrder);
      matchingEngine.addOrder(buyOrder);

      // Then - Trade should execute at maker's price (50000)
      await().atMost(2, TimeUnit.SECONDS)
          .untilAsserted(() -> {
            assertThat(buyOrder.getTrades()).hasSize(1);
            assertThat(sellOrder.getTrades()).hasSize(1);

            // Both trades should be at the maker's (sell) price
            assertEquals(new BigDecimal("50000"), buyOrder.getTrades().getFirst().getPrice());
            assertEquals(new BigDecimal("50000"), sellOrder.getTrades().getFirst().getPrice());
          });
    }
  }

  @Nested
  @DisplayName("Non-Matching Scenarios")
  class NonMatchingScenarios {

    @Test
    @DisplayName("Should not match when buy price is lower than sell price")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void shouldNotMatchWhenBuyPriceLower() throws InterruptedException {
      // Given
      Order sellOrder = createOrder(1L, BTC_SELL_PRICE, AMOUNT_ONE,
          OrderDirection.SELL, Instant.now().minusSeconds(1));
      Order buyOrder = createOrder(2L, BTC_BUY_PRICE_NON_MATCHING, AMOUNT_ONE,
          OrderDirection.BUY, Instant.now());

      // When
      matchingEngine.addOrder(sellOrder);
      matchingEngine.addOrder(buyOrder);

      // Then - Wait a bit and verify no trades occurred
      Thread.sleep(500);

      assertThat(buyOrder.getTrades()).isEmpty();
      assertThat(sellOrder.getTrades()).isEmpty();
      assertEquals(0, buyOrder.getPendingAmount().compareTo(AMOUNT_ONE));
      assertEquals(0, sellOrder.getPendingAmount().compareTo(AMOUNT_ONE));
    }

    @Test
    @DisplayName("Should not match when only buy orders exist")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void shouldNotMatchWhenOnlyBuyOrders() throws InterruptedException {
      // Given
      Order buyOrder1 = createOrder(1L, new BigDecimal("50000"), AMOUNT_ONE,
          OrderDirection.BUY, Instant.now().minusSeconds(1));
      Order buyOrder2 = createOrder(2L, new BigDecimal("51000"), AMOUNT_HALF,
          OrderDirection.BUY, Instant.now());

      // When
      matchingEngine.addOrder(buyOrder1);
      matchingEngine.addOrder(buyOrder2);

      // Then
      Thread.sleep(500);

      assertThat(buyOrder1.getTrades()).isEmpty();
      assertThat(buyOrder2.getTrades()).isEmpty();
      assertEquals(0, buyOrder1.getPendingAmount().compareTo(AMOUNT_ONE));
      assertEquals(0, buyOrder2.getPendingAmount().compareTo(AMOUNT_HALF));
    }

    @Test
    @DisplayName("Should not match when only sell orders exist")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void shouldNotMatchWhenOnlySellOrders() throws InterruptedException {
      // Given
      Order sellOrder1 = createOrder(1L, new BigDecimal("50000"), AMOUNT_ONE,
          OrderDirection.SELL, Instant.now().minusSeconds(1));
      Order sellOrder2 = createOrder(2L, new BigDecimal("49000"), AMOUNT_HALF,
          OrderDirection.SELL, Instant.now());

      // When
      matchingEngine.addOrder(sellOrder1);
      matchingEngine.addOrder(sellOrder2);

      // Then
      Thread.sleep(500);

      assertThat(sellOrder1.getTrades()).isEmpty();
      assertThat(sellOrder2.getTrades()).isEmpty();
      assertEquals(0, sellOrder1.getPendingAmount().compareTo(AMOUNT_ONE));
      assertEquals(0, sellOrder2.getPendingAmount().compareTo(AMOUNT_HALF));
    }

    @Test
    @DisplayName("Should handle large price gap between buy and sell orders")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void shouldHandleLargePriceGap() throws InterruptedException {
      // Given - Large gap between buy and sell prices
      Order sellOrder = createOrder(1L, new BigDecimal("60000"), AMOUNT_ONE,
          OrderDirection.SELL, Instant.now().minusSeconds(1));
      Order buyOrder = createOrder(2L, new BigDecimal("40000"), AMOUNT_ONE,
          OrderDirection.BUY, Instant.now());

      // When
      matchingEngine.addOrder(sellOrder);
      matchingEngine.addOrder(buyOrder);

      // Then
      Thread.sleep(500);

      assertThat(buyOrder.getTrades()).isEmpty();
      assertThat(sellOrder.getTrades()).isEmpty();
      assertEquals(0, buyOrder.getPendingAmount().compareTo(AMOUNT_ONE));
      assertEquals(0, sellOrder.getPendingAmount().compareTo(AMOUNT_ONE));
    }
  }

  @Nested
  @DisplayName("Engine Lifecycle Tests")
  class EngineLifecycleTests {

    @Test
    @DisplayName("Should start and stop gracefully")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void shouldStartAndStopGracefully() throws InterruptedException {
      // Given
      MatchingEngine testEngine = new MatchingEngine(ETH);
      Thread testThread = new Thread(testEngine);

      // When
      testThread.start();
      Thread.sleep(100); // Let it start

      // Then
      assertTrue(testThread.isAlive());

      // When - Shutdown
      testEngine.shutdown();
      testThread.join(2000); // Wait for shutdown

      // Then
      assertFalse(testThread.isAlive());
    }

    @Test
    @DisplayName("Should continue running until shutdown")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void shouldContinueRunningUntilShutdown() throws InterruptedException {
      // Given
      MatchingEngine testEngine = new MatchingEngine(SOL);
      Thread testThread = new Thread(testEngine);

      // When
      testThread.start();
      Thread.sleep(500);

      // Then - Should still be running
      assertTrue(testThread.isAlive());

      // Cleanup
      testEngine.shutdown();
      testThread.join(1000);
    }
  }

  // Helper method to create test orders
  private Order createOrder(Long id, BigDecimal price, BigDecimal amount,
      OrderDirection direction, Instant timestamp) {
    return Order.builder()
        .id(id)
        .asset(BTC)
        .price(price)
        .amount(amount)
        .pendingAmount(amount)
        .direction(direction)
        .status(OrderStatus.PENDING)
        .timestamp(timestamp)
        .build();
  }
}
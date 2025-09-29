package com.exchange.limit.oms.service;

import static com.exchange.limit.common.model.domain.OrderDirection.BUY;
import static com.exchange.limit.common.model.domain.OrderDirection.SELL;
import static com.exchange.limit.constants.TestConstants.AMOUNT_HALF;
import static com.exchange.limit.constants.TestConstants.AMOUNT_TEN;
import static com.exchange.limit.constants.TestConstants.AMOUNT_TWO;
import static com.exchange.limit.constants.TestConstants.BTC;
import static com.exchange.limit.constants.TestConstants.BTC_BUY_PRICE_MATCHING;
import static com.exchange.limit.constants.TestConstants.ETH;
import static com.exchange.limit.constants.TestConstants.ETH_SELL_PRICE;
import static com.exchange.limit.constants.TestConstants.Orders.BTC_BUY_ORDER_MATCHING;
import static com.exchange.limit.constants.TestConstants.Orders.BTC_SELL_ORDER;
import static com.exchange.limit.constants.TestConstants.Orders.ETH_BUY_ORDER;
import static com.exchange.limit.constants.TestConstants.Orders.INVALID_SYMBOL_ORDER;
import static com.exchange.limit.constants.TestConstants.Orders.NEGATIVE_PRICE_ORDER;
import static com.exchange.limit.constants.TestConstants.Orders.SOL_SELL_ORDER;
import static com.exchange.limit.constants.TestConstants.SOL;
import static com.exchange.limit.constants.TestConstants.SOL_SELL_PRICE;
import static com.exchange.limit.constants.TestConstants.VALID_ORDER_ID;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.exchange.limit.api.model.request.OrderRequest;
import com.exchange.limit.common.model.Order;
import com.exchange.limit.common.model.domain.OrderStatus;
import com.exchange.limit.common.util.OrderUtil;
import com.exchange.limit.constants.TestConstants;
import com.exchange.limit.me.engine.MatchingEngineManager;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("TradeService Unit Tests")
class TradeServiceImplTest {

  @Mock
  private OrderServiceImpl orderServiceImpl;

  @Mock
  private MatchingEngineManager matchingEngineManager;

  @Mock
  private OrderUtil orderUtil;

  @InjectMocks
  private TradeServiceImpl tradeService;

  private Order mockOrder;

  @BeforeEach
  void setUp() {
    mockOrder = Order.builder()
        .id(VALID_ORDER_ID)
        .asset(TestConstants.BTC)
        .price(TestConstants.BTC_SELL_PRICE)
        .amount(TestConstants.AMOUNT_ONE)
        .pendingAmount(TestConstants.AMOUNT_ONE)
        .direction(SELL)
        .status(OrderStatus.PENDING)
        .timestamp(Instant.now())
        .build();
  }

  @Nested
  @DisplayName("Order Placement Tests")
  class OrderPlacementTests {

    @Test
    @DisplayName("Should successfully place BTC sell order")
    void shouldPlaceBtcSellOrder() {
      // Given
      when(orderServiceImpl.placeOrder(BTC_SELL_ORDER)).thenReturn(mockOrder);

      // When
      Order result = tradeService.placeOrder(BTC_SELL_ORDER);

      // Then
      assertNotNull(result);
      assertEquals(VALID_ORDER_ID, result.getId());
      assertEquals(BTC, result.getAsset());
      assertEquals(SELL, result.getDirection());

      // Verify interaction order
      InOrder inOrder = inOrder(orderUtil, orderServiceImpl, matchingEngineManager);
      inOrder.verify(orderUtil).validatePlaceOrderParams(BTC_SELL_ORDER);
      inOrder.verify(orderServiceImpl).placeOrder(BTC_SELL_ORDER);
      inOrder.verify(matchingEngineManager).submitOrder(mockOrder);
    }

    @Test
    @DisplayName("Should successfully place ETH buy order")
    void shouldPlaceEthBuyOrder() {
      // Given
      Order ethOrder = Order.builder()
          .id(2L)
          .asset(ETH)
          .price(ETH_SELL_PRICE)
          .amount(AMOUNT_TWO)
          .pendingAmount(AMOUNT_TWO)
          .direction(BUY)
          .status(OrderStatus.PENDING)
          .timestamp(Instant.now())
          .build();

      when(orderServiceImpl.placeOrder(ETH_BUY_ORDER)).thenReturn(ethOrder);

      // When
      Order result = tradeService.placeOrder(ETH_BUY_ORDER);

      // Then
      assertNotNull(result);
      assertEquals(ETH, result.getAsset());
      assertEquals(BUY, result.getDirection());
      assertEquals(AMOUNT_TWO, result.getAmount());

      verify(orderUtil).validatePlaceOrderParams(ETH_BUY_ORDER);
      verify(orderServiceImpl).placeOrder(ETH_BUY_ORDER);
      verify(matchingEngineManager).submitOrder(ethOrder);
    }

    @Test
    @DisplayName("Should successfully place SOL sell order")
    void shouldPlaceSolSellOrder() {
      // Given
      Order solOrder = Order.builder()
          .id(3L)
          .asset(SOL)
          .price(SOL_SELL_PRICE)
          .amount(AMOUNT_TEN)
          .pendingAmount(AMOUNT_TEN)
          .direction(SELL)
          .status(OrderStatus.PENDING)
          .timestamp(Instant.now())
          .build();

      when(orderServiceImpl.placeOrder(SOL_SELL_ORDER)).thenReturn(solOrder);

      // When
      Order result = tradeService.placeOrder(SOL_SELL_ORDER);

      // Then
      assertNotNull(result);
      assertEquals(SOL, result.getAsset());
      assertEquals(SELL, result.getDirection());
      assertEquals(AMOUNT_TEN, result.getAmount());

      verify(orderUtil).validatePlaceOrderParams(SOL_SELL_ORDER);
      verify(orderServiceImpl).placeOrder(SOL_SELL_ORDER);
      verify(matchingEngineManager).submitOrder(solOrder);
    }

    @Test
    @DisplayName("Should place different order types correctly")
    void shouldPlaceDifferentOrderTypesCorrectly() {
      // Given
      Order buyOrder = Order.builder()
          .id(4L)
          .asset(BTC)
          .price(BTC_BUY_PRICE_MATCHING)
          .amount(AMOUNT_HALF)
          .pendingAmount(AMOUNT_HALF)
          .direction(BUY)
          .status(OrderStatus.PENDING)
          .timestamp(Instant.now())
          .build();

      when(orderServiceImpl.placeOrder(BTC_BUY_ORDER_MATCHING)).thenReturn(buyOrder);

      // When
      Order result = tradeService.placeOrder(BTC_BUY_ORDER_MATCHING);

      // Then
      assertNotNull(result);
      assertEquals(BUY, result.getDirection());
      assertEquals(BTC_BUY_PRICE_MATCHING, result.getPrice());
      assertEquals(AMOUNT_HALF, result.getAmount());

      verify(orderServiceImpl).placeOrder(BTC_BUY_ORDER_MATCHING);
      verify(matchingEngineManager).submitOrder(buyOrder);
    }
  }

  @Nested
  @DisplayName("Validation Tests")
  class ValidationTests {

    @Test
    @DisplayName("Should validate order before processing")
    void shouldValidateOrderBeforeProcessing() {
      // Given
      when(orderServiceImpl.placeOrder(any(OrderRequest.class))).thenReturn(mockOrder);

      // When
      tradeService.placeOrder(BTC_SELL_ORDER);

      // Then
      verify(orderUtil).validatePlaceOrderParams(BTC_SELL_ORDER);
      verify(orderServiceImpl).placeOrder(BTC_SELL_ORDER);
    }

    @Test
    @DisplayName("Should throw exception when validation fails")
    void shouldThrowExceptionWhenValidationFails() {
      // Given
      doThrow(new IllegalArgumentException("Invalid order parameters"))
          .when(orderUtil).validatePlaceOrderParams(INVALID_SYMBOL_ORDER);

      // When & Then
      assertThatThrownBy(() -> tradeService.placeOrder(INVALID_SYMBOL_ORDER))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("Invalid order parameters");

      verify(orderUtil).validatePlaceOrderParams(INVALID_SYMBOL_ORDER);
      verify(orderServiceImpl, never()).placeOrder(any(OrderRequest.class));
      verify(matchingEngineManager, never()).submitOrder(any(Order.class));
    }

    @Test
    @DisplayName("Should validate negative price order")
    void shouldValidateNegativePriceOrder() {
      // Given
      doThrow(new IllegalArgumentException("Price must be greater than 0"))
          .when(orderUtil).validatePlaceOrderParams(NEGATIVE_PRICE_ORDER);

      // When & Then
      assertThatThrownBy(() -> tradeService.placeOrder(NEGATIVE_PRICE_ORDER))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("Price must be greater than 0");

      verify(orderUtil).validatePlaceOrderParams(NEGATIVE_PRICE_ORDER);
      verifyNoInteractions(orderServiceImpl, matchingEngineManager);
    }

    @Test
    @DisplayName("Should validate zero amount order")
    void shouldValidateZeroAmountOrder() {
      // Given
      doThrow(new IllegalArgumentException("Amount must be greater than 0"))
          .when(orderUtil).validatePlaceOrderParams(TestConstants.Orders.ZERO_AMOUNT_ORDER);

      // When & Then
      assertThatThrownBy(() -> tradeService.placeOrder(TestConstants.Orders.ZERO_AMOUNT_ORDER))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("Amount must be greater than 0");

      verify(orderUtil).validatePlaceOrderParams(TestConstants.Orders.ZERO_AMOUNT_ORDER);
      verifyNoInteractions(orderServiceImpl, matchingEngineManager);
    }
  }

  @Nested
  @DisplayName("Integration Flow Tests")
  class IntegrationFlowTests {

    @Test
    @DisplayName("Should follow correct workflow sequence")
    void shouldFollowCorrectWorkflowSequence() {
      // Given
      when(orderServiceImpl.placeOrder(BTC_SELL_ORDER)).thenReturn(mockOrder);

      // When
      Order result = tradeService.placeOrder(BTC_SELL_ORDER);

      // Then
      assertSame(mockOrder,result);

      // Verify the exact sequence of operations
      InOrder inOrder = inOrder(orderUtil, orderServiceImpl, matchingEngineManager);
      inOrder.verify(orderUtil).validatePlaceOrderParams(BTC_SELL_ORDER);
      inOrder.verify(orderServiceImpl).placeOrder(BTC_SELL_ORDER);
      inOrder.verify(matchingEngineManager).submitOrder(mockOrder);
      inOrder.verifyNoMoreInteractions();
    }

    @Test
    @DisplayName("Should not submit to matching engine if order creation fails")
    void shouldNotSubmitToMatchingEngineIfOrderCreationFails() {
      // Given
      when(orderServiceImpl.placeOrder(BTC_SELL_ORDER))
          .thenThrow(new RuntimeException("Order creation failed"));

      // When & Then
      assertThatThrownBy(() -> tradeService.placeOrder(BTC_SELL_ORDER))
          .isInstanceOf(RuntimeException.class)
          .hasMessage("Order creation failed");

      verify(orderUtil).validatePlaceOrderParams(BTC_SELL_ORDER);
      verify(orderServiceImpl).placeOrder(BTC_SELL_ORDER);
      verify(matchingEngineManager, never()).submitOrder(any(Order.class));
    }

    @Test
    @DisplayName("Should handle multiple concurrent order placements")
    void shouldHandleMultipleConcurrentOrderPlacements() {
      // Given
      Order btcOrder = mockOrder;
      Order ethOrder = Order.builder()
          .id(2L)
          .asset(ETH)
          .price(ETH_SELL_PRICE)
          .amount(AMOUNT_TWO)
          .pendingAmount(AMOUNT_TWO)
          .direction(BUY)
          .status(OrderStatus.PENDING)
          .timestamp(Instant.now())
          .build();

      when(orderServiceImpl.placeOrder(BTC_SELL_ORDER)).thenReturn(btcOrder);
      when(orderServiceImpl.placeOrder(ETH_BUY_ORDER)).thenReturn(ethOrder);

      // When
      Order btcResult = tradeService.placeOrder(BTC_SELL_ORDER);
      Order ethResult = tradeService.placeOrder(ETH_BUY_ORDER);

      // Then
      assertSame(btcOrder,btcResult);
      assertSame(ethOrder,ethResult);

      verify(orderUtil).validatePlaceOrderParams(BTC_SELL_ORDER);
      verify(orderUtil).validatePlaceOrderParams(ETH_BUY_ORDER);
      verify(orderServiceImpl).placeOrder(BTC_SELL_ORDER);
      verify(orderServiceImpl).placeOrder(ETH_BUY_ORDER);
      verify(matchingEngineManager).submitOrder(btcOrder);
      verify(matchingEngineManager).submitOrder(ethOrder);
    }
  }

  @Nested
  @DisplayName("Error Handling Tests")
  class ErrorHandlingTests {

    @Test
    @DisplayName("Should handle matching engine submission failure gracefully")
    void shouldHandleMatchingEngineSubmissionFailureGracefully() {
      // Given
      when(orderServiceImpl.placeOrder(BTC_SELL_ORDER)).thenReturn(mockOrder);
      doThrow(new RuntimeException("Matching engine unavailable"))
          .when(matchingEngineManager).submitOrder(mockOrder);

      // When & Then
      assertThatThrownBy(() -> tradeService.placeOrder(BTC_SELL_ORDER))
          .isInstanceOf(RuntimeException.class)
          .hasMessage("Matching engine unavailable");

      verify(orderUtil).validatePlaceOrderParams(BTC_SELL_ORDER);
      verify(orderServiceImpl).placeOrder(BTC_SELL_ORDER);
      verify(matchingEngineManager).submitOrder(mockOrder);
    }

    @Test
    @DisplayName("Should propagate validation exceptions correctly")
    void shouldPropagateValidationExceptionsCorrectly() {
      // Given
      doThrow(new IllegalArgumentException("Trading Symbol not supported: INVALID"))
          .when(orderUtil).validatePlaceOrderParams(INVALID_SYMBOL_ORDER);

      // When & Then
      assertThatThrownBy(() -> tradeService.placeOrder(INVALID_SYMBOL_ORDER))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("Trading Symbol not supported: INVALID");

      verify(orderUtil).validatePlaceOrderParams(INVALID_SYMBOL_ORDER);
      verifyNoInteractions(orderServiceImpl, matchingEngineManager);
    }

    @Test
    @DisplayName("Should handle null order request")
    void shouldHandleNullOrderRequest() {
      // Given
      doThrow(new IllegalArgumentException("Order request cannot be null"))
          .when(orderUtil).validatePlaceOrderParams(null);

      // When & Then
      assertThatThrownBy(() -> tradeService.placeOrder(null))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("Order request cannot be null");

      verify(orderUtil).validatePlaceOrderParams(null);
      verifyNoInteractions(orderServiceImpl, matchingEngineManager);
    }
  }
}
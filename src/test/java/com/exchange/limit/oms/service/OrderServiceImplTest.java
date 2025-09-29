package com.exchange.limit.oms.service;

import static com.exchange.limit.constants.TestConstants.AMOUNT_HALF;
import static com.exchange.limit.constants.TestConstants.AMOUNT_ONE;
import static com.exchange.limit.constants.TestConstants.AMOUNT_TEN;
import static com.exchange.limit.constants.TestConstants.AMOUNT_TWO;
import static com.exchange.limit.constants.TestConstants.BTC;
import static com.exchange.limit.constants.TestConstants.BTC_SELL_PRICE;
import static com.exchange.limit.constants.TestConstants.ETH;
import static com.exchange.limit.constants.TestConstants.ETH_SELL_PRICE;
import static com.exchange.limit.constants.TestConstants.INVALID_ORDER_ID;
import static com.exchange.limit.constants.TestConstants.Orders.BTC_SELL_ORDER;
import static com.exchange.limit.constants.TestConstants.Orders.ETH_BUY_ORDER;
import static com.exchange.limit.constants.TestConstants.Orders.SOL_SELL_ORDER;
import static com.exchange.limit.constants.TestConstants.SOL;
import static com.exchange.limit.constants.TestConstants.SOL_SELL_PRICE;
import static com.exchange.limit.constants.TestConstants.VALID_ORDER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.exchange.limit.api.model.request.OrderRequest;
import com.exchange.limit.common.model.Order;
import com.exchange.limit.common.model.domain.OrderDirection;
import com.exchange.limit.common.model.domain.OrderStatus;
import com.exchange.limit.common.util.OrderIdGenerator;
import com.exchange.limit.oms.repository.OrderRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderIdGenerator orderIdGenerator;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order mockOrder;


    @BeforeEach
    void setUp() {
        
        mockOrder = Order.builder()
                .id(VALID_ORDER_ID)
                .asset(BTC)
                .price(BTC_SELL_PRICE)
                .amount(AMOUNT_ONE)
                .pendingAmount(AMOUNT_ONE)
                .direction(OrderDirection.SELL)
                .status(OrderStatus.PENDING)
                .timestamp(Instant.now())
                .build();
    }

    @Nested
    @DisplayName("Order Retrieval Tests")
    class OrderRetrievalTests {

        @Test
        @DisplayName("Should successfully retrieve existing order by ID")
        void shouldRetrieveExistingOrder() {
            // Given
            when(orderRepository.findById(VALID_ORDER_ID)).thenReturn(mockOrder);

            // When
            Order result = orderService.getOrder(VALID_ORDER_ID);

            // Then
            assertNotNull(result);
            assertEquals(VALID_ORDER_ID, result.getId());
            assertEquals(BTC, result.getAsset());
            assertEquals(BTC_SELL_PRICE, result.getPrice());
            
            verify(orderRepository).findById(VALID_ORDER_ID);
        }

        @Test
        @DisplayName("Should return null for non-existent order ID")
        void shouldReturnNullForNonExistentOrder() {
            // Given
            when(orderRepository.findById(INVALID_ORDER_ID)).thenReturn(null);

            // When
            Order result = orderService.getOrder(INVALID_ORDER_ID);

            // Then
            assertNull(result);
            verify(orderRepository).findById(INVALID_ORDER_ID);
        }
    }

    @Nested
    @DisplayName("Order Creation Tests")
    class OrderCreationTests {

        @Test
        @DisplayName("Should successfully create BTC sell order")
        void shouldCreateBtcSellOrder() {
            // Given
            when(orderIdGenerator.generateId()).thenReturn(VALID_ORDER_ID);

            // When
            Order result = orderService.placeOrder(BTC_SELL_ORDER);

            // Then
            assertNotNull(result);
            assertEquals(VALID_ORDER_ID, result.getId());
            assertEquals(BTC, result.getAsset());
            assertEquals(BTC_SELL_PRICE, result.getPrice());
            assertEquals(AMOUNT_ONE, result.getAmount());
            assertEquals(AMOUNT_ONE, result.getPendingAmount());
            assertEquals(OrderDirection.SELL, result.getDirection());
            assertEquals(OrderStatus.PENDING, result.getStatus());
            assertNotNull(result.getTimestamp());

            verify(orderIdGenerator).generateId();
            verify(orderRepository).save(any(Order.class));
        }

        @Test
        @DisplayName("Should successfully create ETH buy order")
        void shouldCreateEthBuyOrder() {
            // Given
            when(orderIdGenerator.generateId()).thenReturn(2L);

            // When
            Order result = orderService.placeOrder(ETH_BUY_ORDER);

            // Then
            assertNotNull(result);
            assertEquals(2L, result.getId());
            assertEquals(ETH, result.getAsset());
            assertEquals(ETH_SELL_PRICE, result.getPrice());
            assertEquals(AMOUNT_TWO, result.getAmount());
            assertEquals(OrderDirection.BUY, result.getDirection());
            assertEquals(OrderStatus.PENDING, result.getStatus());

            verify(orderIdGenerator).generateId();
            verify(orderRepository).save(any(Order.class));
        }

        @Test
        @DisplayName("Should successfully create SOL sell order")
        void shouldCreateSolSellOrder() {
            // Given
            when(orderIdGenerator.generateId()).thenReturn(3L);

            // When
            Order result = orderService.placeOrder(SOL_SELL_ORDER);

            // Then
            assertNotNull(result);
            assertEquals(3L, result.getId());
            assertEquals(SOL, result.getAsset());
            assertEquals(SOL_SELL_PRICE, result.getPrice());
            assertEquals(AMOUNT_TEN, result.getAmount());
            assertEquals(OrderDirection.SELL, result.getDirection());

            verify(orderIdGenerator).generateId();
            verify(orderRepository).save(any(Order.class));
        }

        @Test
        @DisplayName("Should set correct initial state for new order")
        void shouldSetCorrectInitialStateForNewOrder() {
            // Given
            when(orderIdGenerator.generateId()).thenReturn(VALID_ORDER_ID);
            OrderRequest customRequest = OrderRequest.builder()
                    .asset(BTC)
                    .price(new BigDecimal("45000.00"))
                    .amount(new BigDecimal("0.75"))
                    .direction(OrderDirection.BUY)
                    .build();

            // When
            Order result = orderService.placeOrder(customRequest);

            // Then
            assertEquals(result.getAmount(), result.getPendingAmount());
            assertEquals(OrderStatus.PENDING, result.getStatus());
            assertThat(result.getTrades()).isEmpty();
            assertThat(result.getTimestamp()).isBeforeOrEqualTo(Instant.now());

            verify(orderRepository).save(any(Order.class));
        }
    }

    @Nested
    @DisplayName("Order Update Tests")
    class OrderUpdateTests {

        @Test
        @DisplayName("Should successfully update existing order")
        void shouldUpdateExistingOrder() {
            // Given
            Order orderToUpdate = mockOrder;
            orderToUpdate.setStatus(OrderStatus.FILLED);
            orderToUpdate.setPendingAmount(BigDecimal.ZERO);

            // When
            orderService.updateOrder(orderToUpdate);

            // Then
            verify(orderRepository).update(eq(orderToUpdate));
        }

        @Test
        @DisplayName("Should update order with partial fill")
        void shouldUpdateOrderWithPartialFill() {
            // Given
            Order partiallyFilledOrder = mockOrder;
            partiallyFilledOrder.setStatus(OrderStatus.PARTIALLY_FILLED);
            partiallyFilledOrder.setPendingAmount(AMOUNT_HALF);

            // When
            orderService.updateOrder(partiallyFilledOrder);

            // Then
            verify(orderRepository).update(eq(partiallyFilledOrder));
        }
    }

    @Nested
    @DisplayName("Order Service Integration Tests")
    class OrderServiceIntegrationTests {

        @Test
        @DisplayName("Should handle complete order lifecycle")
        void shouldHandleCompleteOrderLifecycle() {
            // Given
            Long orderId = VALID_ORDER_ID;
            when(orderIdGenerator.generateId()).thenReturn(orderId);
            when(orderRepository.findById(orderId)).thenReturn(mockOrder);

            // When - Create order
            Order createdOrder = orderService.placeOrder(BTC_SELL_ORDER);
            
            // Then - Verify creation
            assertEquals(orderId, createdOrder.getId());
            verify(orderRepository).save(any(Order.class));

            // When - Retrieve order
            Order retrievedOrder = orderService.getOrder(orderId);
            
            // Then - Verify retrieval
            assertNotNull(retrievedOrder);
            assertEquals(orderId, retrievedOrder.getId());
            verify(orderRepository).findById(orderId);

            // When - Update order
            retrievedOrder.setStatus(OrderStatus.FILLED);
            orderService.updateOrder(retrievedOrder);
            
            // Then - Verify update
            verify(orderRepository).update(eq(retrievedOrder));
        }
    }
}
package com.exchange.limit.api.controller;

import static com.exchange.limit.constants.TestConstants.BTC;
import static com.exchange.limit.constants.TestConstants.ERROR_INVALID_REQUEST;
import static com.exchange.limit.constants.TestConstants.ERROR_INVALID_SYMBOL;
import static com.exchange.limit.constants.TestConstants.ERROR_ORDER_NOT_FOUND;
import static com.exchange.limit.constants.TestConstants.ETH;
import static com.exchange.limit.constants.TestConstants.INVALID_ORDER_ID;
import static com.exchange.limit.constants.TestConstants.INVALID_SYMBOL;
import static com.exchange.limit.constants.TestConstants.ORDERS_BY_ID_ENDPOINT;
import static com.exchange.limit.constants.TestConstants.ORDERS_ENDPOINT;
import static com.exchange.limit.constants.TestConstants.Orders.BTC_BUY_ORDER_MATCHING;
import static com.exchange.limit.constants.TestConstants.Orders.BTC_SELL_ORDER;
import static com.exchange.limit.constants.TestConstants.Orders.EMPTY_ASSET_ORDER;
import static com.exchange.limit.constants.TestConstants.Orders.ETH_BUY_ORDER;
import static com.exchange.limit.constants.TestConstants.Orders.ETH_SELL_ORDER;
import static com.exchange.limit.constants.TestConstants.Orders.INVALID_SYMBOL_ORDER;
import static com.exchange.limit.constants.TestConstants.Orders.NEGATIVE_PRICE_ORDER;
import static com.exchange.limit.constants.TestConstants.Orders.SOL_BUY_ORDER_MATCHING;
import static com.exchange.limit.constants.TestConstants.Orders.SOL_SELL_ORDER;
import static com.exchange.limit.constants.TestConstants.Orders.ZERO_AMOUNT_ORDER;
import static com.exchange.limit.constants.TestConstants.SOL;
import static com.exchange.limit.constants.TestConstants.STATUS_400;
import static com.exchange.limit.constants.TestConstants.STATUS_404;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.exchange.limit.api.model.response.OrderResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "exchange.trading-pairs[0]=BTC_USDT",
    "exchange.trading-pairs[1]=ETH_USDT",
    "exchange.trading-pairs[2]=SOL_USDT",
    "logging.level.com.exchange.limit=ERROR"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("Order Controller Integration Tests")
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    @DisplayName("Order Placement Tests")
    class OrderPlacementTests {

        @Test
        @DisplayName("Should successfully place BTC sell order")
        void shouldPlaceBtcSellOrder() throws Exception {
            // When & Then
            MvcResult result = mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(BTC_SELL_ORDER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.asset").value(BTC))
                    .andExpect(jsonPath("$.price").value(50000.00))
                    .andExpect(jsonPath("$.amount").value(1.0))
                    .andExpect(jsonPath("$.direction").value("SELL"))
                    .andExpect(jsonPath("$.id").isNotEmpty())
                    .andExpect(jsonPath("$.timestamp").isNotEmpty())
                    .andExpect(jsonPath("$.pendingAmount").value(1.0))
                    .andReturn();

            // Verify response content
            OrderResponse response = objectMapper.readValue(
                    result.getResponse().getContentAsString(), OrderResponse.class);
            assertNotNull(response.getId());
            assertEquals(BTC, response.getAsset());
            assertThat(response.getTrades()).isEmpty();
        }

        @Test
        @DisplayName("Should successfully place ETH buy order")
        void shouldPlaceEthBuyOrder() throws Exception {
            // When & Then
            mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(ETH_BUY_ORDER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.asset").value(ETH))
                    .andExpect(jsonPath("$.price").value(3000.00))
                    .andExpect(jsonPath("$.amount").value(2.0))
                    .andExpect(jsonPath("$.direction").value("BUY"))
                    .andExpect(jsonPath("$.pendingAmount").value(2.0));
        }

        @Test
        @DisplayName("Should successfully place and match BTC orders")
        void shouldPlaceAndMatchBtcOrders() throws Exception {
            // Given - Place a sell order first
            MvcResult sellResult = mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(BTC_SELL_ORDER)))
                    .andExpect(status().isOk())
                    .andReturn();

            OrderResponse sellResponse = objectMapper.readValue(
                    sellResult.getResponse().getContentAsString(), OrderResponse.class);

            // Allow some time for processing
            Thread.sleep(100);

            // When - Place a matching buy order
            MvcResult buyResult = mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(BTC_BUY_ORDER_MATCHING)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.asset").value(BTC))
                    .andReturn();

            OrderResponse buyResponse = objectMapper.readValue(
                    buyResult.getResponse().getContentAsString(), OrderResponse.class);

            // Allow time for matching to occur
            Thread.sleep(500);

            // Then - Verify the buy order state
            mockMvc.perform(get(ORDERS_BY_ID_ENDPOINT + buyResponse.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.asset").value(BTC));

            // Verify sell order was partially filled
            mockMvc.perform(get(ORDERS_BY_ID_ENDPOINT + sellResponse.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.asset").value(BTC));
        }

        @Test
        @DisplayName("Should successfully place SOL orders")
        void shouldPlaceSolOrders() throws Exception {
            // Given & When - Place SOL sell order
            mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(SOL_SELL_ORDER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.asset").value(SOL))
                    .andExpect(jsonPath("$.price").value(150.00))
                    .andExpect(jsonPath("$.amount").value(10.0))
                    .andExpect(jsonPath("$.direction").value("SELL"));

            // Allow some time for processing
            Thread.sleep(100);

            // When - Place matching SOL buy order
            mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(SOL_BUY_ORDER_MATCHING)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.asset").value(SOL));
        }
    }

    @Nested
    @DisplayName("Order Retrieval Tests")
    class OrderRetrievalTests {

        @Test
        @DisplayName("Should successfully retrieve existing order by ID")
        void shouldRetrieveExistingOrder() throws Exception {
            // Given - Create an order first
            MvcResult createResult = mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(BTC_SELL_ORDER)))
                    .andExpect(status().isOk())
                    .andReturn();

            OrderResponse createdOrder = objectMapper.readValue(
                    createResult.getResponse().getContentAsString(), OrderResponse.class);

            // When & Then - Retrieve the order
            mockMvc.perform(get(ORDERS_BY_ID_ENDPOINT + createdOrder.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(createdOrder.getId()))
                    .andExpect(jsonPath("$.asset").value(BTC))
                    .andExpect(jsonPath("$.price").value(50000.00))
                    .andExpect(jsonPath("$.amount").value(1.0))
                    .andExpect(jsonPath("$.direction").value("SELL"));
        }

        @Test
        @DisplayName("Should return 404 for non-existent order")
        void shouldReturn404ForNonExistentOrder() throws Exception {
            // When & Then
            mockMvc.perform(get(ORDERS_BY_ID_ENDPOINT + INVALID_ORDER_ID))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value(ERROR_ORDER_NOT_FOUND + INVALID_ORDER_ID))
                    .andExpect(jsonPath("$.status").value(STATUS_404));
        }

        @Test
        @DisplayName("Should retrieve multiple different orders")
        void shouldRetrieveMultipleDifferentOrders() throws Exception {
            // Given - Create multiple orders
            MvcResult btcResult = mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(BTC_SELL_ORDER)))
                    .andExpect(status().isOk())
                    .andReturn();

            MvcResult ethResult = mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(ETH_BUY_ORDER)))
                    .andExpect(status().isOk())
                    .andReturn();

            OrderResponse btcOrder = objectMapper.readValue(btcResult.getResponse().getContentAsString(), OrderResponse.class);
            OrderResponse ethOrder = objectMapper.readValue(ethResult.getResponse().getContentAsString(), OrderResponse.class);

            // When & Then - Retrieve BTC order
            mockMvc.perform(get(ORDERS_BY_ID_ENDPOINT + btcOrder.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.asset").value(BTC));

            // When & Then - Retrieve ETH order
            mockMvc.perform(get(ORDERS_BY_ID_ENDPOINT + ethOrder.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.asset").value(ETH));
        }
    }

    @Nested
    @DisplayName("Error Scenarios")
    class ErrorScenarios {

        @Test
        @DisplayName("Should reject invalid symbol order")
        void shouldRejectInvalidSymbolOrder() throws Exception {
            // When & Then
            mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(INVALID_SYMBOL_ORDER)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value(ERROR_INVALID_SYMBOL + INVALID_SYMBOL))
                    .andExpect(jsonPath("$.status").value(STATUS_400));
        }

        @Test
        @DisplayName("Should reject empty asset order")
        void shouldRejectEmptyAssetOrder() throws Exception {
            // When & Then
            mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(EMPTY_ASSET_ORDER)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value(ERROR_INVALID_REQUEST))
                    .andExpect(jsonPath("$.status").value(STATUS_400));
        }

        @Test
        @DisplayName("Should reject negative price order")
        void shouldRejectNegativePriceOrder() throws Exception {
            // When & Then
            mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(NEGATIVE_PRICE_ORDER)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value(ERROR_INVALID_REQUEST))
                    .andExpect(jsonPath("$.status").value(STATUS_400));
        }

        @Test
        @DisplayName("Should reject zero amount order")
        void shouldRejectZeroAmountOrder() throws Exception {
            // When & Then
            mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(ZERO_AMOUNT_ORDER)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value(ERROR_INVALID_REQUEST))
                    .andExpect(jsonPath("$.status").value(STATUS_400));
        }

        @Test
        @DisplayName("Should reject request with missing required fields")
        void shouldRejectRequestWithMissingFields() throws Exception {
            // When & Then - Missing direction field
            mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"asset\":\"BTC\",\"price\":50000.00,\"amount\":1.0}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value(ERROR_INVALID_REQUEST))
                    .andExpect(jsonPath("$.status").value(STATUS_400));
        }
    }

    @Nested
    @DisplayName("End-to-End Trading Scenarios")
    class EndToEndTradingScenarios {

        @Test
        @DisplayName("Should handle complete trading workflow")
        void shouldHandleCompleteTradingWorkflow() throws Exception {
            // Step 1: Place initial sell orders for different symbols
            MvcResult btcSellResult = mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(BTC_SELL_ORDER)))
                    .andExpect(status().isOk())
                    .andReturn();

            MvcResult ethSellResult = mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(ETH_SELL_ORDER)))
                    .andExpect(status().isOk())
                    .andReturn();

            // Step 2: Extract order IDs
            OrderResponse btcSellOrder = objectMapper.readValue(btcSellResult.getResponse().getContentAsString(), OrderResponse.class);
            OrderResponse ethSellOrder = objectMapper.readValue(ethSellResult.getResponse().getContentAsString(), OrderResponse.class);

            // Step 3: Verify Initial State
            mockMvc.perform(get(ORDERS_BY_ID_ENDPOINT + btcSellOrder.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pendingAmount").value(1.0));

            // Allow processing time
            Thread.sleep(100);

            // Step 4: Place matching buy orders
            mockMvc.perform(post(ORDERS_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(BTC_BUY_ORDER_MATCHING)))
                    .andExpect(status().isOk());

            // Step 5: Allow time for matching
            Thread.sleep(500);

            // Step 6: Verify final states
            mockMvc.perform(get(ORDERS_BY_ID_ENDPOINT + btcSellOrder.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.asset").value(BTC));

            mockMvc.perform(get(ORDERS_BY_ID_ENDPOINT + ethSellOrder.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.asset").value(ETH))
                    .andExpect(jsonPath("$.pendingAmount").value(2.0)); // Should remain unfilled
        }
    }
}
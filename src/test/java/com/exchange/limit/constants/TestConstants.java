package com.exchange.limit.constants;

import com.exchange.limit.api.model.request.OrderRequest;
import com.exchange.limit.common.model.domain.OrderDirection;

import java.math.BigDecimal;

/**
 * Test constants for maintaining consistent test data across all test classes
 */
public final class TestConstants {

    // Trading Symbols
    public static final String BTC = "BTC";
    public static final String ETH = "ETH";
    public static final String SOL = "SOL";
    public static final String INVALID_SYMBOL = "INVALID";

    // Trading Pairs
    public static final String BTC_USDT = "BTC_USDT";
    public static final String ETH_USDT = "ETH_USDT";
    public static final String SOL_USDT = "SOL_USDT";

    // Price Constants
    public static final BigDecimal BTC_SELL_PRICE = new BigDecimal("50000.00");
    public static final BigDecimal BTC_BUY_PRICE_MATCHING = new BigDecimal("51000.00");
    public static final BigDecimal BTC_BUY_PRICE_NON_MATCHING = new BigDecimal("49000.00");
    
    public static final BigDecimal ETH_SELL_PRICE = new BigDecimal("3000.00");
    
    public static final BigDecimal SOL_SELL_PRICE = new BigDecimal("150.00");
    public static final BigDecimal SOL_BUY_PRICE_MATCHING = new BigDecimal("155.00");

    // Amount Constants
    public static final BigDecimal AMOUNT_ONE = new BigDecimal("1.0");
    public static final BigDecimal AMOUNT_TWO = new BigDecimal("2.0");
    public static final BigDecimal AMOUNT_HALF = new BigDecimal("0.5");
    public static final BigDecimal AMOUNT_FIVE = new BigDecimal("5.0");
    public static final BigDecimal AMOUNT_TEN = new BigDecimal("10.0");
    public static final BigDecimal AMOUNT_ZERO = BigDecimal.ZERO;

    // Invalid Values for Error Testing
    public static final BigDecimal NEGATIVE_PRICE = new BigDecimal("-100.00");
    public static final String EMPTY_ASSET = "";

    // Order IDs
    public static final Long VALID_ORDER_ID = 1L;
    public static final Long INVALID_ORDER_ID = 999L;

    // Error Messages (matching application validation messages)
    public static final String ERROR_INVALID_SYMBOL = "Trading Symbol not supported: ";
    public static final String ERROR_ORDER_NOT_FOUND = "Order not found with ID: ";
    public static final String ERROR_INVALID_REQUEST = "Invalid request data";

    // HTTP Status Codes
    public static final String STATUS_400 = "400";
    public static final String STATUS_404 = "404";

    // API Endpoints
    public static final String ORDERS_ENDPOINT = "/orders";
    public static final String ORDERS_BY_ID_ENDPOINT = "/orders/";

    /**
     * Predefined OrderRequest objects for testing
     */
    public static class Orders {
        
        // BTC Orders
        public static final OrderRequest BTC_SELL_ORDER = OrderRequest.builder()
                .asset(BTC)
                .price(BTC_SELL_PRICE)
                .amount(AMOUNT_ONE)
                .direction(OrderDirection.SELL)
                .build();

        public static final OrderRequest BTC_BUY_ORDER_MATCHING = OrderRequest.builder()
                .asset(BTC)
                .price(BTC_BUY_PRICE_MATCHING)
                .amount(AMOUNT_HALF)
                .direction(OrderDirection.BUY)
                .build();

        // ETH Orders
        public static final OrderRequest ETH_BUY_ORDER = OrderRequest.builder()
                .asset(ETH)
                .price(ETH_SELL_PRICE)
                .amount(AMOUNT_TWO)
                .direction(OrderDirection.BUY)
                .build();

        public static final OrderRequest ETH_SELL_ORDER = OrderRequest.builder()
                .asset(ETH)
                .price(ETH_SELL_PRICE)
                .amount(AMOUNT_TWO)
                .direction(OrderDirection.SELL)
                .build();

        // SOL Orders
        public static final OrderRequest SOL_SELL_ORDER = OrderRequest.builder()
                .asset(SOL)
                .price(SOL_SELL_PRICE)
                .amount(AMOUNT_TEN)
                .direction(OrderDirection.SELL)
                .build();

        public static final OrderRequest SOL_BUY_ORDER_MATCHING = OrderRequest.builder()
                .asset(SOL)
                .price(SOL_BUY_PRICE_MATCHING)
                .amount(AMOUNT_FIVE)
                .direction(OrderDirection.BUY)
                .build();

        // Invalid Orders for Error Testing
        public static final OrderRequest INVALID_SYMBOL_ORDER = OrderRequest.builder()
                .asset(INVALID_SYMBOL)
                .price(new BigDecimal("100.00"))
                .amount(AMOUNT_ONE)
                .direction(OrderDirection.BUY)
                .build();

        public static final OrderRequest EMPTY_ASSET_ORDER = OrderRequest.builder()
                .asset(EMPTY_ASSET)
                .price(new BigDecimal("100.00"))
                .amount(AMOUNT_ONE)
                .direction(OrderDirection.BUY)
                .build();

        public static final OrderRequest NEGATIVE_PRICE_ORDER = OrderRequest.builder()
                .asset(BTC)
                .price(NEGATIVE_PRICE)
                .amount(AMOUNT_ONE)
                .direction(OrderDirection.BUY)
                .build();

        public static final OrderRequest ZERO_AMOUNT_ORDER = OrderRequest.builder()
                .asset(BTC)
                .price(new BigDecimal("100.00"))
                .amount(AMOUNT_ZERO)
                .direction(OrderDirection.BUY)
                .build();
    }

}
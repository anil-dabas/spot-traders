package com.exchange.limit.common.util;

import com.exchange.limit.api.model.request.OrderRequest;
import com.exchange.limit.common.exception.InvalidOrderException;
import com.exchange.limit.common.exception.InvalidTradingPairException;
import com.exchange.limit.cache.ListedSymbolCache;
import java.math.BigDecimal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderUtil {

    public void validatePlaceOrderParams(OrderRequest request) {
        log.debug("Order Validator: Validating order request: {}", request);

        // Validate trading pair
        if (!ListedSymbolCache.isValidSymbol(request.getAsset())) {
            log.error("Order Validator: Invalid trading Symbol: {}", request.getAsset());
            throw new InvalidTradingPairException("Trading Symbol not supported: " + request.getAsset());
        }

        // Validate price
        if (request.getPrice() == null || request.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            log.error("Order Validator: Invalid price: {}", request.getPrice());
            throw new InvalidOrderException("Price must be greater than 0");
        }

        // Validate amount
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            log.error("Order Validator: Invalid amount: {}", request.getAmount());
            throw new InvalidOrderException("Amount must be greater than 0");
        }

        // Validate direction
        if (request.getDirection() == null) {
            log.error("Order Validator: Invalid direction: null");
            throw new InvalidOrderException("Direction is required");
        }

        log.debug("Order Validator: Order request validation passed");
    }

}
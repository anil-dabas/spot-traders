package com.exchange.limit.common.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Trade {
    private Long buyOrderId;
    private Long sellOrderId;
    private BigDecimal amount;
    private BigDecimal price;
    private Instant timestamp;
    private boolean buyerIsMaker;
}
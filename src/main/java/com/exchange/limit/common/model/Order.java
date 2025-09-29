package com.exchange.limit.common.model;

import com.exchange.limit.api.model.dto.TradeDto;
import com.exchange.limit.common.model.domain.OrderDirection;
import com.exchange.limit.common.model.domain.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private Long id;
    private String asset;
    private BigDecimal price;
    private BigDecimal amount;
    private BigDecimal pendingAmount;
    private OrderDirection direction;
    private OrderStatus status;
    private Instant timestamp;
    
    @Builder.Default
    private List<TradeDto> trades = new CopyOnWriteArrayList<>();
    
    public void addTrade(TradeDto trade) {
        this.trades.add(trade);
        updatePendingAmount();
        updateStatus();
    }
    
    private void updatePendingAmount() {
        BigDecimal filledAmount = trades.stream()
            .map(TradeDto::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.pendingAmount = this.amount.subtract(filledAmount);
    }
    
    private void updateStatus() {
        if (pendingAmount.compareTo(BigDecimal.ZERO) == 0) {
            this.status = OrderStatus.FILLED;
        } else if (pendingAmount.compareTo(amount) < 0) {
            this.status = OrderStatus.PARTIALLY_FILLED;
        } else {
            this.status = OrderStatus.PENDING;
        }
    }
}
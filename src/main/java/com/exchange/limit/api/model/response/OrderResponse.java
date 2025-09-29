package com.exchange.limit.api.model.response;

import com.exchange.limit.api.model.dto.TradeDto;
import com.exchange.limit.common.model.domain.OrderDirection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private String timestamp;
    private String asset;
    private BigDecimal price;
    private BigDecimal amount;
    private OrderDirection direction;
    private List<TradeDto> trades;
    private BigDecimal pendingAmount;
}
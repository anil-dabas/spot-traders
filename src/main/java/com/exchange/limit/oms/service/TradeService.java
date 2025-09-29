package com.exchange.limit.oms.service;

import com.exchange.limit.api.model.request.OrderRequest;
import com.exchange.limit.common.model.Order;
import jakarta.validation.Valid;

public interface TradeService {

  Order placeOrder(@Valid OrderRequest request);
}

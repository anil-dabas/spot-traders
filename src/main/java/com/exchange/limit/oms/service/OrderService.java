package com.exchange.limit.oms.service;

import com.exchange.limit.api.model.request.OrderRequest;
import com.exchange.limit.common.model.Order;

public interface OrderService {
    Order getOrder(Long orderId);
    Order placeOrder(OrderRequest request);
    void updateOrder(Order order);
}
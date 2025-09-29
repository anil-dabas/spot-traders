package com.exchange.limit.oms.repository;

import com.exchange.limit.common.exception.OrderNotFoundException;
import com.exchange.limit.common.model.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Repository
public class OrderRepository {
    private final ConcurrentHashMap<Long, Order> orders = new ConcurrentHashMap<>();

    public void save(Order order) {
        orders.put(order.getId(), order);
        log.debug("OrderRepository: Saved order with ID: {}", order.getId());
    }

    public Order findById(Long orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            log.error("OrderRepository: Order not found with ID: {}", orderId);
            throw new OrderNotFoundException("Order not found with ID: " + orderId);
        }
        log.debug("OrderRepository: Retrieved order with ID: {}", orderId);
        return order;
    }

    public void update(Order order) {
        if (!orders.containsKey(order.getId())) {
            log.error("Cannot update non-existent order with ID: {}", order.getId());
            throw new OrderNotFoundException("Order not found with ID: " + order.getId());
        }
        orders.put(order.getId(), order);
        log.debug("Updated order with ID: {}", order.getId());
    }
}
package com.exchange.limit.oms.service;

import com.exchange.limit.api.model.request.OrderRequest;
import com.exchange.limit.common.util.OrderIdGenerator;
import com.exchange.limit.common.model.Order;
import com.exchange.limit.common.model.domain.OrderStatus;
import com.exchange.limit.oms.repository.OrderRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderIdGenerator orderIdGenerator;

    @Override
    public Order getOrder(Long orderId) {
        log.debug("OrderService: Retrieving order with ID: {}", orderId);
        return orderRepository.findById(orderId);
    }

    @Override
    public Order placeOrder(OrderRequest request) {
        log.debug("OrderService: Creating Order Object: {}", request);
        Long orderId = orderIdGenerator.generateId();
        
        Order order = Order.builder()
                .id(orderId)
                .asset(request.getAsset())
                .price(request.getPrice())
                .amount(request.getAmount())
                .pendingAmount(request.getAmount())
                .direction(request.getDirection())
                .status(OrderStatus.PENDING)
                .timestamp(Instant.now())
                .build();

        orderRepository.save(order);
        log.info("OrderService : Created Order: = {}", order);
        return order;
    }

    @Override
    public void updateOrder(Order order) {
        orderRepository.update(order);
        log.debug("OrderService: Updated order: {}", order);
    }
}
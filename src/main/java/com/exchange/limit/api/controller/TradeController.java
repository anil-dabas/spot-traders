package com.exchange.limit.api.controller;

import com.exchange.limit.api.model.request.OrderRequest;
import com.exchange.limit.api.model.response.OrderResponse;
import com.exchange.limit.oms.service.OrderServiceImpl;
import com.exchange.limit.oms.service.TradeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class TradeController {

    private final OrderServiceImpl orderServiceImpl;
    private final TradeService tradeService;
    private final ModelMapper modelMapper;

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody @Valid OrderRequest request) {
        log.info("Trade Controller : Received order request: {}", request);
        OrderResponse response = modelMapper.map(tradeService.placeOrder(request), OrderResponse.class);
        log.info("Trade Controller : Order placed successfully: {}", response);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long orderId) {
        log.debug("Trade Controller : Retrieving order for : Order ID={}", orderId);
        OrderResponse response = modelMapper.map(orderServiceImpl.getOrder(orderId), OrderResponse.class);
        log.debug("Trade Controller : Order retrieved for Order ID={}, Order Details = {}", orderId, response);
        return ResponseEntity.ok(response);
    }
}
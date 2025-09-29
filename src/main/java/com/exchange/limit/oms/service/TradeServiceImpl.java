package com.exchange.limit.oms.service;

import com.exchange.limit.api.model.request.OrderRequest;
import com.exchange.limit.common.util.OrderUtil;
import com.exchange.limit.me.engine.MatchingEngineManager;
import com.exchange.limit.common.model.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TradeServiceImpl implements TradeService {

  private final OrderServiceImpl orderServiceImpl;
  private final MatchingEngineManager matchingEngineManager;
  private final OrderUtil orderUtil;

  @Override
  public Order placeOrder(OrderRequest request) {
    // Validate the order request
    orderUtil.validatePlaceOrderParams(request);
    return createOrderObjectAndPlaceOrder(request);
  }

  private Order createOrderObjectAndPlaceOrder(OrderRequest request) {
    log.debug("TradeService: Creating order object and placing order: {}", request);
    Order order = orderServiceImpl.placeOrder(request);

    log.debug("TradeService : Submitting order to Matching Engine: {}", order);
    matchingEngineManager.submitOrder(order);
    return order;
  }
}

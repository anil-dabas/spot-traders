package com.exchange.limit.me.engine;

import com.exchange.limit.api.model.dto.TradeDto;
import com.exchange.limit.me.orderbook.OrderBook;
import com.exchange.limit.common.model.Order;
import com.exchange.limit.common.model.domain.OrderDirection;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.ArrayDeque;

@Slf4j
@RequiredArgsConstructor
public class MatchingEngine implements Runnable {
    private final OrderBook orderBook = new OrderBook();
    private final String symbol;
    private volatile boolean running = true;

    @Override
    public void run() {
        log.info("MatchingEngine: Matching Engine started successfully for symbol: {}", symbol);
        while (running) {
            try {
                matchOrders();
            } catch (Exception e) {
                log.error("MatchingEngine: Error in matching engine for symbol {}: {}", symbol, e.getMessage(), e);
            }
        }
        
        log.info("MatchingEngine: Matching Engine stopped for symbol: {}", symbol);
    }

    public synchronized void addOrder(Order order) {
        if (order.getDirection() == OrderDirection.BUY) {
            orderBook.addBuyOrder(order);
        } else {
            orderBook.addSellOrder(order);
        }
    }

    private synchronized void matchOrders() {
        while (true) {
            final var topBuys = orderBook.getBestBuyOrders();
            final var topSells = orderBook.getBestSellOrders();

            if (topBuys.isEmpty() || topSells.isEmpty()) {
                break; // No orders to match
            }

            final var bestBuy = topBuys.getFirst();
            final var bestSell = topSells.getFirst();

            // Check if prices can match (buy price >= sell price)
            if (bestBuy.getPrice().compareTo(bestSell.getPrice()) < 0) {
                break;
            }

            executeTrade(bestBuy, bestSell, topBuys, topSells);
        }
    }

    private void executeTrade(Order buyOrder, Order sellOrder, 
                             ArrayDeque<Order> buyQueue, ArrayDeque<Order> sellQueue) {
        
        // Determine trade amount (minimum of both pending amounts)
        BigDecimal tradeAmount = buyOrder.getPendingAmount().min(sellOrder.getPendingAmount());
        
        // Determine trade price (maker price - earlier order gets their price)
        boolean buyerIsMaker = buyOrder.getTimestamp().isBefore(sellOrder.getTimestamp());
        BigDecimal tradePrice = buyerIsMaker ? buyOrder.getPrice() : sellOrder.getPrice();
        
        log.debug("MatchingEngine: Executing Trade BuyOrderID={}, SellOrderID={}, Amount={}, Price={}, BuyerIsMaker={}",
                buyOrder.getId(), sellOrder.getId(), tradeAmount, tradePrice, buyerIsMaker);

        TradeDto buyerTrade = TradeDto.builder()
                .orderId(sellOrder.getId())
                .amount(tradeAmount)
                .price(tradePrice)
                .build();

        TradeDto sellerTrade = TradeDto.builder()
                .orderId(buyOrder.getId())
                .amount(tradeAmount)
                .price(tradePrice)
                .build();

        // Update orders with trade information
        buyOrder.addTrade(buyerTrade);
        sellOrder.addTrade(sellerTrade);

        log.debug("MatchingEngine: Trade executed: Buy order pending={}, Sell order pending={}",
                buyOrder.getPendingAmount(), sellOrder.getPendingAmount());

        cleanupFilledOrders(buyQueue, sellQueue, buyOrder, sellOrder);
    }

    private void cleanupFilledOrders(ArrayDeque<Order> buyQueue, ArrayDeque<Order> sellQueue,
                                   Order buyOrder, Order sellOrder) {
        
        if (buyOrder.getPendingAmount().compareTo(BigDecimal.ZERO) == 0) {
            buyQueue.removeFirst();
            log.debug("MatchingEngine: Removed fully filled buy order: ID={}", buyOrder.getId());
            if (buyQueue.isEmpty()) {
                orderBook.removePriceLevel(buyOrder.getPrice(), true);
            }
        }

        if (sellOrder.getPendingAmount().compareTo(BigDecimal.ZERO) == 0) {
            sellQueue.removeFirst();
            log.debug("MatchingEngine: Removed fully filled sell order: ID={}", sellOrder.getId());
            if (sellQueue.isEmpty()) {
                orderBook.removePriceLevel(sellOrder.getPrice(), false);
            }
        }
    }

    public void shutdown() {
        log.info("Shutting down matching engine for symbol: {}", symbol);
        running = false;
    }
}
package com.exchange.limit.me.orderbook;

import com.exchange.limit.common.model.Order;
import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.NavigableMap;
import java.util.TreeMap;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class OrderBook {
    private final NavigableMap<BigDecimal, ArrayDeque<Order>> buyOrders;
    private final NavigableMap<BigDecimal, ArrayDeque<Order>> sellOrders;

    public OrderBook() {
        this.buyOrders = new TreeMap<>(Comparator.reverseOrder()); // Highest price first
        this.sellOrders = new TreeMap<>(); // Lowest price first
    }

    public void addBuyOrder(Order order) {
        buyOrders.computeIfAbsent(order.getPrice(), k -> new ArrayDeque<>(8)).add(order);
    }

    public void addSellOrder(Order order) {
        sellOrders.computeIfAbsent(order.getPrice(), k -> new ArrayDeque<>(8)).add(order);
    }

    public ArrayDeque<Order> getBestBuyOrders() {
        return buyOrders.isEmpty() ? new ArrayDeque<>() : buyOrders.firstEntry().getValue();
    }

    public ArrayDeque<Order> getBestSellOrders() {
        return sellOrders.isEmpty() ? new ArrayDeque<>() : sellOrders.firstEntry().getValue();
    }

    public void removePriceLevel(BigDecimal price, boolean isBuy) {
        if (isBuy) {
            buyOrders.remove(price);
        } else {
            sellOrders.remove(price);
        }
    }

}
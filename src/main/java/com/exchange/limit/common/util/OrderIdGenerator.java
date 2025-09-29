package com.exchange.limit.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Component
public class OrderIdGenerator {
    private final AtomicLong counter = new AtomicLong(1);

    public Long generateId() {
        long id = counter.getAndIncrement();
        log.debug("OrderIdGenerator : Generated order ID: {}", id);
        return id;
    }
}
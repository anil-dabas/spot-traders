package com.exchange.limit.common.exception;

public class InvalidTradingPairException extends RuntimeException {
    public InvalidTradingPairException(String message) {
        super(message);
    }
}
package com.stockly.backend.fundamentals;

/**
 * Unchecked exception thrown when invalid product or stock arguments are supplied.
 */
public class InvalidStockOperationException extends RuntimeException {

    public InvalidStockOperationException(String message) {
        super(message);
    }
}

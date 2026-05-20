package com.miniproject.mie_gacoan_pos.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomExceptionTest {

    @Test
    void productNotFoundException_shouldReturnMessage() {
        ProductNotFoundException exception = new ProductNotFoundException("Product not found");

        assertEquals("Product not found", exception.getMessage());
    }

    @Test
    void badRequestException_shouldReturnMessage() {
        BadRequestException exception = new BadRequestException("Items cannot be empty");

        assertEquals("Items cannot be empty", exception.getMessage());
    }

    @Test
    void insufficientStockException_shouldReturnMessage() {
        InsufficientStockException exception = new InsufficientStockException("Stock not enough");

        assertEquals("Stock not enough", exception.getMessage());
    }
}

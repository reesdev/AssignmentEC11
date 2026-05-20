package com.miniproject.mie_gacoan_pos.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler globalExceptionHandler = new GlobalExceptionHandler();

    @Test
    void handleProductNotFound_shouldReturnErrorResponse_whenProductNotFoundExceptionThrown() {
        ProductNotFoundException exception = new ProductNotFoundException("Product not found");

        ErrorResponse response = globalExceptionHandler.handleProductNotFound(exception);

        assertEquals("NOT_FOUND", response.getStatus());
        assertEquals("Product not found", response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void handleStock_shouldReturnErrorResponse_whenInsufficientStockExceptionThrown() {
        InsufficientStockException exception = new InsufficientStockException("Stock not enough");

        ErrorResponse response = globalExceptionHandler.handleStock(exception);

        assertEquals("BAD_REQUEST", response.getStatus());
        assertEquals("Stock not enough", response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void handleBadRequest_shouldReturnErrorResponse_whenBadRequestExceptionThrown() {
        BadRequestException exception = new BadRequestException("Items cannot be empty");

        ErrorResponse response = globalExceptionHandler.handleBadRequest(exception);

        assertEquals("BAD_REQUEST", response.getStatus());
        assertEquals("Items cannot be empty", response.getMessage());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void handleGeneral_shouldReturnErrorResponse_whenExceptionThrown() {
        Exception exception = new Exception("Internal error");

        ErrorResponse response = globalExceptionHandler.handleGeneral(exception);

        assertEquals("ERROR", response.getStatus());
        assertEquals("Internal error", response.getMessage());
        assertNotNull(response.getTimestamp());
    }
}

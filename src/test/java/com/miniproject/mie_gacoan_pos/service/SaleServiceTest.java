package com.miniproject.mie_gacoan_pos.service;

import com.miniproject.mie_gacoan_pos.dto.CreateSaleRequest;
import com.miniproject.mie_gacoan_pos.dto.SaleItemRequest;
import com.miniproject.mie_gacoan_pos.dto.SaleResponse;
import com.miniproject.mie_gacoan_pos.entity.Product;
import com.miniproject.mie_gacoan_pos.entity.Sale;
import com.miniproject.mie_gacoan_pos.entity.SaleItem;
import com.miniproject.mie_gacoan_pos.exception.BadRequestException;
import com.miniproject.mie_gacoan_pos.exception.InsufficientStockException;
import com.miniproject.mie_gacoan_pos.exception.ProductNotFoundException;
import com.miniproject.mie_gacoan_pos.repository.ProductRepository;
import com.miniproject.mie_gacoan_pos.repository.SaleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SaleRepository saleRepository;

    @InjectMocks
    private SaleService saleService;

    @Test
    void createSale_shouldReturnSale_whenRequestIsValid() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Mie Gacoan");
        product.setPrice(12000.0);
        product.setStock(10);

        SaleItemRequest itemRequest = new SaleItemRequest();
        itemRequest.setProductId(1L);
        itemRequest.setQuantity(2);

        CreateSaleRequest request = new CreateSaleRequest();
        request.setItems(List.of(itemRequest));

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        Mockito.when(saleRepository.save(Mockito.any(Sale.class))).thenAnswer(invocation -> {
            Sale sale = invocation.getArgument(0);
            sale.setId(1L);
            return sale;
        });

        Sale result = saleService.createSale(request);

        assertEquals(1L, result.getId());
        assertEquals(24000.0, result.getTotalAmount());
        assertEquals(1, result.getItems().size());
        assertEquals(8, product.getStock());
        assertEquals(result, result.getItems().get(0).getSale());
        Mockito.verify(saleRepository).save(Mockito.any(Sale.class));
    }

    @Test
    void createSale_shouldThrowBadRequest_whenItemsIsNull() {
        CreateSaleRequest request = new CreateSaleRequest();
        request.setItems(null);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> saleService.createSale(request));

        assertEquals("Items cannot be empty", exception.getMessage());
        Mockito.verify(saleRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void createSale_shouldThrowBadRequest_whenItemsIsEmpty() {
        CreateSaleRequest request = new CreateSaleRequest();
        request.setItems(List.of());

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> saleService.createSale(request));

        assertEquals("Items cannot be empty", exception.getMessage());
        Mockito.verify(saleRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void createSale_shouldThrowProductNotFound_whenProductDoesNotExist() {
        SaleItemRequest itemRequest = new SaleItemRequest();
        itemRequest.setProductId(1L);
        itemRequest.setQuantity(2);

        CreateSaleRequest request = new CreateSaleRequest();
        request.setItems(List.of(itemRequest));

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.empty());

        ProductNotFoundException exception = assertThrows(ProductNotFoundException.class,
                () -> saleService.createSale(request));

        assertEquals("Product not found", exception.getMessage());
        Mockito.verify(saleRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void createSale_shouldThrowInsufficientStock_whenStockIsNotEnough() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Mie Gacoan");
        product.setPrice(12000.0);
        product.setStock(1);

        SaleItemRequest itemRequest = new SaleItemRequest();
        itemRequest.setProductId(1L);
        itemRequest.setQuantity(2);

        CreateSaleRequest request = new CreateSaleRequest();
        request.setItems(List.of(itemRequest));

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        InsufficientStockException exception = assertThrows(InsufficientStockException.class,
                () -> saleService.createSale(request));

        assertEquals("Stock not enough", exception.getMessage());
        Mockito.verify(saleRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void mapToResponse_shouldReturnSaleResponse_whenSaleExists() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Mie Gacoan");
        product.setPrice(12000.0);
        product.setStock(10);

        Sale sale = new Sale();
        sale.setId(1L);
        sale.setOrderDate(LocalDateTime.of(2026, 5, 10, 10, 30));
        sale.setTotalAmount(24000.0);

        SaleItem saleItem = new SaleItem();
        saleItem.setId(1L);
        saleItem.setProduct(product);
        saleItem.setSale(sale);
        saleItem.setQuantity(2);
        saleItem.setPrice(12000.0);

        sale.setItems(List.of(saleItem));

        SaleResponse result = saleService.mapToResponse(sale);

        assertEquals(1L, result.getId());
        assertEquals(LocalDateTime.of(2026, 5, 10, 10, 30), result.getOrderDate());
        assertEquals(24000.0, result.getTotalAmount());
        assertEquals(1, result.getItems().size());
        assertEquals(1L, result.getItems().get(0).getProductId());
        assertEquals(2, result.getItems().get(0).getQuantity());
        assertEquals(12000.0, result.getItems().get(0).getPrice());
    }
}

package com.miniproject.mie_gacoan_pos.service;

import com.miniproject.mie_gacoan_pos.entity.Product;
import com.miniproject.mie_gacoan_pos.exception.ProductNotFoundException;
import com.miniproject.mie_gacoan_pos.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void create_shouldReturnProduct_whenRequestIsValid() {
        Product request = new Product();
        request.setName("Mie Gacoan");
        request.setPrice(12000.0);
        request.setStock(10);

        Product savedProduct = new Product();
        savedProduct.setId(1L);
        savedProduct.setName("Mie Gacoan");
        savedProduct.setPrice(12000.0);
        savedProduct.setStock(10);

        Mockito.when(productRepository.save(request)).thenReturn(savedProduct);

        Product result = productService.create(request);

        assertEquals(1L, result.getId());
        assertEquals("Mie Gacoan", result.getName());
        assertEquals(12000.0, result.getPrice());
        assertEquals(10, result.getStock());
        Mockito.verify(productRepository).save(request);
    }

    @Test
    void getAll_shouldReturnProductList_whenProductsExist() {
        // preparation
        Product product = new Product();
        product.setId(1L);
        product.setName("Mie Gacoan");
        product.setPrice(12000.0);
        product.setStock(10);

        Mockito.when(productRepository.findAll()).thenReturn(List.of(product));

        // execution
        List<Product> result = productService.getAll();

        // assertion
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("Mie Gacoan", result.get(0).getName());
        assertEquals(12000.0, result.get(0).getPrice());
        assertEquals(10, result.get(0).getStock());
    }

    @Test
    void getById_shouldReturnProduct_whenProductExists() {
        Long productId = 1L;
        Product product = new Product();
        product.setId(productId);
        product.setName("Mie Gacoan");
        product.setPrice(12000.0);
        product.setStock(10);

        Mockito.when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        Product result = productService.getById(productId);

        assertEquals(productId, result.getId());
        assertEquals("Mie Gacoan", result.getName());
        assertEquals(12000.0, result.getPrice());
        assertEquals(10, result.getStock());
    }

    @Test
    void getById_shouldThrowProductNotFound_whenProductDoesNotExist() {
        Long productId = 1L;

        Mockito.when(productRepository.findById(productId)).thenReturn(Optional.empty());

        ProductNotFoundException exception = assertThrows(ProductNotFoundException.class,
                () -> productService.getById(productId));

        assertEquals("Product not found", exception.getMessage());
    }

    @Test
    void update_shouldReturnUpdatedProduct_whenProductExists() {
        // preparation
        Long productId = 1L;
        Product existingProduct = new Product();
        existingProduct.setId(productId);
        existingProduct.setName("Mie Gacoan");
        existingProduct.setPrice(12000.0);
        existingProduct.setStock(10);

        Product request = new Product();
        request.setName("Mie Hompimpa");
        request.setPrice(15000.0);
        request.setStock(20);

        Mockito.when(productRepository.findById(productId)).thenReturn(Optional.of(existingProduct));
        Mockito.when(productRepository.save(existingProduct)).thenReturn(existingProduct);

        // execution
        Product result = productService.update(productId, request);

        // assertion
        assertEquals(productId, result.getId());
        assertEquals("Mie Hompimpa", result.getName());
        assertEquals(15000.0, result.getPrice());
        assertEquals(20, result.getStock());
    }

    @Test
    void update_shouldThrowProductNotFound_whenProductDoesNotExist() {
        Long productId = 1L;
        Product request = new Product();
        request.setName("Mie Hompimpa");
        request.setPrice(15000.0);
        request.setStock(20);

        Mockito.when(productRepository.findById(productId)).thenReturn(Optional.empty());

        ProductNotFoundException exception = assertThrows(ProductNotFoundException.class,
                () -> productService.update(productId, request));

        assertEquals("Product not found", exception.getMessage());
        Mockito.verify(productRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void delete_shouldDeleteProduct_whenProductIdExists() {
        Long productId = 1L;

        productService.delete(productId);

        Mockito.verify(productRepository).deleteById(productId);
    }
}

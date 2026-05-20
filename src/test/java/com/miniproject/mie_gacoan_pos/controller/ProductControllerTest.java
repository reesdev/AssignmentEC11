package com.miniproject.mie_gacoan_pos.controller;

import com.miniproject.mie_gacoan_pos.entity.Product;
import com.miniproject.mie_gacoan_pos.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ProductControllerTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private ProductService productService;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders
                .webAppContextSetup(this.webApplicationContext)
                .apply(springSecurity())
                .build();
    }

    @Test
    void getAll_shouldReturnProductList_whenProductsExist() throws Exception {
        Product product = new Product();
        product.setId(1L);
        product.setName("Mie Gacoan");
        product.setPrice(12000.0);
        product.setStock(10);

        when(productService.getAll()).thenReturn(List.of(product));

        this.mockMvc.perform(get("/products"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Mie Gacoan"))
                .andExpect(jsonPath("$[0].price").value(12000.0))
                .andExpect(jsonPath("$[0].stock").value(10));
    }

    @Test
    void getById_shouldReturnProduct_whenProductExists() throws Exception {
        Product product = new Product();
        product.setId(1L);
        product.setName("Mie Gacoan");
        product.setPrice(12000.0);
        product.setStock(10);

        when(productService.getById(1L)).thenReturn(product);

        this.mockMvc.perform(get("/products/1"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Mie Gacoan"))
                .andExpect(jsonPath("$.price").value(12000.0))
                .andExpect(jsonPath("$.stock").value(10));
    }

    @Test
    void create_shouldReturnProduct_whenRequestIsValid() throws Exception {
        Product product = new Product();
        product.setId(1L);
        product.setName("Mie Gacoan");
        product.setPrice(12000.0);
        product.setStock(10);

        when(productService.create(any(Product.class))).thenReturn(product);

        String requestBody = """
                {
                  "name": "Mie Gacoan",
                  "price": 12000.0,
                  "stock": 10
                }
                """;

        this.mockMvc.perform(
                        post("/products")
                                .with(httpBasic("admin", "12345"))
                                .contentType(APPLICATION_JSON)
                                .content(requestBody)
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Mie Gacoan"))
                .andExpect(jsonPath("$.price").value(12000.0))
                .andExpect(jsonPath("$.stock").value(10));
    }

    @Test
    void update_shouldReturnProduct_whenRequestIsValid() throws Exception {
        Product product = new Product();
        product.setId(1L);
        product.setName("Mie Hompimpa");
        product.setPrice(15000.0);
        product.setStock(20);

        when(productService.update(eq(1L), any(Product.class))).thenReturn(product);

        String requestBody = """
                {
                  "name": "Mie Hompimpa",
                  "price": 15000.0,
                  "stock": 20
                }
                """;

        this.mockMvc.perform(
                        put("/products/1")
                                .with(httpBasic("admin", "12345"))
                                .contentType(APPLICATION_JSON)
                                .content(requestBody)
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Mie Hompimpa"))
                .andExpect(jsonPath("$.price").value(15000.0))
                .andExpect(jsonPath("$.stock").value(20));
    }

    @Test
    void delete_shouldReturnOk_whenProductExists() throws Exception {
        doNothing().when(productService).delete(1L);

        this.mockMvc.perform(
                        delete("/products/1")
                                .with(httpBasic("admin", "12345"))
                )
                .andDo(print())
                .andExpect(status().isOk());
    }
}

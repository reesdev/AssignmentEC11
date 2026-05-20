package com.miniproject.mie_gacoan_pos.controller;

import com.miniproject.mie_gacoan_pos.dto.SaleItemResponse;
import com.miniproject.mie_gacoan_pos.dto.SaleResponse;
import com.miniproject.mie_gacoan_pos.entity.Sale;
import com.miniproject.mie_gacoan_pos.service.SaleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class SaleControllerTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private SaleService saleService;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders
                .webAppContextSetup(this.webApplicationContext)
                .apply(springSecurity())
                .build();
    }

    @Test
    void createSale_shouldReturnSaleResponse_whenRequestIsValid() throws Exception {
        // preparation
        Sale sale = new Sale();
        sale.setId(1L);

        SaleResponse saleResponse = SaleResponse.builder()
                .id(1L)
                .orderDate(LocalDateTime.of(2026, 5, 10, 10, 30))
                .totalAmount(24000.0)
                .items(List.of(
                        SaleItemResponse.builder()
                                .productId(1L)
                                .quantity(2)
                                .price(12000.0)
                                .build()
                ))
                .build();

        when(saleService.createSale(any())).thenReturn(sale);
        when(saleService.mapToResponse(sale)).thenReturn(saleResponse);

        String requestBody = """
                {
                  "items": [
                    {
                      "productId": 1,
                      "quantity": 2
                    }
                  ]
                }
                """;

        // execution and assertion
        this.mockMvc.perform(
                        post("/sales")
                                .with(httpBasic("admin", "12345"))
                                .contentType(APPLICATION_JSON)
                                .content(requestBody)
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAmount").value(24000.0))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].productId").value(1L))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].price").value(12000.0));
    }
}

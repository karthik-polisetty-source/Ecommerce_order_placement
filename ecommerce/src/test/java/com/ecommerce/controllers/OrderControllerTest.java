package com.ecommerce.controllers;

import com.ecommerce.dto.OrderRequest;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private  Long testProductId;

    @BeforeEach
    void setup() {

        Product product = new Product();
        product.setName("iphone");
        product.setStock(100);

        Product savedProduct = productRepository.save(product);
        testProductId = savedProduct.getId();
    }

    @Test
   public void testPlaceOrder_success() throws Exception {
        Long productId = productRepository.findAll().get(0).getId();

        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setProductId(productId);
        orderRequest.setQuantity(2);
        orderRequest.setUserId(100L);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").exists())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.message").value("Order placed successfully."));
    }

    @Test
    void testPlaceOrder_OutOfStock() throws Exception {
        OrderRequest request = new OrderRequest();
        request.setProductId(testProductId);
        request.setUserId(2L);
        request.setQuantity(1000); // more than available

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.message").value("Product out of stock."));
    }

    @Test
    void testPlaceOrder_InvalidProductId() throws Exception {
        OrderRequest request = new OrderRequest();
        request.setProductId(99999L);
        request.setUserId(3L);
        request.setQuantity(1);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.message").value("Product out of stock."));
    }

    }



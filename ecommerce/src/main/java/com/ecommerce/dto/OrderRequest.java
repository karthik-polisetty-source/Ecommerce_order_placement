package com.ecommerce.dto;

import lombok.Data;

@Data
public class OrderRequest {

    private Long productId;
    private int quantity;
    private Long userId;
}

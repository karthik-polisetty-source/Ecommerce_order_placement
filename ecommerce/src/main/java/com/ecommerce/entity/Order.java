package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.Data;


import java.time.LocalDateTime;

@Entity
@Data
@Table(name="ORDER-PLACEMENT")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Order-Id")
    private Long id;

    @Column(name="Product-Id")
    private Long productId;

    @Column(name="User-Id")
    private Long userId;

    @Column(name="Quantity")
    private int quantity;

    @Column(name="Status")
    private String status;

    @Column(name="Created-At")
    private LocalDateTime createdAt;
}

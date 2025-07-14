package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Product-Id")
    private Long id;

    @Column(name="Name")
    private String name;

    @Column(name="Stock")
    private int stock;

}

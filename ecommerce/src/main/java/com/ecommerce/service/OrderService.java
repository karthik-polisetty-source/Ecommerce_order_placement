package com.ecommerce.service;

import com.ecommerce.dto.OrderRequest;
import com.ecommerce.dto.OrderResponse;
import com.ecommerce.entity.Order;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.utills.InventoryUtil;
import com.ecommerce.utills.PaymentUtil;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class OrderService {


    private final OrderRepository orderRepository;


    private  final InventoryUtil inventoryUtil;


    private final PaymentUtil paymentUtil;

    public OrderService(OrderRepository orderRepository, InventoryUtil inventoryUtil, PaymentUtil paymentUtil) {
        this.orderRepository = orderRepository;
        this.inventoryUtil = inventoryUtil;
        this.paymentUtil = paymentUtil;
    }

    public  OrderResponse placeOrder(OrderRequest orderRequest) {

        boolean inStock = inventoryUtil.isInStock(orderRequest.getProductId(), orderRequest.getQuantity());
        if (!inStock) {
            return new OrderResponse(null, "FAILED", "Product out of stock.");
        }

        boolean stockDeducted = inventoryUtil.deductStock(orderRequest.getProductId(), orderRequest.getQuantity());
        if (!stockDeducted) {
            return new OrderResponse(null, "FAILED", "Unable to lock stock.");
        }

        boolean paymentSuccess = paymentUtil.processPayment(orderRequest.getUserId(), 100.0); // fixed price
        if (!paymentSuccess) {
            return new OrderResponse(null, "FAILED", "Payment failed. Order not placed.");
        }

        Order order = new Order();
        order.setProductId(orderRequest.getProductId());
        order.setUserId(orderRequest.getUserId());
        order.setQuantity(orderRequest.getQuantity());
        order.setStatus("SUCCESS");
        order.setCreatedAt(LocalDateTime.now());

        Order saved = orderRepository.save(order);
        return new OrderResponse(saved.getId(), "SUCCESS", "Order placed successfully.");
    }

    
    }


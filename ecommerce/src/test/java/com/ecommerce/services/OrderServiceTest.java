package com.ecommerce.services;


import com.ecommerce.dto.OrderRequest;
import com.ecommerce.dto.OrderResponse;
import com.ecommerce.entity.Order;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.service.OrderService;
import com.ecommerce.utills.InventoryUtil;
import com.ecommerce.utills.PaymentUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Transactional
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private InventoryUtil inventoryUtil;

    @Mock
    private PaymentUtil paymentUtil;

    @InjectMocks
    private OrderService orderService;

    private OrderRequest orderRequest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        orderRequest = new OrderRequest();
        orderRequest.setUserId(1L);
        orderRequest.setProductId(100L);
        orderRequest.setQuantity(2);
    }

    @Test
    void testPlaceOrder_success() {

        when(inventoryUtil.isInStock(100L, 2)).thenReturn(true);
        when(inventoryUtil.deductStock(100L, 2)).thenReturn(true);
        when(paymentUtil.processPayment(1L, 100.0)).thenReturn(true);

        Order mockOrder = new Order();
        mockOrder.setId(10L);
        mockOrder.setProductId(100L);
        mockOrder.setUserId(1L);
        mockOrder.setQuantity(2);
        mockOrder.setStatus("SUCCESS");
        mockOrder.setCreatedAt(LocalDateTime.now());

        when(orderRepository.save(any(Order.class))).thenReturn(mockOrder);
        OrderResponse response = orderService.placeOrder(orderRequest);
        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        assertEquals(10L, response.getOrderId());
        assertEquals("Order placed successfully.", response.getMessage());
    }

    @Test
    void testPlaceOrder_outOfStock() {
        when(inventoryUtil.isInStock(100L, 2)).thenReturn(false);

        OrderResponse response = orderService.placeOrder(orderRequest);

        assertNotNull(response);
        assertEquals("FAILED", response.getStatus());
        assertEquals("Product out of stock.", response.getMessage());

        verify(orderRepository, never()).save(any());
    }

    @Test
    void testPlaceOrder_stockDeductionFails() {
        when(inventoryUtil.isInStock(100L, 2)).thenReturn(true);
        when(inventoryUtil.deductStock(100L, 2)).thenReturn(false);

        OrderResponse response = orderService.placeOrder(orderRequest);

        assertNotNull(response);
        assertEquals("FAILED", response.getStatus());
        assertEquals("Unable to lock stock.", response.getMessage());

        verify(orderRepository, never()).save(any());
    }

    @Test
    void testPlaceOrder_paymentFails() {
        when(inventoryUtil.isInStock(100L, 2)).thenReturn(true);
        when(inventoryUtil.deductStock(100L, 2)).thenReturn(true);
        when(paymentUtil.processPayment(1L, 100.0)).thenReturn(false);

        OrderResponse response = orderService.placeOrder(orderRequest);

        assertNotNull(response);
        assertEquals("FAILED", response.getStatus());
        assertEquals("Payment failed. Order not placed.", response.getMessage());

        verify(orderRepository, never()).save(any());
    }
}


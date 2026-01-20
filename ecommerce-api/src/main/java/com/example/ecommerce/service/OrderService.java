package com.example.ecommerce.service;

import com.example.ecommerce.dto.CreateOrderRequest;
import com.example.ecommerce.model.*;
import com.example.ecommerce.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;
    
    @Autowired
    private CartRepository cartRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private PaymentRepository paymentRepository;

    public Order createOrder(CreateOrderRequest request) {
        List<CartItem> cartItems = cartRepository.findByUserId(request.getUserId());
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        double totalAmount = 0;
        List<OrderItem> orderItems = new ArrayList<>();
        
        // Validate stock and calculate total
        for (CartItem ci : cartItems) {
            Product p = productRepository.findById(ci.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found: " + ci.getProductId()));
            if (p.getStock() < ci.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + p.getName());
            }
            totalAmount += p.getPrice() * ci.getQuantity();
        }

        // Create Order
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setTotalAmount(totalAmount);
        order.setStatus("CREATED");
        order.setCreatedAt(Instant.now());
        order = orderRepository.save(order);

        // Create OrderItems and Update Stock
        for (CartItem ci : cartItems) {
            Product p = productRepository.findById(ci.getProductId()).get();
            p.setStock(p.getStock() - ci.getQuantity());
            productRepository.save(p);

            OrderItem oi = new OrderItem();
            oi.setOrderId(order.getId());
            oi.setProductId(ci.getProductId());
            oi.setQuantity(ci.getQuantity());
            oi.setPrice(p.getPrice());
            orderItemRepository.save(oi);
            orderItems.add(oi);
        }

        // Clear Cart
        cartRepository.deleteByUserId(request.getUserId());

        order.setItems(orderItems);
        return order;
    }

    public Order getOrder(String orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));
        
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        order.setItems(items);
        
        paymentRepository.findByOrderId(orderId).ifPresent(order::setPayment);
        
        return order;
    }
}

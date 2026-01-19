package com.example.ecommerce.service;

import com.example.ecommerce.dto.OrderResponse;
import com.example.ecommerce.model.*;
import com.example.ecommerce.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    private final CartRepository cartRepo;
    private final OrderRepository orderRepo;
    private final OrderItemRepository itemRepo;
    private final ProductRepository productRepo;
    private final PaymentRepository paymentRepo;

    public OrderService(CartRepository cartRepo, OrderRepository orderRepo,
                        OrderItemRepository itemRepo, ProductRepository productRepo,
                        PaymentRepository paymentRepo) {
        this.cartRepo = cartRepo;
        this.orderRepo = orderRepo;
        this.itemRepo = itemRepo;
        this.productRepo = productRepo;
        this.paymentRepo = paymentRepo;
    }

    @Transactional
    public OrderResponse create(String userId) {
        List<CartItem> cart = cartRepo.findByUserId(userId);

        if (cart.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        for (CartItem c : cart) {
            Product p = productRepo.findById(c.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + c.getProductId()));
            if (p.getStock() < c.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + p.getName());
            }
        }

        double total = 0;
        Order order = new Order();
        order.setUserId(userId);
        order.setStatus("CREATED");
        order.setCreatedAt(Instant.now());

        order = orderRepo.save(order);

        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem c : cart) {
            Product p = productRepo.findById(c.getProductId()).orElseThrow();
            
            p.setStock(p.getStock() - c.getQuantity());
            productRepo.save(p);

            OrderItem oi = new OrderItem();
            oi.setOrderId(order.getId());
            oi.setProductId(p.getId());
            oi.setQuantity(c.getQuantity());
            oi.setPrice(p.getPrice());
            total += p.getPrice() * c.getQuantity();
            itemRepo.save(oi);
            orderItems.add(oi);
        }

        order.setTotalAmount(total);
        orderRepo.save(order);
        cartRepo.deleteByUserId(userId);

        return new OrderResponse(order, orderItems, null);
    }

    public Order updateStatus(String orderId, String status) {
        Order order = orderRepo.findById(orderId).orElseThrow();
        order.setStatus(status);
        return orderRepo.save(order);
    }

    public OrderResponse get(String orderId) {
        Order order = orderRepo.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        List<OrderItem> items = itemRepo.findByOrderId(orderId);
        Payment payment = paymentRepo.findByOrderId(orderId).orElse(null);
        return new OrderResponse(order, items, payment);
    }
}

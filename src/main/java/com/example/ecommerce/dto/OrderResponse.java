package com.example.ecommerce.dto;

import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.OrderItem;
import com.example.ecommerce.model.Payment;
import java.util.List;

public class OrderResponse {
    private Order order;
    private List<OrderItem> items;
    private Payment payment;

    public OrderResponse(Order order, List<OrderItem> items, Payment payment) {
        this.order = order;
        this.items = items;
        this.payment = payment;
    }

    public Order getOrder() { return order; }
    public List<OrderItem> getItems() { return items; }
    public Payment getPayment() { return payment; }

    public void setOrder(Order order) { this.order = order; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    public void setPayment(Payment payment) { this.payment = payment; }
}

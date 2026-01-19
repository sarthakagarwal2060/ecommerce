package com.example.ecommerce.service;

import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.PaymentRepository;
import com.razorpay.Order;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class PaymentService {

    private final PaymentRepository repo;
    private final RazorpayService razorpayService;

    public PaymentService(PaymentRepository repo, RazorpayService razorpayService) {
        this.repo = repo;
        this.razorpayService = razorpayService;
    }

    public Payment create(String orderId, double amount) throws Exception {
        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setAmount(amount);
        payment.setStatus("PENDING");
        payment.setCreatedAt(Instant.now());

        Order razorpayOrder = razorpayService.createOrder(amount);
        payment.setRazorpayOrderId(razorpayOrder.get("id"));

        return repo.save(payment);
    }

    public Payment update(String orderId, String status, String paymentId) {
        Payment payment = repo.findByOrderId(orderId).orElseThrow();
        payment.setStatus(status);
        payment.setRazorpayPaymentId(paymentId);
        return repo.save(payment);
    }

    public Payment updateStatusByRazorpayOrderId(String razorpayOrderId, String status, String paymentId) {
        Payment payment = repo.findByRazorpayOrderId(razorpayOrderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for Razorpay Order ID: " + razorpayOrderId));
        payment.setStatus(status);
        payment.setRazorpayPaymentId(paymentId);
        return repo.save(payment);
    }
}

package com.example.ecommerce.webhook;

import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.service.OrderService;
import com.example.ecommerce.service.PaymentService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

@RestController
@RequestMapping("/api/webhooks")
public class PaymentWebhookController {

    private final PaymentService paymentService;
    private final OrderService orderService;
    private final String webhookSecret;

    public PaymentWebhookController(
            PaymentService paymentService,
            OrderService orderService,
            @Value("${razorpay.webhook.secret}") String webhookSecret
    ) {
        this.paymentService = paymentService;
        this.orderService = orderService;
        this.webhookSecret = webhookSecret;
    }

    @PostMapping("/payment")
    public void handlePaymentWebhook(
            @RequestBody PaymentWebhookRequest request,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature
    ) throws NoSuchAlgorithmException, InvalidKeyException {
        if (!verifySignature(request, signature)) {
            return;
        }

        String event = request.getEvent();
        String razorpayOrderId = request.getPayload().getPayment().getEntity().getOrderId();
        String paymentId = request.getPayload().getPayment().getEntity().getId();

        if ("payment.captured".equals(event)) {
            Payment payment = paymentService.updateStatusByRazorpayOrderId(razorpayOrderId, "SUCCESS", paymentId);
            orderService.updateStatus(payment.getOrderId(), "PAID");
        } else if ("payment.failed".equals(event)) {
            Payment payment = paymentService.updateStatusByRazorpayOrderId(razorpayOrderId, "FAILED", paymentId);
            orderService.updateStatus(payment.getOrderId(), "FAILED");
        }
    }

    private boolean verifySignature(PaymentWebhookRequest request, String signature)
            throws NoSuchAlgorithmException, InvalidKeyException {
        
        if (webhookSecret == null || webhookSecret.isEmpty() || "whsec_xxxxx".equals(webhookSecret)) {
            return true;
        }
        
        if (signature == null) {
             return false;
        }

        String body = request.toString();
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(webhookSecret.getBytes(), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] hash = mac.doFinal(body.getBytes());
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString().equals(signature);
    }
}

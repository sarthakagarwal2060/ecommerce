package com.example.ecommerce.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PaymentWebhookRequest {

    private String event;
    private Payload payload;

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public Payload getPayload() {
        return payload;
    }

    public void setPayload(Payload payload) {
        this.payload = payload;
    }

    @Override
    public String toString() {
        return "{\"event\":\"" + event + "\",\"payload\":" + payload + "}";
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Payload {
        private Payment payment;

        public Payment getPayment() {
            return payment;
        }

        public void setPayment(Payment payment) {
            this.payment = payment;
        }

        @Override
        public String toString() {
            return "{\"payment\":" + payment + "}";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Payment {
        private Entity entity;

        public Entity getEntity() {
            return entity;
        }

        public void setEntity(Entity entity) {
            this.entity = entity;
        }

        @Override
        public String toString() {
            return "{\"entity\":" + entity + "}";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Entity {
        private String id;
        @JsonProperty("order_id")
        private String orderId;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getOrderId() {
            return orderId;
        }

        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }

        @Override
        public String toString() {
            return "{\"id\":\"" + id + "\",\"order_id\":\"" + orderId + "\"}";
        }
    }
}

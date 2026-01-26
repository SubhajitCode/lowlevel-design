package org.hotelMgmt.strategy;

import org.hotelMgmt.models.Payment;

public interface PaymentStrategy {
    boolean processPayment(Payment payment);
    boolean refundPayment(Payment payment);
    String getPaymentMethodType();
}
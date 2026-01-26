package org.hotelMgmt.strategy;

import org.hotelMgmt.models.Payment;

public class CreditCardPayment implements PaymentStrategy {
    @Override
    public boolean processPayment(Payment payment) {
        System.out.println("Processing credit card payment of $" + payment.getAmount());
        payment.setTransactionId("CC" + System.currentTimeMillis());
        payment.setCompleted(true);
        return true;
    }

    @Override
    public boolean refundPayment(Payment payment) {
        if (payment.isCompleted()) {
            System.out.println("Refunding credit card payment of $" + payment.getAmount());
            payment.setCompleted(false);
            return true;
        }
        return false;
    }

    @Override
    public String getPaymentMethodType() {
        return "CREDIT_CARD";
    }
}
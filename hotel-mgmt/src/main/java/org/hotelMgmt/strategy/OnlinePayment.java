package org.hotelMgmt.strategy;

import org.hotelMgmt.models.Payment;

public class OnlinePayment implements PaymentStrategy {
    @Override
    public boolean processPayment(Payment payment) {
        System.out.println("Processing online payment of $" + payment.getAmount());
        payment.setTransactionId("ONLINE" + System.currentTimeMillis());
        payment.setCompleted(true);
        return true;
    }

    @Override
    public boolean refundPayment(Payment payment) {
        if (payment.isCompleted()) {
            System.out.println("Refunding online payment of $" + payment.getAmount());
            payment.setCompleted(false);
            return true;
        }
        return false;
    }

    @Override
    public String getPaymentMethodType() {
        return "ONLINE";
    }
}
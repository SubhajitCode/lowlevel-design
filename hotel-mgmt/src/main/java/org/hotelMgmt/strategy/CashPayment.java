package org.hotelMgmt.strategy;

import org.hotelMgmt.models.Payment;

public class CashPayment implements PaymentStrategy {
    @Override
    public boolean processPayment(Payment payment) {
        System.out.println("Processing cash payment of $" + payment.getAmount());
        payment.setCompleted(true);
        return true;
    }

    @Override
    public boolean refundPayment(Payment payment) {
        if (payment.isCompleted()) {
            System.out.println("Refunding cash payment of $" + payment.getAmount());
            payment.setCompleted(false);
            return true;
        }
        return false;
    }

    @Override
    public String getPaymentMethodType() {
        return "CASH";
    }
}
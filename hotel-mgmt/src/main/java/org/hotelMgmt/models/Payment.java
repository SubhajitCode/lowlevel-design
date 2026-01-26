package org.hotelMgmt.models;

import org.hotelMgmt.enums.PaymentMethod;
import java.time.LocalDateTime;

public class Payment {
    private String paymentId;
    private Booking booking;
    private double amount;
    private PaymentMethod paymentMethod;
    private LocalDateTime paymentTime;
    private boolean isCompleted;
    private String transactionId;

    public Payment(String paymentId, Booking booking, PaymentMethod paymentMethod) {
        this.paymentId = paymentId;
        this.booking = booking;
        this.amount = booking.getTotalAmount();
        this.paymentMethod = paymentMethod;
        this.paymentTime = LocalDateTime.now();
        this.isCompleted = false;
    }

    public String getPaymentId() { return paymentId; }
    public Booking getBooking() { return booking; }
    public double getAmount() { return amount; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public LocalDateTime getPaymentTime() { return paymentTime; }
    public boolean isCompleted() { return isCompleted; }
    public String getTransactionId() { return transactionId; }

    public void setCompleted(boolean completed) { 
        this.isCompleted = completed; 
        if (completed) {
            this.transactionId = "TXN" + System.currentTimeMillis();
        }
    }

    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    @Override
    public String toString() {
        return "Payment{" +
                "paymentId='" + paymentId + '\'' +
                ", bookingId=" + booking.getBookingId() +
                ", amount=" + amount +
                ", paymentMethod=" + paymentMethod +
                ", isCompleted=" + isCompleted +
                (transactionId != null ? ", transactionId='" + transactionId + '\'' : "") +
                '}';
    }
}
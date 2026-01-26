package org.hotelMgmt.service;

import org.hotelMgmt.singleton.HotelService;
import org.hotelMgmt.strategy.PaymentStrategy;
import org.hotelMgmt.strategy.CashPayment;
import org.hotelMgmt.strategy.CreditCardPayment;
import org.hotelMgmt.strategy.OnlinePayment;
import org.hotelMgmt.models.Payment;
import org.hotelMgmt.models.Booking;
import org.hotelMgmt.enums.PaymentMethod;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class PaymentService {
    private final HotelService hotelService;

    public PaymentService(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    public PaymentStrategy getPaymentStrategy(PaymentMethod method) {
        return switch (method) {
            case CASH -> new CashPayment();
            case CREDIT_CARD -> new CreditCardPayment();
            case ONLINE -> new OnlinePayment();
        };
    }

    public Payment createPayment(String bookingId, PaymentMethod paymentMethod) {
        Booking booking = hotelService.getBooking(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found");
        }

        String paymentId = "PAY" + UUID.randomUUID().toString().substring(0, 8);
        Payment payment = new Payment(paymentId, booking, paymentMethod);

        PaymentStrategy strategy = getPaymentStrategy(paymentMethod);
        if (strategy.processPayment(payment)) {
            payments.add(payment);
            return payment;
        } else {
            throw new RuntimeException("Payment processing failed");
        }
    }

    public boolean processRefund(String paymentId) {
        Payment payment = findPayment(paymentId);
        if (payment == null) {
            return false;
        }

        PaymentStrategy strategy = getPaymentStrategy(payment.getPaymentMethod());
        return strategy.refundPayment(payment);
    }

    public Payment findPayment(String paymentId) {
        List<Payment> allPayments = getAllPayments();
        return allPayments.stream()
                .filter(payment -> payment.getPaymentId().equals(paymentId))
                .findFirst()
                .orElse(null);
    }

    public List<Payment> getPaymentsByBooking(String bookingId) {
        return payments.stream()
                .filter(payment -> payment.getBooking().getBookingId().equals(bookingId))
                .collect(Collectors.toList());
    }

    public List<Payment> getCompletedPayments() {
        return getAllPayments().stream()
                .filter(Payment::isCompleted)
                .collect(Collectors.toList());
    }

    public List<Payment> getPaymentsByMethod(PaymentMethod method) {
        return getAllPayments().stream()
                .filter(payment -> payment.getPaymentMethod().equals(method))
                .collect(Collectors.toList());
    }

    private List<Payment> payments = new ArrayList<>();
    
    private List<Payment> getAllPayments() {
        return new ArrayList<>(payments);
    }

    public double getTotalRevenue() {
        return getCompletedPayments().stream()
                .mapToDouble(Payment::getAmount)
                .sum();
    }

    public void printPaymentReport() {
        System.out.println("=== Payment Report ===");
        List<Payment> allPayments = getAllPayments();
        System.out.println("Total Payments: " + allPayments.size());
        
        long completed = allPayments.stream().filter(Payment::isCompleted).count();
        System.out.println("Completed Payments: " + completed);
        System.out.println("Pending Payments: " + (allPayments.size() - completed));
        
        System.out.println("Total Revenue: $" + getTotalRevenue());
        
        long cash = allPayments.stream().filter(p -> p.getPaymentMethod().equals(PaymentMethod.CASH)).count();
        long credit = allPayments.stream().filter(p -> p.getPaymentMethod().equals(PaymentMethod.CREDIT_CARD)).count();
        long online = allPayments.stream().filter(p -> p.getPaymentMethod().equals(PaymentMethod.ONLINE)).count();
        
        System.out.println("Cash Payments: " + cash);
        System.out.println("Credit Card Payments: " + credit);
        System.out.println("Online Payments: " + online);
        System.out.println("=======================");
    }
}
package org.stock;

import org.stock.models.Account;
import org.stock.models.OrderType;
import org.stock.models.Stock;
import org.stock.services.StockMarketEngine;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Main {
    public static void main(String[] args) {


        List<Account> accounts =List.of(new Account("sbarh",100.0, new ConcurrentHashMap<>(Map.of(new Stock("AAPL"),10))),new Account("pbarh",100.0, new ConcurrentHashMap<>(Map.of(new Stock("AAPL"),10))));


        StockMarketEngine engine = new StockMarketEngine(accounts);

        Thread engineThread = new Thread(engine,"Engine Thread");
        Thread orderThread = new Thread(() -> {
            // Test cases for order functionality
            try {
                // Test case 1: Valid buy order
                System.out.println("Test 1: Placing buy order...");
                engine.order("sbarh", OrderType.BUY, "AAPL", 5,"100");
                Thread.sleep(1000);

                // Test case 2: Valid sell order
                System.out.println("Test 2: Placing sell order...");
                engine.order("pbarh", OrderType.SELL, "AAPL", 5,"50");
                Thread.sleep(1000);

                // Test case 3: Invalid order with null type
                System.out.println("Test 3: Testing null order type...");
                engine.order("sbarh", OrderType.BUY, "MSFT", 5,"25");
                Thread.sleep(1000);

                // Test case 4: Zero quantity
                System.out.println("Test 4: Testing zero quantity...");
                engine.order("pbarh", OrderType.BUY, "TSLA", 5,"0");
                Thread.sleep(1000);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Order thread interrupted");
            } catch (Exception e) {
                System.out.println("Error in order thread: " + e.getMessage());
            }
        }, "Order Thread");

        engineThread.start();
        orderThread.start();

        try {
            engineThread.join();
            orderThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
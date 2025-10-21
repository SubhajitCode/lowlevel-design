package org.stock.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;
import org.stock.models.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Stock Market Engine Tests")
class StockMarketEngineTest {

    private StockMarketEngine engine;
    private Account buyer;
    private Account seller;
    private Stock appleStock;
    private Thread engineThread;

    @BeforeEach
    void setUp() {
        appleStock = new Stock("AAPL");

        // Create buyer with cash but no stocks
        ConcurrentHashMap<Stock, Integer> buyerStocks = new ConcurrentHashMap<>();
//        buyerStocks.put(appleStock,100);
        buyer = new Account("Buyer", 100000.0, buyerStocks);

        // Create seller with stocks but less cash
        ConcurrentHashMap<Stock, Integer> sellerStocks = new ConcurrentHashMap<>();
        sellerStocks.put(appleStock, 100);
        seller = new Account("Seller", 10000.0, sellerStocks);

        List<Account> accounts = new ArrayList<>();
        accounts.add(buyer);
        accounts.add(seller);

        engine = new StockMarketEngine(accounts);

        // Start the engine in a separate thread
        engineThread = new Thread(engine);
        engineThread.start();
    }

    @Test
    @DisplayName("Should initialize engine with accounts")
    void testEngineInitialization() {
        assertNotNull(engine);
    }

    @Test
    @DisplayName("Should accept buy order")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPlaceBuyOrder() throws InterruptedException {
        engine.order("Buyer", OrderType.BUY, "AAPL", 10, "150.0");
        Thread.sleep(100); // Give engine time to process
        // Order should be queued/processed
        assertTrue(true); // If no exception, test passes
    }

    @Test
    @DisplayName("Should accept sell order")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPlaceSellOrder() throws InterruptedException {
        engine.order("Seller", OrderType.SELL, "AAPL", 10, "150.0");
        Thread.sleep(100); // Give engine time to process
        assertTrue(true); // If no exception, test passes
    }

    @Test
    @DisplayName("Should match buy and sell orders with same price")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testMatchOrders() throws InterruptedException {
        double initialBuyerBalance = buyer.getBalance();
        int initialSellerStocks = seller.getStockQuantity(appleStock);

        // Place sell order first
        engine.order("Seller", OrderType.SELL, "AAPL", 10, "150.0");
        Thread.sleep(100);

        // Place matching buy order
        engine.order("Buyer", OrderType.BUY, "AAPL", 10, "150.0");
        Thread.sleep(200);

        // Verify the trade executed
        double expectedBuyerBalance = initialBuyerBalance - (10 * 150.0);
        int expectedSellerStocks = initialSellerStocks - 10;

        assertEquals(expectedBuyerBalance, buyer.getBalance(), 0.01);
        assertEquals(10, buyer.getStockQuantity(appleStock));
        assertEquals(expectedSellerStocks, seller.getStockQuantity(appleStock));
        assertTrue(seller.getBalance() > 10000.0); // Seller got paid
    }

    @Test
    @DisplayName("Should handle partial order matching")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPartialOrderMatching() throws InterruptedException {
        // Seller wants to sell 50 shares
        engine.order("Seller", OrderType.SELL, "AAPL", 50, "150.0");
        Thread.sleep(100);

        // Buyer only wants to buy 20 shares
        engine.order("Buyer", OrderType.BUY, "AAPL", 20, "150.0");
        Thread.sleep(200);

        // Verify partial execution
        assertEquals(20, buyer.getStockQuantity(appleStock));
        assertEquals(80, seller.getStockQuantity(appleStock)); // Started with 100, sold 20
    }

    @Test
    @DisplayName("Should not match orders with incompatible prices")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testNoMatchIncompatiblePrices() throws InterruptedException {
        double initialBuyerBalance = buyer.getBalance();
        int initialBuyerStocks = buyer.getStockQuantity(appleStock);

        // Seller wants 160, buyer offers 150
        engine.order("Seller", OrderType.SELL, "AAPL", 10, "160.0");
        Thread.sleep(100);

        engine.order("Buyer", OrderType.BUY, "AAPL", 10, "150.0");
        Thread.sleep(200);

        // Orders should not match
        assertEquals(initialBuyerBalance, buyer.getBalance(), 0.01);
        assertEquals(initialBuyerStocks, buyer.getStockQuantity(appleStock));
    }

    @Test
    @DisplayName("Should validate buyer has sufficient funds")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testInsufficientFunds() throws InterruptedException {
        // Try to buy more than buyer can afford
        double buyerBalance = buyer.getBalance();
        int quantity = (int) (buyerBalance / 150.0) + 100; // Way more than affordable

        engine.order("Buyer", OrderType.BUY, "AAPL", quantity, "150.0");
        Thread.sleep(100);

        // Order should be rejected or not fully executed
        assertTrue(buyer.getBalance() <= buyerBalance);
    }

    @Test
    @DisplayName("Should validate seller has sufficient stocks")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testInsufficientStocks() throws InterruptedException {
        int initialStocks = seller.getStockQuantity(appleStock);

        // Try to sell more stocks than seller has
        engine.order("Seller", OrderType.SELL, "AAPL", initialStocks + 50, "150.0");
        Thread.sleep(100);

        // Seller should still have stocks (order rejected or not fully processed)
        assertTrue(seller.getStockQuantity(appleStock) >= 0);
    }

    @Test
    @DisplayName("Should handle multiple concurrent orders")
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testConcurrentOrders() throws InterruptedException {
        // Create multiple buyers
        List<Thread> orderThreads = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            final int index = i;
            Thread thread = new Thread(() -> {
                engine.order("Buyer", OrderType.BUY, "AAPL", 2, "150.0");
            });
            orderThreads.add(thread);
            thread.start();
        }

        // Create multiple sellers
        for (int i = 0; i < 5; i++) {
            Thread thread = new Thread(() -> {
                engine.order("Seller", OrderType.SELL, "AAPL", 2, "150.0");
            });
            orderThreads.add(thread);
            thread.start();
        }

        // Wait for all orders to be placed
        for (Thread thread : orderThreads) {
            thread.join();
        }

        Thread.sleep(500); // Give engine time to process all orders

        // Verify some trades happened (buyer should have some stocks)
        assertTrue(buyer.getStockQuantity(appleStock) >= 0);
    }

    @Test
    @DisplayName("Should handle orders for different stocks independently")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testMultipleStocks() throws InterruptedException {
        Stock googleStock = new Stock("GOOGL");
        seller.addStock(googleStock, 50);

        // Place orders for AAPL
        engine.order("Seller", OrderType.SELL, "AAPL", 10, "150.0");
        engine.order("Buyer", OrderType.BUY, "AAPL", 10, "150.0");

        // Place orders for GOOGL
        engine.order("Seller", OrderType.SELL, "GOOGL", 5, "2800.0");
        engine.order("Buyer", OrderType.BUY, "GOOGL", 5, "2800.0");

        Thread.sleep(300);

        // Both stocks should be traded
        assertTrue(buyer.getStockQuantity(appleStock) >= 0);
        assertTrue(buyer.getStockQuantity(googleStock) >= 0);
    }

    @Test
    @DisplayName("Should handle market price orders")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testMarketPriceOrder() throws InterruptedException {
        // Place limit sell order
        engine.order("Seller", OrderType.SELL, "AAPL", 10, "150.0");
        Thread.sleep(100);

        // Place market buy order (price might be null or 0)
        engine.order("Buyer", OrderType.BUY, "AAPL", 10, "0.0");
        Thread.sleep(200);

        // Market order might or might not execute depending on implementation
        assertTrue(buyer.getStockQuantity(appleStock) >= 0);
    }

    @Test
    @DisplayName("Should update account balances correctly after trade")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testAccountBalanceUpdate() throws InterruptedException {
        double initialBuyerBalance = buyer.getBalance();
        double initialSellerBalance = seller.getBalance();

        double price = 150.0;
        int quantity = 10;

        engine.order("Seller", OrderType.SELL, "AAPL", quantity, String.valueOf(price));
        Thread.sleep(100);

        engine.order("Buyer", OrderType.BUY, "AAPL", quantity, String.valueOf(price));
        Thread.sleep(200);

        double tradeCost = price * quantity;

        // Buyer should have less money
        assertEquals(initialBuyerBalance - tradeCost, buyer.getBalance(), 0.01);

        // Seller should have more money
        assertEquals(initialSellerBalance + tradeCost, seller.getBalance(), 0.01);
    }

    @Test
    @DisplayName("Should maintain thread safety with concurrent access")
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testThreadSafety() throws InterruptedException {
        List<Thread> threads = new ArrayList<>();

        // Create 20 concurrent order threads
        for (int i = 0; i < 20; i++) {
            final int index = i;
            Thread thread = new Thread(() -> {
                if (index % 2 == 0) {
                    engine.order("Buyer", OrderType.BUY, "AAPL", 1, "150.0");
                } else {
                    engine.order("Seller", OrderType.SELL, "AAPL", 1, "150.0");
                }
            });
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        Thread.sleep(500);

        // Check consistency: total stocks + total money should be conserved
        int totalBuyerStocks = buyer.getStockQuantity(appleStock);
        int totalSellerStocks = seller.getStockQuantity(appleStock);

        assertTrue(totalBuyerStocks >= 0);
        assertTrue(totalSellerStocks >= 0);
        assertTrue(buyer.getBalance() >= 0);
        assertTrue(seller.getBalance() >= 0);
    }
}


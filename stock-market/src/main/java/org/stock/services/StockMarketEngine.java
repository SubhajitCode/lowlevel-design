package org.stock.services;

import org.stock.models.Account;
import org.stock.models.Order;
import org.stock.models.OrderType;
import org.stock.models.Stock;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;

import static org.stock.models.OrderType.BUY;
import static org.stock.models.OrderType.SELL;

public class StockMarketEngine implements Runnable {
    BlockingQueue<Order> orderQueue;
    Map<Stock, Set<Order>> orderMap;
    Map<String, Account> book;

    public StockMarketEngine(List<Account> accounts) {
        orderQueue = new LinkedBlockingDeque<>();
        orderMap = new ConcurrentHashMap<>();
        book = new ConcurrentHashMap<>();
        for (Account account : accounts) {
            book.put(account.getName(),account);
        }
    }

    public void order(String accName,OrderType orderType,String stockSymbol,Integer quantity,String price){
        Order order = new Order(new Stock(stockSymbol), orderType,Double.parseDouble(price),accName,quantity);
        try {
            orderQueue.put(order);
        } catch (InterruptedException e) {
            System.out.println("Interrupted");
        }
    }

    @Override
    public void run() {
        try {
            while (true) {
                var order = orderQueue.take();
                if (order.orderType().equals(OrderType.STOP)) {
                    System.out.println("finishing the operation");
                    break;
                }
                consumeOrder(order);
                System.out.printf("consumed order %s%n  map state is %s%n book state is %s%n",order,orderMap,book);

            }
        } catch (InterruptedException ex) {
            System.out.println("Interrupted");
            Thread.currentThread().interrupt();
        }

    }

    private void consumeOrder(Order order) {
        orderMap.compute(order.stock(), (var _, var oldVal) -> {
            if (oldVal != null) {
                switch (order.orderType()) {
                    case BUY -> {
                        for (Order oldOrder : oldVal) {
                            if (oldOrder.orderType().equals(SELL)) {
                                if (order.price() >= oldOrder.price()) {
                                    buyAndSellOrder(order,oldOrder);
                                }
                            }
                        }
                        return oldVal.isEmpty() ? null : oldVal;
                    }
                    case SELL -> {
                        for (Order oldOrder : oldVal) {
                            if (oldOrder.orderType().equals(BUY)) {
                                if (order.price() <= oldOrder.price()) {
                                    buyAndSellOrder(oldOrder,order);
                                }
                            }
                        }
                        return oldVal.isEmpty() ? null : oldVal;
                    }
                    case null, default -> {
                        System.out.println("Shouldnt reach here");
                    }
                }
                return oldVal;
            }else{
                Set<Order> set = ConcurrentHashMap.newKeySet();
                set.add(order);
                return set;
            }
        });
    }

    private synchronized void  buyAndSellOrder(Order buy,Order sell) {
        //Check for conditions
        //buy condition
        int quantity = Integer.min( buy.quantity(),sell.quantity());
        if (book.get(buy.name()).getBalance() <= sell.price()){
            System.out.println("Insufficient balance");
            return;
        }
        quantity = Integer.min(quantity, (int) (book.get(buy.name()).getBalance()/ sell.price()));
        if(book.get(sell.name()).getStockQuantity(buy.stock())< 1){
            System.out.printf("Insufficient stocks order: %s account: %s %n",sell,book.get(sell.name()));
            return;
        }
        quantity = Integer.min(quantity,book.get(sell.name()).getStockQuantity(buy.stock()));
        int finalQuantity = quantity;
        System.out.printf("%s is buying stock %s from %s of quantity %d%n",buy.name(),buy.stock(),sell.name(),finalQuantity);
        orderMap.computeIfPresent(buy.stock(),(key,oldSet)->{
            oldSet.remove(buy);
            oldSet.remove(sell);
            if(buy.quantity() > finalQuantity){
                oldSet.add(new Order(buy,buy.quantity()-finalQuantity));
            }
            if(sell.quantity() > finalQuantity){
                oldSet.add(new Order(sell, sell.quantity()-finalQuantity)) ;
            }
           if (oldSet.isEmpty())
               return null;
           return oldSet;

        });
        book.computeIfPresent(buy.name(), (_, val) -> {
            if (val.getStocks() == null) {
                val.setStocks(new ConcurrentHashMap<>());
            }
            val.addStock(buy.stock(), finalQuantity);
            val.setBalance(val.getBalance()- sell.price()*finalQuantity);
            return val;
        });
        book.computeIfPresent(sell.name(), (_, val) -> {
            val.removeStock(sell.stock(),finalQuantity);
            val.setBalance(val.getBalance()+sell.price()*finalQuantity);
            return val;
        });
    }
}

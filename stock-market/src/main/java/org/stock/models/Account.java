package org.stock.models;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class Account {
    private volatile Double balance;
    private ConcurrentHashMap<Stock,Integer> stocks;
    private final String name;

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public Set<Map.Entry<Stock, Integer>> getStocks() {
        return stocks.entrySet();
    }

    public void setStocks(ConcurrentHashMap<Stock,Integer> stocks) {
        this.stocks = stocks;
    }

    public void addStock(Stock stock,Integer quantity){
        stocks.compute(stock,(key,val)->{
            if(val==null){
                val = 0;
            }
            val+=quantity;
            return val;
        });
    }
    public  void removeStock(Stock stock,Integer quantity){
        stocks.computeIfPresent(stock,(key,val)->{

            if(val-quantity >0){
                return val-quantity;
            }
            else{
                return val;
            }
        });
    }

    public Account(String name, Double balance, ConcurrentHashMap<Stock,Integer> stocks) {
        this.balance = balance;
        this.name=name;
        this.stocks = stocks;
    }

    public String getName(){
        return name;
    }

    @Override
    public String toString() {
        return "Account{" +
                "balance=" + balance +
                ", stocks=" + stocks +
                ", name='" + name + '\'' +
                '}';
    }

    public Integer getStockQuantity(Stock stock) {
        return stocks.getOrDefault(stock,0);
    }
}

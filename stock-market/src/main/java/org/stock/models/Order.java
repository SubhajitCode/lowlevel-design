package org.stock.models;

public record Order(Stock stock,OrderType orderType, Double price,String name,Integer quantity) {
    public Order(Order order, Integer quantity){
         this(order.stock(),order.orderType(), order.price(), order.name(), quantity);
    }
}

package org.amazon.shopping.service;

import org.amazon.shopping.models.Order;

public class OrderService {
    private OrderService(){}

    private static class OrderServiceHelper{
        private static final OrderService INSTANCE = new OrderService();
    }

    public static OrderService getInstance(){
        return OrderServiceHelper.INSTANCE;
    }
    public void placeOrder(Order order){

    }
}

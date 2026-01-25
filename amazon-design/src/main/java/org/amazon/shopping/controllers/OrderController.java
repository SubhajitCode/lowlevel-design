package org.amazon.shopping.controllers;

import org.amazon.shopping.models.Order;
import org.amazon.shopping.models.User;
import org.amazon.shopping.service.OrderService;

public class OrderController {
    User user;
    public OrderController(User user){
        this.user=user;
    }
    OrderService orderService=OrderService.getInstance();
    public void placeOrder(Order order){
        orderService.placeOrder(order);
    }
}

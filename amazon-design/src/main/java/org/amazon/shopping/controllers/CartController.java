package org.amazon.shopping.controllers;

import org.amazon.shopping.models.Order;
import org.amazon.shopping.models.ProductDetails;
import org.amazon.shopping.models.User;
import org.amazon.shopping.service.CartService;

public class CartController {
    User user;
    public CartController(User user){
        this.user = user;
    }
    CartService cartService= CartService.getInstance();
    public void addToCart( ProductDetails productDetails){
        cartService.addToCart(user,productDetails);
    }
    public Order checkOut(){
        return cartService.checkOut(user);
    }
}

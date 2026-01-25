package org.amazon.shopping.service;

import org.amazon.shopping.models.Cart;
import org.amazon.shopping.models.Order;
import org.amazon.shopping.models.ProductDetails;
import org.amazon.shopping.models.User;
import java.util.HashMap;
import java.util.Map;

public class CartService {
    Map<User, Cart> cartMap;
    private CartService(){
        cartMap = new HashMap<>();
    }
    private static class CartServiceHelper{
        public static CartService cartService = new CartService();
    }

    public static CartService getInstance(){
        return CartServiceHelper.cartService;
    }
    public void addToCart(User user,ProductDetails productDetails){
        cartMap.compute(user,((_, cart) -> {
            if(cart==null){
                return new Cart(user,new HashMap<>(Map.of(productDetails.sku(),productDetails.quantity())));
            }else {
                cart.addItem(productDetails);
                return cart;
            }
        }));
    }
    public Double getCartValue(User user){
        return cartMap.get(user)==null?0.0:cartMap.get(user).getTotalValue();
    }

    public Order checkOut(User user){
        return  cartMap.get(user)==null?null :cartMap.get(user).createOrder();
    }
}

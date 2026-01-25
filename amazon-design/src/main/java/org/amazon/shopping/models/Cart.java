package org.amazon.shopping.models;

import java.util.List;
import java.util.Map;

import static org.amazon.shopping.models.OrderStatus.NEW;

public class Cart {
    private final User user;
    private final Map<SKU,Integer> items;
    public Cart(User user, Map<SKU, Integer> items){
        this.user=user;
        this.items=items;
    }
    public void addItem(ProductDetails productDetails){
        items.put(productDetails.sku(),productDetails.quantity());
    }
    public Double getTotalValue(){
        return items.entrySet().stream().map(entry->entry.getKey().price()*entry.getValue()).reduce(Double::sum).orElse(0.0);
    }

    public Order createOrder(){
        var productList = items.entrySet().stream().map(entry-> new ProductDetails(entry.getKey(),entry.getValue())).toList();
        return new Order(user,productList,NEW);
    }

}

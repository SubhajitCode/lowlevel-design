package org.amazon.shopping.service;

import org.amazon.shopping.models.ProductDetails;
import org.amazon.shopping.models.SKU;

import java.util.*;

public class InventoryService {
    private InventoryService(){}
    private static class InventoryServiceHelper{
        public static InventoryService INSTANCE = new InventoryService();
    }

    public static InventoryService getInstance(){
        return InventoryServiceHelper.INSTANCE;
    }

    Map<SKU,Integer> inventory= new HashMap<>();
    public void addToInventory(Map<SKU,Integer> items){
        inventory.putAll(items);
    }
    public Set<SKU> getAllInventory(){
        return  inventory.keySet();
    }
    public ProductDetails getProductDetails(SKU sku){
        var quantity = inventory.getOrDefault(sku,0);
        return  new ProductDetails(sku, quantity);
    }
}

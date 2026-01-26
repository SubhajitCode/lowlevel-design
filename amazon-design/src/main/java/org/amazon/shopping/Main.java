package org.amazon.shopping;

import org.amazon.shopping.controllers.CartController;
import org.amazon.shopping.controllers.OrderController;
import org.amazon.shopping.controllers.SearchController;
import org.amazon.shopping.models.*;
import org.amazon.shopping.service.InventoryService;

import java.util.List;
import java.util.Map;
public class Main {
    public static void main(String[] args) {
        InventoryService inventoryService = InventoryService.getInstance();
        User user = new User("Subhajit");
        CartController cartController= new CartController(user);
        inventoryService.addToInventory(Map.of(
                new SKU(new Product("1", "APPLE Computer", "metadata", ProductCategory.ELECTRONICS), "Amazon", 100.0), 10,
                new SKU(new Product("2", "PC Computer", "metadata", ProductCategory.ELECTRONICS), "Amazon", 90.00), 10
        ));

        SearchController searchController = new SearchController();
        var skus = searchController.search("APPLE", List.of(ProductCategory.FASHION, ProductCategory.ELECTRONICS), 110.0);
        System.out.printf("found Skus : %s%n", skus);
        var productDetails = skus.stream().map(sku -> new ProductDetails(sku,5)).toList();
        for (ProductDetails productDetail : productDetails) {
            cartController.addToCart(productDetail);
        }
        Order order = cartController.checkOut();
        System.out.printf("Placed order %s%n",order);
        OrderController orderController = new OrderController(user);
        orderController.placeOrder(order);

    }
}
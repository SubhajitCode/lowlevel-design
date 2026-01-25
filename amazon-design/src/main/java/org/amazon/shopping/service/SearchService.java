package org.amazon.shopping.service;

import org.amazon.shopping.models.ProductCategory;
import org.amazon.shopping.models.ProductDetails;
import org.amazon.shopping.models.SKU;

import java.util.Collection;
import java.util.List;

public class SearchService {
    InventoryService inventoryService = InventoryService.getInstance();

    private SearchService(){}
    private static class SearchServiceHelper{
        public static final  SearchService  INSTANCE    =  new SearchService();
    }

    public static SearchService getInstance(){
        return SearchServiceHelper.INSTANCE;
    }

    public List<SKU> search(String productName, Collection<ProductCategory> categories,Double priceLimit){
        return inventoryService.getAllInventory().stream().filter(sku->sku.product().title().contains(productName))
                .filter(sku-> categories.contains(sku.product().category()))
                .filter(sku -> sku.price()< priceLimit).toList();
    }

    public ProductDetails getProductDetails(SKU sku){
        return inventoryService.getProductDetails(sku);
    }
}

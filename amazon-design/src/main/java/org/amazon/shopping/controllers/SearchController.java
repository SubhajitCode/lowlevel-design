package org.amazon.shopping.controllers;

import org.amazon.shopping.models.ProductCategory;
import org.amazon.shopping.models.SKU;
import org.amazon.shopping.service.SearchService;

import java.util.Collection;
import java.util.List;

public class SearchController {
    private final SearchService searchService =  SearchService.getInstance();
    public List<SKU> search(String productName, Collection<ProductCategory> categories, Double priceLimit){
        return  searchService.search(productName,categories,priceLimit);
    }
}

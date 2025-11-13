package com.example.retailer.service;

import com.example.retailer.model.Product;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    public Product getProductDetails(String itemId) {
        return new Product("Apple", "iPhone", 1000.0);
    }

}

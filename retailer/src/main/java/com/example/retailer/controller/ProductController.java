package com.example.retailer.controller;

import com.example.retailer.model.Product;
import com.example.retailer.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/products/{id}")
    public Product getItemDetails(@PathVariable(value = "id") String itemId) {
        return productService.getProductDetails(itemId);
    }

}

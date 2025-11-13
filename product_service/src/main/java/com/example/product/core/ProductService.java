package com.example.product.core;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ProductService {
    public Product getProductDetail() {
        return new RestTemplate().getForObject("http://localhost:8088/products/1009", Product.class);
    }
}

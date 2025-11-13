package com.example.product.model;

import lombok.Data;

@Data
public class ProductUpdateRequest {

    private String brand;  // optional
    private String name;   // optional
    private Double price;  // optional
}

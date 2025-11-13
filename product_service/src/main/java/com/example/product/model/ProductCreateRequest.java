package com.example.product.model;

import lombok.Data;

@Data
public class ProductCreateRequest {

    private String brand;
    private String name;
    private Double price;
}

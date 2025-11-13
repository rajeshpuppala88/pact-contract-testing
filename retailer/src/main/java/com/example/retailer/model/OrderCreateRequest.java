package com.example.retailer.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderCreateRequest {

    private String customerId;
    private String customer;
    private Double total;
    private Integer noOfItems;
}

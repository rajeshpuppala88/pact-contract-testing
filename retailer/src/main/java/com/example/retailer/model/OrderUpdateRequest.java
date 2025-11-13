package com.example.retailer.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderUpdateRequest {

    private String customerId;   // optional
    private String customer;     // optional
    private Double total;        // optional
    private Integer noOfItems;   // optional
}

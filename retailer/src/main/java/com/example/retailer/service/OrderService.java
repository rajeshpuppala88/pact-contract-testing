package com.example.retailer.service;

import com.example.retailer.model.Order;
import com.example.retailer.model.OrderCreateRequest;
import com.example.retailer.model.OrderUpdateRequest;
import com.example.retailer.model.OrdersResponse;
import lombok.Getter;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@Getter
public class OrderService {

    // flags to simulate error scenarios in provider verification @State methods
    private boolean crashOnRead;
    private boolean crashOnList;
    private boolean crashOnCreate;
    private boolean crashOnUpdate;

    // -------------------------------------------------------------------------
    // Data methods that match your consumer expectations
    // -------------------------------------------------------------------------

    // GET /orders/{id} – happy path id=79, 404 for others (like 999)
    public Order getOrderById(String orderId) {
        if ("79".equals(orderId)) {
            Order o = new Order();
            o.setOrderId("79");
            o.setCustomerId("C12345");
            o.setCustomer("John");
            o.setTotal(2000.0);
            o.setNoOfItems(3);
            return o;
        }

        // Pact 404 case for id=999 (controller handles 404 + error body)
        if ("999".equals(orderId)) {
            return null;
        }

        // any other id – treat as not found
        return null;
    }

    // GET /orders?customerId=...
    public OrdersResponse getOrdersByCustomerId(String customerId) {
        // Pact happy path: customerId = "C12345" → at least one order
        Order o = new Order();
        o.setOrderId("79");
        o.setCustomerId("C12345");
        o.setCustomer("John");
        o.setTotal(2000.0);
        o.setNoOfItems(3);

        OrdersResponse response = new OrdersResponse();
        response.setOrders(Collections.singletonList(o));
        return response;
    }

    // POST /orders – happy path, echo + orderId="79"
    public Order createOrder(OrderCreateRequest req) {
        Order o = new Order();
        o.setOrderId("79");
        o.setCustomerId(req.getCustomerId());
        o.setCustomer(req.getCustomer());
        o.setTotal(req.getTotal());
        o.setNoOfItems(req.getNoOfItems());
        return o;
    }

    // PUT /orders/{id}
    public Order updateOrder(String orderId, OrderUpdateRequest req) {
        // Pact 404 case: 999
        if ("999".equals(orderId)) {
            return null;
        }

        Order o = new Order();
        o.setOrderId(orderId);
        o.setCustomerId("C12345");
        o.setCustomer("John");
        o.setTotal(req.getTotal());
        o.setNoOfItems(req.getNoOfItems());
        return o;
    }
}

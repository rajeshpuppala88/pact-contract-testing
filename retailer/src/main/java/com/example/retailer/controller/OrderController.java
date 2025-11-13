package com.example.retailer.controller;

import com.example.retailer.model.*;
import com.example.retailer.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // -------------------------------------------------------------------------
    // GET /orders/{id}
    // -------------------------------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable("id") String orderId) {

        // 400 – invalid format (matches pactGetOrder400)
        if (!orderId.matches("\\d+")) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(
                            "BAD_REQUEST",
                            "orderId must be numeric"
                    ));
        }

        // 500 – for pactGetOrder500 ("Server crash while reading order")
        if (orderService.isCrashOnRead()) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(
                            "INTERNAL_SERVER_ERROR",
                            "Unexpected error"
                    ));
        }

        Order order = orderService.getOrderById(orderId);

        // 404 – pactGetOrder404 message: "Order not found for id 999"
        if (order == null) {
            String msg = "Order not found for id " + orderId;
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("NOT_FOUND", msg));
        }

        // 200 – pactGetOrder200
        return ResponseEntity.ok(order);
    }

    // -------------------------------------------------------------------------
    // GET /orders?customerId=...
    // -------------------------------------------------------------------------
    @GetMapping
    public ResponseEntity<?> getOrdersByCustomerId(
            @RequestParam(value = "customerId", required = false) String customerId) {

        // 400 – pactGetOrdersByCustomer400 (customerId=null)
        if (customerId == null || "null".equals(customerId)) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(
                            "BAD_REQUEST",
                            "customerId is required"
                    ));
        }

        // 500 – pactGetOrdersByCustomer500
        if (orderService.isCrashOnList()) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(
                            "INTERNAL_SERVER_ERROR",
                            "Unexpected error"
                    ));
        }

        // 200 – pactGetOrdersByCustomer200
        OrdersResponse response = orderService.getOrdersByCustomerId(customerId);
        return ResponseEntity.ok(response);
    }

    // -------------------------------------------------------------------------
    // POST /orders
    // -------------------------------------------------------------------------
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody OrderCreateRequest request) {

        // 400 – pactCreateOrder400 ("customerId is mandatory")
        if (request.getCustomerId() == null || request.getCustomerId().trim().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(
                            "BAD_REQUEST",
                            "customerId is mandatory"
                    ));
        }

        // 500 – pactCreateOrder500
        if (orderService.isCrashOnCreate()) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(
                            "INTERNAL_SERVER_ERROR",
                            "Unexpected error occurred while creating order"
                    ));
        }

        // 201 – pactCreateOrder201
        Order created = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // -------------------------------------------------------------------------
    // PUT /orders/{id}
    // -------------------------------------------------------------------------
    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrder(@PathVariable("id") String orderId,
                                         @RequestBody OrderUpdateRequest request) {

        // 400 – pactPatchOrder400: empty body {} → total == null
        if (request.getTotal() == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(
                            "BAD_REQUEST",
                            "Invalid field value for total"
                    ));
        }

        // 500 – pactPatchOrder500
        if (orderService.isCrashOnUpdate()) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(
                            "INTERNAL_SERVER_ERROR",
                            "Unexpected error occurred while updating order"
                    ));
        }

        // 404 – pactPatchOrder404 for id=999
        Order updated = orderService.updateOrder(orderId, request);
        if (updated == null) {
            String msg = "Order not found for id " + orderId;
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("NOT_FOUND", msg));
        }

        // 200 – pactPutOrder200
        return ResponseEntity.ok(updated);
    }
}

package com.example.retailer.pacts.provider;

import au.com.dius.pact.provider.junit.Consumer;
import au.com.dius.pact.provider.junit.Provider;
import au.com.dius.pact.provider.junit.State;
import au.com.dius.pact.provider.junit.loader.PactBroker;
import au.com.dius.pact.provider.junit.target.Target;
import au.com.dius.pact.provider.junit.target.TestTarget;
import au.com.dius.pact.provider.spring.SpringRestPactRunner;
import au.com.dius.pact.provider.spring.target.SpringBootHttpTarget;

import com.example.retailer.model.Order;
import com.example.retailer.model.OrderCreateRequest;
import com.example.retailer.model.OrderUpdateRequest;
import com.example.retailer.model.OrdersResponse;
import com.example.retailer.service.OrderService;

import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRestPactRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@Provider("retailer")
@Consumer("order")
@PactBroker(host = "localhost", port = "9292")
public class OrderPactTests {

    @TestTarget
    public final Target target = new SpringBootHttpTarget();

    // This mock replaces the real RetailerService bean and is injected
    // into RetailerController automatically by Spring.
    @MockBean
    private OrderService orderService;

    // -------------------------------------------------------------------------
    //  GET /orders/{id} – 200 OK
    //  given("Order exists for id 79")
    // -------------------------------------------------------------------------
    @State("Order exists for id 79")
    public void stateOrderExists79() {
        Order o = new Order();
        o.setOrderId("79");
        o.setCustomerId("C12345");
        o.setCustomer("John");
        o.setTotal(2000.0);
        o.setNoOfItems(3);

        // no crash
        when(orderService.isCrashOnRead()).thenReturn(false);
        when(orderService.getOrderById("79")).thenReturn(o);
    }

    // -------------------------------------------------------------------------
    //  GET /orders/{id} – 400 BAD_REQUEST
    //  given("Invalid orderId format")
    //  -> controller rejects before calling service
    // -------------------------------------------------------------------------
    @State("Invalid orderId format")
    public void stateInvalidOrderIdFormat() {
        // Nothing needed: controller checks the format and returns 400.
        // Service is not called.
    }

    // -------------------------------------------------------------------------
    //  GET /orders/{id} – 404 NOT_FOUND
    //  given("No order for id 999")
    // -------------------------------------------------------------------------
    @State("No order for id 999")
    public void stateNoOrder999() {
        when(orderService.isCrashOnRead()).thenReturn(false);
        when(orderService.getOrderById("999")).thenReturn(null);
    }

    // -------------------------------------------------------------------------
    //  GET /orders/{id} – 500 INTERNAL_SERVER_ERROR
    //  given("Server crash while reading order")
    // -------------------------------------------------------------------------
    @State("Server crash while reading order")
    public void stateCrashOnRead() {
        when(orderService.isCrashOnRead()).thenReturn(true);
    }

    // -------------------------------------------------------------------------
    //  GET /orders?customerId=C12345 – 200 OK
    //  given("Customer C12345 has at least one order")
    // -------------------------------------------------------------------------
    @State("Customer C12345 has at least one order")
    public void stateOrdersForCustomerC12345() {
        Order o = new Order();
        o.setOrderId("79");
        o.setCustomerId("C12345");
        o.setCustomer("John");
        o.setTotal(2000.0);
        o.setNoOfItems(3);

        OrdersResponse response = new OrdersResponse();
        response.setOrders(Collections.singletonList(o));

        when(orderService.isCrashOnList()).thenReturn(false);
        when(orderService.getOrdersByCustomerId("C12345"))
                .thenReturn(response);
    }

    // -------------------------------------------------------------------------
    //  GET /orders?customerId=null – 400 BAD_REQUEST
    //  given("Invalid customerId value")
    //  -> controller returns 400 before calling service
    // -------------------------------------------------------------------------
    @State("Invalid customerId value")
    public void stateInvalidCustomerId() {
        // Nothing needed: controller checks null/"null" and returns 400.
    }

    // -------------------------------------------------------------------------
    //  GET /orders?customerId=C12345 – 500 INTERNAL_SERVER_ERROR
    //  given("Internal DB error")
    // -------------------------------------------------------------------------
    @State("Internal DB error")
    public void stateCrashOnList() {
        when(orderService.isCrashOnList()).thenReturn(true);
    }

    // -------------------------------------------------------------------------
    //  POST /orders – 201 CREATED
    //  given("Customer C12345 can create orders")
    // -------------------------------------------------------------------------
    @State("Customer C12345 can create orders")
    public void stateCanCreateOrder() {
        when(orderService.isCrashOnCreate()).thenReturn(false);

        when(orderService.createOrder(any(OrderCreateRequest.class)))
                .thenAnswer(invocation -> {
                    OrderCreateRequest req = invocation.getArgument(0);
                    Order o = new Order();
                    o.setOrderId("79");
                    o.setCustomerId(req.getCustomerId());
                    o.setCustomer(req.getCustomer());
                    o.setTotal(req.getTotal());
                    o.setNoOfItems(req.getNoOfItems());
                    return o;
                });
    }

    // -------------------------------------------------------------------------
    //  POST /orders – 400 BAD_REQUEST
    //  given("Invalid order create payload")
    //  -> controller checks missing customerId and returns 400
    // -------------------------------------------------------------------------
    @State("Invalid order create payload")
    public void stateInvalidCreatePayload() {
        // Nothing needed: controller validates customerId and returns 400.
    }

    // -------------------------------------------------------------------------
    //  POST /orders – 500 INTERNAL_SERVER_ERROR
    //  given("DB insertion error")
    // -------------------------------------------------------------------------
    @State("DB insertion error")
    public void stateCrashOnCreate() {
        when(orderService.isCrashOnCreate()).thenReturn(true);
    }

    // -------------------------------------------------------------------------
    //  PUT /orders/79 – 200 OK
    //  given("Order 79 can be updated")
    // -------------------------------------------------------------------------
    @State("Order 79 can be updated")
    public void stateUpdateOrder79() {
        when(orderService.isCrashOnUpdate()).thenReturn(false);

        when(orderService.updateOrder(eq("79"), any(OrderUpdateRequest.class)))
                .thenAnswer(invocation -> {
                    OrderUpdateRequest req = invocation.getArgument(1);
                    Order o = new Order();
                    o.setOrderId("79");
                    o.setCustomerId("C12345");
                    o.setCustomer("John");
                    o.setTotal(req.getTotal());
                    o.setNoOfItems(req.getNoOfItems());
                    return o;
                });
    }

    // -------------------------------------------------------------------------
    //  PUT /orders/79 – 400 BAD_REQUEST
    //  given("Invalid update payload")
    //  -> controller sees total == null and returns 400
    // -------------------------------------------------------------------------
    @State("Invalid update payload")
    public void stateInvalidUpdatePayload() {
        // Nothing needed: controller validates total and returns 400.
    }

    // -------------------------------------------------------------------------
    //  PUT /orders/999 – 404 NOT_FOUND
    //  given("Order 999 not found for update")
    // -------------------------------------------------------------------------
    @State("Order 999 not found for update")
    public void stateUpdateOrder999NotFound() {
        when(orderService.isCrashOnUpdate()).thenReturn(false);
        when(orderService.updateOrder(eq("999"), any(OrderUpdateRequest.class)))
                .thenReturn(null);
    }

    // -------------------------------------------------------------------------
    //  PUT /orders/79 – 500 INTERNAL_SERVER_ERROR
    //  given("DB error updating order")
    // -------------------------------------------------------------------------
    @State("DB error updating order")
    public void stateCrashOnUpdate() {
        when(orderService.isCrashOnUpdate()).thenReturn(true);
    }
}

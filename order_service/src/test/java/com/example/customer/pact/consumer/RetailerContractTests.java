package com.example.customer.pact.consumer;

import au.com.dius.pact.consumer.Pact;
import au.com.dius.pact.consumer.PactProviderRuleMk2;
import au.com.dius.pact.consumer.PactVerification;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.model.RequestResponsePact;
import com.example.customer.service.CustomerService;
import com.example.customer.exception.BadRequestException;
import com.example.customer.exception.InternalServerErrorException;
import com.example.customer.exception.NotFoundException;
import com.example.customer.model.Order;
import com.example.customer.model.OrderCreateRequest;
import com.example.customer.model.OrderUpdateRequest;
import com.example.customer.model.OrdersResponse;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class RetailerContractTests {

    private CustomerService customerService;

    @Rule
    public PactProviderRuleMk2 mockProvider =
            new PactProviderRuleMk2("retailer", this);

    private Map<String,String> jsonHeaders() {
        Map<String, String> h = new HashMap<>();
        h.put("Content-Type", "application/json");
        return h;
    }

    @Before
    public void resetRestTemplate() {
        customerService = new CustomerService();
        customerService.setRestTemplate(new RestTemplate());
        // Common config: always point to Pact mock server
        customerService.setBaseUrl(mockProvider.getUrl());
    }

    private PactDslJsonBody errorBody(String code, String msg) {
        return new PactDslJsonBody()
                .stringType("errorCode", code)
                .stringType("message", msg);
    }

    // --------------------------------------------------------------------------
    //  🟢 GET /orders/{id} – 200 OK
    // --------------------------------------------------------------------------
    @Pact(consumer = "order")
    public RequestResponsePact pactGetOrder200(PactDslWithProvider builder) {

        PactDslJsonBody body = new PactDslJsonBody()
                .stringType("orderId", "79")
                .stringType("customerId", "C12345")
                .stringType("customer", "John")
                .decimalType("total", 2000.0)
                .integerType("noOfItems", 3);

        return builder
                .given("Order exists for id 79")
                .uponReceiving("GET order 79 successfully")
                .path("/orders/79")
                .method("GET")
                .willRespondWith()
                .status(HttpStatus.OK.value())
                .headers(jsonHeaders())
                .body(body)
                .toPact();
    }

    @Test
    @PactVerification(fragment = "pactGetOrder200")
    public void testGetOrder200() {
        Order r = customerService.getOrderById("79");

        assertEquals("79", r.getOrderId());
        assertEquals("John", r.getCustomer());
        assertEquals(2000.0, r.getTotal(), 0.01);
        assertEquals(3, r.getNoOfItems().intValue());
    }

    // --------------------------------------------------------------------------
    //  🔴 GET /orders/{id} – 400 Bad Request
    // --------------------------------------------------------------------------
    @Pact(consumer = "order")
    public RequestResponsePact pactGetOrder400(PactDslWithProvider builder) {

        return builder
                .given("Invalid orderId format")
                .uponReceiving("GET order with invalid id abc")
                .path("/orders/abc")
                .method("GET")
                .willRespondWith()
                .status(HttpStatus.BAD_REQUEST.value())
                .headers(jsonHeaders())
                .body(errorBody("BAD_REQUEST", "orderId must be numeric"))
                .toPact();
    }

    @Test
    @PactVerification(fragment = "pactGetOrder400")
    public void testGetOrder400() {
        try {
            customerService.getOrderById("abc");
            fail("Should throw BadRequestException");
        } catch (BadRequestException ex) {
            assertTrue(ex.getMessage().contains("BAD_REQUEST"));
        }
    }

    // --------------------------------------------------------------------------
    //  🔴 GET /orders/{id} – 404 Not Found
    // --------------------------------------------------------------------------
    @Pact(consumer = "order")
    public RequestResponsePact pactGetOrder404(PactDslWithProvider builder) {

        return builder
                .given("No order for id 999")
                .uponReceiving("GET order 999 not found")
                .path("/orders/999")
                .method("GET")
                .willRespondWith()
                .status(HttpStatus.NOT_FOUND.value())
                .headers(jsonHeaders())
                .body(errorBody("NOT_FOUND", "Order not found for id 999"))
                .toPact();
    }

    @Test
    @PactVerification(fragment = "pactGetOrder404")
    public void testGetOrder404() {
        try {
            customerService.getOrderById("999");
            fail("Should throw NotFoundException");
        } catch (NotFoundException ex) {
            assertTrue(ex.getMessage().contains("NOT_FOUND"));
        }
    }

    // --------------------------------------------------------------------------
    //  🔴 GET /orders/{id} – 500 Internal Error
    // --------------------------------------------------------------------------
    @Pact(consumer = "order")
    public RequestResponsePact pactGetOrder500(PactDslWithProvider builder) {

        return builder
                .given("Server crash while reading order")
                .uponReceiving("GET order 79 triggers error")
                .path("/orders/79")
                .method("GET")
                .willRespondWith()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .headers(jsonHeaders())
                .body(errorBody("INTERNAL_SERVER_ERROR", "Unexpected error"))
                .toPact();
    }

    @Test
    @PactVerification(fragment = "pactGetOrder500")
    public void testGetOrder500() {
        try {
            customerService.getOrderById("79");
            fail("Should throw InternalServerErrorException");
        } catch (InternalServerErrorException ex) {
            assertTrue(ex.getMessage().contains("Unexpected error"));
        }
    }

    // ==========================================================================
    //  🟢 GET /orders?customerId=xxx – 200 OK
    // ==========================================================================
    @Pact(consumer = "order")
    public RequestResponsePact pactGetOrdersByCustomer200(PactDslWithProvider builder) {

        PactDslJsonBody body = new PactDslJsonBody();
        body.minArrayLike("orders", 1)
                .stringType("orderId", "79")
                .stringType("customerId", "C12345")
                .stringType("customer", "John")
                .decimalType("total", 2000.0)
                .integerType("noOfItems", 3)
                .closeObject()
                .closeArray();

        return builder
                .given("Customer C12345 has at least one order")
                .uponReceiving("GET all orders for C12345")
                .path("/orders")
                .query("customerId=C12345")
                .method("GET")
                .willRespondWith()
                .status(200)
                .headers(jsonHeaders())
                .body(body)
                .toPact();
    }

    @Test
    @PactVerification(fragment = "pactGetOrdersByCustomer200")
    public void testGetOrdersByCustomer200() {
        OrdersResponse res = customerService.getOrdersByCustomerId("C12345");

        assertNotNull(res.getOrders());
        assertEquals("79", res.getOrders().get(0).getOrderId());
    }

    // --------------------------------------------------------------------------
    //  🔴 GET /orders?customerId=xxx – 400
    // --------------------------------------------------------------------------
    @Pact(consumer = "order")
    public RequestResponsePact pactGetOrdersByCustomer400(PactDslWithProvider builder) {

        return builder
                .given("Invalid customerId value")
                .uponReceiving("GET /orders with invalid customerId=null")
                .path("/orders")
                .query("customerId=null")
                .method("GET")
                .willRespondWith()
                .status(400)
                .headers(jsonHeaders())
                .body(errorBody("BAD_REQUEST", "customerId is required"))
                .toPact();
    }

    @Test
    @PactVerification(fragment = "pactGetOrdersByCustomer400")
    public void testGetOrdersByCustomer400() {
        try {
            customerService.getOrdersByCustomerId(null);
            fail("Should throw BadRequestException");
        } catch (BadRequestException ex) {
            assertTrue(ex.getMessage().contains("customerId"));
        }
    }

    // --------------------------------------------------------------------------
    //  🔴 GET /orders?customerId=xxx – 500
    // --------------------------------------------------------------------------
    @Pact(consumer = "order")
    public RequestResponsePact pactGetOrdersByCustomer500(PactDslWithProvider builder) {

        return builder
                .given("Internal DB error")
                .uponReceiving("GET orders C12345 fails")
                .path("/orders")
                .query("customerId=C12345")
                .method("GET")
                .willRespondWith()
                .status(500)
                .headers(jsonHeaders())
                .body(errorBody("INTERNAL_SERVER_ERROR", "Unexpected error"))
                .toPact();
    }

    @Test
    @PactVerification(fragment = "pactGetOrdersByCustomer500")
    public void testGetOrdersByCustomer500() {
        try {
            customerService.getOrdersByCustomerId("C12345");
            fail("Should throw InternalServerErrorException");
        } catch (InternalServerErrorException ex) {
            assertTrue(ex.getMessage().contains("Unexpected"));
        }
    }

    // ==========================================================================
    //  🟢 POST /orders – 201 CREATED
    // ==========================================================================
    @Pact(consumer = "order")
    public RequestResponsePact pactCreateOrder201(PactDslWithProvider builder) {

        PactDslJsonBody req = new PactDslJsonBody()
                .stringType("customerId", "C12345")
                .stringType("customer", "John")
                .decimalType("total", 2000.0)
                .integerType("noOfItems", 3);

        PactDslJsonBody res = new PactDslJsonBody()
                .stringType("orderId", "79")
                .stringType("customerId", "C12345")
                .stringType("customer", "John")
                .decimalType("total", 2000.0)
                .integerType("noOfItems", 3);

        return builder
                .given("Customer C12345 can create orders")
                .uponReceiving("POST create order")
                .path("/orders")
                .method("POST")
                .headers(jsonHeaders())
                .body(req)
                .willRespondWith()
                .status(201)
                .headers(jsonHeaders())
                .body(res)
                .toPact();
    }

    @Test
    @PactVerification(fragment = "pactCreateOrder201")
    public void testCreateOrder201() {
        OrderCreateRequest req = new OrderCreateRequest();
        req.setCustomerId("C12345");
        req.setCustomer("John");
        req.setTotal(2000.0);
        req.setNoOfItems(3);

        Order created = customerService.createOrder(req);

        assertEquals("C12345", created.getCustomerId());
        assertEquals("79", created.getOrderId());
    }

    // --------------------------------------------------------------------------
    //  🔴 POST /orders – 400
    // --------------------------------------------------------------------------
    @Pact(consumer = "order")
    public RequestResponsePact pactCreateOrder400(PactDslWithProvider builder) {

        PactDslJsonBody req = new PactDslJsonBody()
                .stringType("customer", "John");

        return builder
                .given("Invalid order create payload")
                .uponReceiving("POST /orders invalid")
                .path("/orders")
                .method("POST")
                .headers(jsonHeaders())
                .body(req)
                .willRespondWith()
                .status(400)
                .headers(jsonHeaders())
                .body(errorBody("BAD_REQUEST", "customerId is mandatory"))
                .toPact();
    }

    @Test
    @PactVerification(fragment = "pactCreateOrder400")
    public void testCreateOrder400() {
        OrderCreateRequest req = new OrderCreateRequest();
        req.setCustomer("John"); // missing customerId

        try {
            customerService.createOrder(req);
            fail("Should throw BadRequestException");
        } catch (BadRequestException ex) {
            assertTrue(ex.getMessage().contains("mandatory"));
        }
    }

    // --------------------------------------------------------------------------
    //  🔴 POST /orders – 500
    // --------------------------------------------------------------------------
    @Pact(consumer = "order")
    public RequestResponsePact pactCreateOrder500(PactDslWithProvider builder) {

        PactDslJsonBody req = new PactDslJsonBody()
                .stringType("customerId", "C12345")
                .stringType("customer", "John")
                .decimalType("total", 2000.0)
                .integerType("noOfItems", 3);

        return builder
                .given("DB insertion error")
                .uponReceiving("POST /orders fails")
                .path("/orders")
                .method("POST")
                .headers(jsonHeaders())
                .body(req)
                .willRespondWith()
                .status(500)
                .headers(jsonHeaders())
                .body(errorBody("INTERNAL_SERVER_ERROR",
                        "Unexpected error occurred while creating order"))
                .toPact();
    }

    @Test
    @PactVerification(fragment = "pactCreateOrder500")
    public void testCreateOrder500() {
        OrderCreateRequest req = new OrderCreateRequest();
        req.setCustomerId("C12345");
        req.setCustomer("John");
        req.setTotal(2000.0);
        req.setNoOfItems(3);

        try {
            customerService.createOrder(req);
            fail("Should throw InternalServerErrorException");
        } catch (InternalServerErrorException ex) {
            assertTrue(ex.getMessage().contains("creating order"));
        }
    }

    // ==========================================================================
    //  🟢 PUT /orders/{id} – 200 OK
    // ==========================================================================
    @Pact(consumer = "order")
    public RequestResponsePact pactPutOrder200(PactDslWithProvider builder) {

        PactDslJsonBody req = new PactDslJsonBody()
                .numberType("total", 2200.0)
                .numberType("noOfItems", 4);

        PactDslJsonBody res = new PactDslJsonBody()
                .stringType("orderId", "79")
                .stringType("customerId", "C12345")
                .stringType("customer", "John")
                .numberType("total", 2200.0)
                .numberType("noOfItems", 4);

        return builder
                .given("Order 79 can be updated")
                .uponReceiving("PUT /orders/79 success")
                .path("/orders/79")
                .method("PUT")
                .headers(jsonHeaders())
                .body(req)
                .willRespondWith()
                .status(200)
                .headers(jsonHeaders())
                .body(res)
                .toPact();
    }

    @Test
    @PactVerification(fragment = "pactPutOrder200")
    public void testPutOrder200() {
        // ✅ Use the shared, properly configured customerService
        OrderUpdateRequest req = new OrderUpdateRequest();
        req.setTotal(2200.0);
        req.setNoOfItems(4);

        Order res = customerService.updateOrder("79", req);

        assertEquals("79", res.getOrderId());
        assertEquals(2200.0, res.getTotal(), 0.001);
    }

    // --------------------------------------------------------------------------
    //  🔴 PUT /orders/{id} – 400
    // --------------------------------------------------------------------------
    @Pact(consumer = "order")
    public RequestResponsePact pactPatchOrder400(PactDslWithProvider builder) {

        PactDslJsonBody req = new PactDslJsonBody();

        return builder
                .given("Invalid update payload")
                .uponReceiving("PUT order 79 invalid body")
                .path("/orders/79")
                .method("PUT")
                .headers(jsonHeaders())
                .body(req)
                .willRespondWith()
                .status(400)
                .headers(jsonHeaders())
                .body(errorBody("BAD_REQUEST", "Invalid field value for total"))
                .toPact();
    }

    @Test
    @PactVerification(fragment = "pactPatchOrder400")
    public void testPatchOrder400() {
        OrderUpdateRequest req = new OrderUpdateRequest();
        req.setTotal(null);   // with @JsonInclude.NON_NULL → {}

        try {
            customerService.updateOrder("79", req);
            fail("Should throw BadRequestException");
        } catch (BadRequestException ex) {
            assertTrue(ex.getMessage().contains("Invalid"));
        }
    }

    // --------------------------------------------------------------------------
    //  🔴 PUT /orders/{id} – 404
    // --------------------------------------------------------------------------
    @Pact(consumer = "order")
    public RequestResponsePact pactPatchOrder404(PactDslWithProvider builder) {

        PactDslJsonBody req = new PactDslJsonBody()
                .decimalType("total", 2200.0);

        return builder
                .given("Order 999 not found for update")
                .uponReceiving("PUT /orders/999 not found")
                .path("/orders/999")
                .method("PUT")
                .headers(jsonHeaders())
                .body(req)
                .willRespondWith()
                .status(404)
                .headers(jsonHeaders())
                .body(errorBody("NOT_FOUND", "Order not found for id 999"))
                .toPact();
    }

    @Test
    @PactVerification(fragment = "pactPatchOrder404")
    public void testPatchOrder404() {
        OrderUpdateRequest req = new OrderUpdateRequest();
        req.setTotal(2200.0);

        try {
            customerService.updateOrder("999", req);
            fail("Should throw NotFoundException");
        } catch (NotFoundException ex) {
            assertTrue(ex.getMessage().contains("999"));
        }
    }

    // --------------------------------------------------------------------------
    //  🔴 PUT /orders/{id} – 500
    // --------------------------------------------------------------------------
    @Pact(consumer = "order")
    public RequestResponsePact pactPatchOrder500(PactDslWithProvider builder) {

        PactDslJsonBody req = new PactDslJsonBody()
                .decimalType("total", 2000.0);

        return builder
                .given("DB error updating order")
                .uponReceiving("PUT /orders/79 fails")
                .path("/orders/79")
                .method("PUT")
                .headers(jsonHeaders())
                .body(req)
                .willRespondWith()
                .status(500)
                .headers(jsonHeaders())
                .body(errorBody("INTERNAL_SERVER_ERROR",
                        "Unexpected error occurred while updating order"))
                .toPact();
    }

    @Test
    @PactVerification(fragment = "pactPatchOrder500")
    public void testPatchOrder500() {
        OrderUpdateRequest req = new OrderUpdateRequest();
        req.setTotal(2000.0);

        try {
            customerService.updateOrder("79", req);
            fail("Should throw InternalServerErrorException");
        } catch (InternalServerErrorException ex) {
            assertTrue(ex.getMessage().contains("updating"));
        }
    }
}

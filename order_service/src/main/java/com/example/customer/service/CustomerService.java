package com.example.customer.service;

import com.example.customer.exception.BadRequestException;
import com.example.customer.exception.InternalServerErrorException;
import com.example.customer.exception.NotFoundException;
import com.example.customer.model.*;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Service
public class CustomerService {

    private RestTemplate restTemplate;
    private String baseUrl = "http://localhost:8080";

    public CustomerService() {
        HttpComponentsClientHttpRequestFactory factory =
                new HttpComponentsClientHttpRequestFactory();
        this.restTemplate = new RestTemplate(factory);
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public void setRestTemplate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    private HttpEntity<?> jsonEntity(Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }

    private <T> T handle(Executable<T> exec) {
        try {
            return exec.run();
        } catch (HttpStatusCodeException ex) {
            HttpStatus status = ex.getStatusCode();
            String body = ex.getResponseBodyAsString();
            switch (status) {
                case BAD_REQUEST:
                    throw new BadRequestException(body);
                case NOT_FOUND:
                    throw new NotFoundException(body);
                case INTERNAL_SERVER_ERROR:
                    throw new InternalServerErrorException(body);
                default:
                    throw ex;
            }
        }
    }

    private interface Executable<T> {
        T run();
    }

    // GET /orders/{id}
    public Order getOrderById(String orderId) {
        String url = baseUrl + "/orders/" + orderId;
        return handle(() -> restTemplate.getForObject(url, Order.class));
    }

    // GET /orders?customerId=...
    public OrdersResponse getOrdersByCustomerId(String customerId) {
        String url = baseUrl + "/orders?customerId=" + customerId;
        return handle(() -> restTemplate.getForObject(url, OrdersResponse.class));
    }

    // POST /orders
    public Order createOrder(OrderCreateRequest req) {
        String url = baseUrl + "/orders";
        HttpEntity<?> entity = jsonEntity(req);
        return handle(() -> restTemplate.postForObject(url, entity, Order.class));
    }

    // PATCH /orders/{id}
    public Order updateOrder(String orderId, OrderUpdateRequest req) {
        String url = baseUrl + "/orders/" + orderId;
        HttpEntity<?> entity = jsonEntity(req);
        return handle(() -> {
            ResponseEntity<Order> res =
                    restTemplate.exchange(url, HttpMethod.PUT, entity, Order.class);
            return res.getBody();
        });
    }
}

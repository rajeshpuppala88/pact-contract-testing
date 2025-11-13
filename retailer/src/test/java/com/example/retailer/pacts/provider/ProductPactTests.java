package com.example.retailer.pacts.provider;

import au.com.dius.pact.provider.junit.Consumer;
import au.com.dius.pact.provider.junit.Provider;
import au.com.dius.pact.provider.junit.State;
import au.com.dius.pact.provider.junit.loader.PactBroker;
import au.com.dius.pact.provider.junit.target.Target;
import au.com.dius.pact.provider.junit.target.TestTarget;
import au.com.dius.pact.provider.spring.SpringRestPactRunner;
import au.com.dius.pact.provider.spring.target.SpringBootHttpTarget;
import com.example.retailer.RetailerApplication;
import com.example.retailer.model.Product;
import com.example.retailer.service.ProductService;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRestPactRunner.class)
@SpringBootTest(classes = RetailerApplication.class, webEnvironment = RANDOM_PORT, properties = "server.port=80")
@Provider("retailer")
@Consumer("product")
@PactBroker(host = "localhost", port = "9292")
@ActiveProfiles("test")
public class ProductPactTests {

    @TestTarget
    public Target target = new SpringBootHttpTarget();

    @State("Get product details")
    public void testBuyerOneContract() {
        Product product = new Product("Apple", "iPad", 200.0);

        ProductService mock = Mockito.mock(ProductService.class);

        Mockito.when(mock.getProductDetails("SomeId"))
                .thenReturn(product);
    }
}

package org.example.integrationtest.test;



import org.example.integrationtest.service.ProductService;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductServiceDirtyContextTest {

    @Autowired
    private ProductService productService;

    @Test
    @Order(1)
        @DirtiesContext
    void test1_SimulateDatabaseOutage() {
        productService.setDatabaseMode("OFFLINE");

        assertEquals("OFFLINE", productService.getDatabaseMode());
    }

    @Test
    @Order(2)
    void test2_ExpectDatabaseToBeOnline() {
        assertEquals("ONLINE", productService.getDatabaseMode(),
                "Failure: The context was dirty, so the service is still OFFLINE from Test 1!");
    }
}
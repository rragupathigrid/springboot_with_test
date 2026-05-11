package org.example.integrationtest.test;

import org.example.integrationtest.entity.Product;
import org.example.integrationtest.repository.H2Repository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:integration-db",
        "spring.datasource.driverClassName=org.h2.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class IntegrationtestApplicationTests {


    final private String url = "/api/v1/products";


    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private H2Repository h2Repository;

    @Test
    @Sql(statements = "insert into product(id,name,price,quantity) values(1,'pencil',5.00,10)", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(statements = "delete from product where id = 1", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void testFindAll() {
        List<?> response = restTemplate.getForObject(url, List.class);
        assertEquals(1, response.size(), "findAll test: response size");
        assertEquals(1, h2Repository.findAll().size(), "findAll test: DB size");
    }

    @Test
    @Sql(statements = "delete from product where id = 1", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void testSave() {
        Product product = new Product(1, "pencil", 5.00, 10);
        Product response = restTemplate.postForObject(url, product, Product.class);

        assertNotNull(response);
        assertEquals(1, response.getId(), "save test: ID match");
        assertEquals(1, h2Repository.findAll().size(), "save test: DB size");
    }

    @Test
    @Sql(statements = "insert into product(id,name,price,quantity) values(1,'pencil',5.00,10)", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(statements = "delete from product where id = 1", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void testUpdate() {

        Product product = new Product(1, "pencil", 1999.00, 10);
        restTemplate.put(url + "/{id}", product, 1);

        Product productFromDB = h2Repository.findById(1).orElse(null);

        assertAll(
                () -> assertNotNull(productFromDB),
                () -> assertEquals(1999.00, productFromDB.getPrice(), "Update test: Price match")
        );
    }

    @Test
    @Sql(statements = "insert into product(id,name,price,quantity) values(1,'pencil',5.00,10)", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void testDelete() {
        int recordCount = h2Repository.findAll().size();
        assertEquals(1, recordCount, "testDelete: initial size");


        restTemplate.delete(url + "/{id}", 1);

        assertEquals(0, h2Repository.findAll().size(), "delete test: DB size after deletion");
    }

    @Test
    @Sql(statements = "insert into product(id,name,price,quantity) values(1,'pencil',5.00,10)", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(statements = "delete from product where id = 1", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void testFindProductById() {
        Product product = restTemplate.getForObject(url + "/{id}", Product.class, 1);

        assertAll(
                () -> assertNotNull(product),
                () -> assertEquals(1, product.getId(), "findById test: ID match"),
                () -> assertEquals("pencil", product.getName(), "findById test: Name match")
        );
    }
}
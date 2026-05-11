package org.example.integrationtest.service;


import org.example.integrationtest.entity.Product;
import org.example.integrationtest.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    private String databaseMode = "ONLINE";

    public String getDatabaseMode() { return databaseMode; }
    public void setDatabaseMode(String databaseMode) { this.databaseMode = databaseMode; }


    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }


    public Product updateById(Product product) {
        Product product1 = productRepository.findById(product.getId()).orElse(null);
        product1.setName(product.getName());
        product1.setPrice(product.getPrice());
        return productRepository.save(product1);

    }

    public void deleteById(Integer id) {
        productRepository.deleteById(id);

    }

    public Product findById(Integer id) {
        return productRepository.findById(id).orElse(null);
    }
}

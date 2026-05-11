package org.example.integrationtest.repository;

import org.example.integrationtest.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface H2Repository extends JpaRepository<Product, Integer> {
}

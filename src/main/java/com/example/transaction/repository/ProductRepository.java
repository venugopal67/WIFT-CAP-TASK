package com.example.transaction.repository;

import com.example.transaction.entity.Product;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;


@ApplicationScoped
public class ProductRepository implements PanacheRepository<Product> {
}

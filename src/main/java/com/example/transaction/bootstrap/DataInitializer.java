package com.example.transaction.bootstrap;

import com.example.transaction.entity.Customer;
import com.example.transaction.entity.Product;
import com.example.transaction.repository.CustomerRepository;
import com.example.transaction.repository.ProductRepository;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class DataInitializer {

    @Inject
    CustomerRepository customerRepository;

    @Inject
    ProductRepository productRepository;

    @Transactional
    void onStart(@Observes StartupEvent event) {
        customerRepository.persist(new Customer("Vivek Singh", 100.00));

        productRepository.persist(new Product("Laptop", 80.00));
        productRepository.persist(new Product("Phone", 50.00));
    }
}

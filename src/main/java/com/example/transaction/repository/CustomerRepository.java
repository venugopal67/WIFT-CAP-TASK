package com.example.transaction.repository;

import com.example.transaction.entity.Customer;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;


@ApplicationScoped
public class CustomerRepository implements PanacheRepository<Customer> {
}

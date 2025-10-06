package com.example.order_service.repository;

import com.example.order_service.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
  //Provides CRUD operations on DB without writing SQL.
public interface CustomerRepository extends JpaRepository<Customer, Integer> {}

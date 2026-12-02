package com.example.secure.customer.repository;

import com.example.secure.customer.entity.Customer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long>, QuerydslPredicateExecutor<Customer> {

    boolean existsByPhoneIgnoreCase(String phone);

    Optional<Customer> findByCustomerCodeIgnoreCase(String customerCode);
}

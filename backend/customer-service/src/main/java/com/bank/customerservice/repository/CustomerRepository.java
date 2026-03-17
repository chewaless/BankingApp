package com.bank.customerservice.repository;

import com.bank.customerservice.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    Optional<Customer> findByUserId(Long userId);
    
    Optional<Customer> findByCustomerNumber(String customerNumber);
    
    Boolean existsByUserId(Long userId);
    
    Boolean existsByCustomerNumber(String customerNumber);
}

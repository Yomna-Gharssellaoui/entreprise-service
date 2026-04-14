package com.mini.erp.orderinvoiceservice.repository;

import com.mini.erp.orderinvoiceservice.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, String> {
	Optional<Customer> findFirstByEmailIgnoreCase(String email);
	Optional<Customer> findFirstByEmailIgnoreCaseAndTenantId(String email, String tenantId);
	List<Customer> findByTenantId(String tenantId);
	Optional<Customer> findByKeycloakId(String keycloakId);
}

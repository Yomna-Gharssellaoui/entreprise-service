package com.mini.erp.orderinvoiceservice.web;

import com.mini.erp.orderinvoiceservice.domain.Customer;
import com.mini.erp.orderinvoiceservice.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerService customerService;
    private final com.mini.erp.orderinvoiceservice.integration.UserServiceClient userServiceClient;

    public CustomerController(CustomerService customerService, 
                              com.mini.erp.orderinvoiceservice.integration.UserServiceClient userServiceClient) {
        this.customerService = customerService;
        this.userServiceClient = userServiceClient;
    }

    @GetMapping
    public List<Customer> list(@RequestHeader(name = "X-Tenant-Id", required = false) String tenantId) {
        return customerService.getAll(tenantId);
    }

    @GetMapping("/by-email")
    public Customer getByEmail(
            @RequestHeader(name = "X-Tenant-Id", required = false) String tenantId,
            @RequestParam("email") String email) {
        return customerService.getByEmail(email, tenantId);
    }

    @GetMapping("/{id}")
    public Customer get(@PathVariable String id) {
        return customerService.get(id);
    }

    @PostMapping
    public Customer create(
            @RequestHeader(name = "X-Tenant-Id", required = false) String tenantId,
            @RequestHeader(name = "X-User-Id", required = false) String userIdStr,
            @RequestBody Customer c) {
        
        String effectiveTenantId = tenantId;
        
        // If the manager is on default-tenant, try to resolve their real enterprise ID
        if ("default".equals(effectiveTenantId) || "default-tenant".equals(effectiveTenantId)) {
            if (userIdStr != null && !userIdStr.isBlank() && !userIdStr.equals("admin") && !userIdStr.equals("undefined")) {
                try {
                    java.util.Map<String, Object> userData = userServiceClient.getUserById(userIdStr);
                    if (userData.containsKey("entrepriseId") && userData.get("entrepriseId") != null) {
                        effectiveTenantId = userData.get("entrepriseId").toString();
                    }
                } catch (Exception e) {
                    // Fallback to original tenantId if resolution fails
                }
            }
        }

        if (c.getTenantId() == null || c.getTenantId().trim().isEmpty()) {
            c.setTenantId(effectiveTenantId);
        }
        return customerService.create(c);
    }

    @PutMapping("/{id}")
    public Customer update(@PathVariable String id, @RequestBody Customer c) {
        return customerService.update(id, c);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

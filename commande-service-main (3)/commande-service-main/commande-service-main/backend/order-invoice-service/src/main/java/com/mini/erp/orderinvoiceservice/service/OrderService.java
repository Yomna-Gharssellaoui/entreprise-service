package com.mini.erp.orderinvoiceservice.service;

import com.mini.erp.orderinvoiceservice.domain.*;
import com.mini.erp.orderinvoiceservice.integration.EntrepriseServiceClient;
import com.mini.erp.orderinvoiceservice.integration.ValidateResponse;
import com.mini.erp.orderinvoiceservice.web.dto.EntrepriseDto;
import com.mini.erp.orderinvoiceservice.integration.UserServiceClient;
import com.mini.erp.orderinvoiceservice.repository.OrderItemRepository;
import com.mini.erp.orderinvoiceservice.repository.OrderRepository;
import com.mini.erp.orderinvoiceservice.repository.ProductRepository;
import com.mini.erp.orderinvoiceservice.repository.CustomerRepository;
import com.mini.erp.orderinvoiceservice.web.dto.OrderWithEntrepriseDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final UserServiceClient userServiceClient;
    private final EntrepriseServiceClient entrepriseServiceClient; // ← replaces EntrepriseRepository

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        ProductRepository productRepository,
                        CustomerRepository customerRepository,
                        UserServiceClient userServiceClient,
                        EntrepriseServiceClient entrepriseServiceClient) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.userServiceClient = userServiceClient;
        this.entrepriseServiceClient = entrepriseServiceClient;
    }

    public List<Order> list(String tenantId, String userRole, String userId) {
        // If the requester is a regular User/Client, they see ALL their own orders across all enterprises
        if ("USER".equalsIgnoreCase(userRole) && userId != null && !userId.isBlank()) {
            return orderRepository.findByCustomer_Id(userId);
        }
        
        // Otherwise (Enterprise), they only see orders sent to their specific tenantId
        if (tenantId == null || tenantId.isBlank()) {
            return orderRepository.findByTenantId("default");
        }
        return orderRepository.findByTenantId(tenantId);
    }

    public Order get(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Order not found"));
    }

    public Order create(String customerId, String tenantId, String userRole) {
        // 1. Resolve customer (either by numeric ID or Keycloak UUID)
        // 1. Resolve customer (either by numeric ID or Keycloak UUID)
        Customer customer = customerRepository.findById(customerId)
                .orElseGet(() -> customerRepository.findByKeycloakId(customerId).orElse(null));

        if (customer == null) {
            // Sync from user-service if missing locally
            try {
                java.util.Map<String, Object> userData = userServiceClient.getUserById(customerId);
                Customer customerSync = Customer.builder()
                        .id(customerId)
                        .nom((String) userData.get("name"))
                        .email((String) userData.get("email"))
                        .tenantId(tenantId)
                        .keycloakId(customerId)
                        .telephone("")
                        .adresse("")
                        .build();
                
                customer = customerRepository.save(customerSync);
            } catch (Exception ex) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, 
                    "Customer synchronization failed: " + ex.getMessage());
            }
        }

        // 2. Resolve Enterprise ID
        Long entrepriseId = null;
        boolean isDefaultTenant = "USER".equalsIgnoreCase(userRole) ||
                                  tenantId == null || 
                                  tenantId.trim().isEmpty() ||
                                  tenantId.trim().equalsIgnoreCase("default") || 
                                  tenantId.trim().equalsIgnoreCase("default-tenant") ||
                                  tenantId.trim().equalsIgnoreCase("undefined") ||
                                  tenantId.trim().equalsIgnoreCase("null");
        
        try {
            if (!isDefaultTenant) {
                ValidateResponse validation = entrepriseServiceClient.validateTenant(tenantId);
                if (validation.isValid()) {
                    entrepriseId = validation.getEntrepriseId();
                } else {
                    // It's a specific tenant ID, but no enterprise found
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, 
                        "No valid enterprise found for your tenant. Please create an enterprise profile first.");
                }
            }
        } catch (ResponseStatusException e) {
            throw e; 
        } catch (Exception ex) {
            if (!isDefaultTenant) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
                    "Enterprise validation service unavailable: " + ex.getMessage());
            }
        }

        Order order = Order.builder()
                .customer(customer)
                .entrepriseId(entrepriseId)
                .tenantId(tenantId)
                .dateCommande(LocalDateTime.now())
                .status(OrderStatus.EN_COURS)
                .totalMontant(BigDecimal.ZERO)
                .build();

        return orderRepository.save(order);
    }

    public Order update(Long id, OrderStatus status) {
        Order order = get(id);
        order.setStatus(status);
        return orderRepository.save(order);
    }

    public void delete(Long id) {
        orderRepository.deleteById(id);
    }

    public Order addItem(Long orderId, Long productId, Integer quantity) {
        Order order = get(orderId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new java.util.NoSuchElementException("Product not found"));

        int stock = product.getQuantiteDisponible() != null ? product.getQuantiteDisponible() : 0;
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantité invalide");
        }
        if (stock < quantity) {
            throw new IllegalStateException("Stock insuffisant pour ce produit");
        }

        BigDecimal unitPrice = product.getPrix();
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

        OrderItem item = OrderItem.builder()
                .order(order)
                .product(product)
                .quantity(quantity)
                .unitPrice(unitPrice)
                .lineTotal(lineTotal)
                .build();

        orderItemRepository.save(item);
        order.getItems().add(item);

        // decrement stock
        product.setQuantiteDisponible(stock - quantity);
        productRepository.save(product);

        // Auto-link marketplace order to the first product's enterprise
        if (order.getEntrepriseId() == null && product.getTenantId() != null && 
            !product.getTenantId().equals("default") && !product.getTenantId().equals("undefined")) {
            try {
                ValidateResponse validation = entrepriseServiceClient.validateTenant(product.getTenantId());
                if (validation.isValid() && validation.getEntrepriseId() != null) {
                    order.setEntrepriseId(validation.getEntrepriseId());
                    // Sync the order's tenantId to the product's one so it's visible in filters
                    order.setTenantId(product.getTenantId());
                }
            } catch (Exception e) {
                 System.out.println("WARN: Failed to auto-link marketplace order: " + e.getMessage());
            }
        }

        recalcTotal(order);
        return orderRepository.save(order);
    }

    public Order removeItem(Long orderId, Long itemId) {
        Order order = get(orderId);
        OrderItem item = order.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElse(null);

        if (item != null) {
            // restore stock
            Product p = item.getProduct();
            int stock = p.getQuantiteDisponible() != null ? p.getQuantiteDisponible() : 0;
            p.setQuantiteDisponible(stock + (item.getQuantity() != null ? item.getQuantity() : 0));
            productRepository.save(p);
            order.getItems().remove(item);
            orderItemRepository.deleteById(itemId);
        }

        recalcTotal(order);
        return orderRepository.save(order);
    }

    // ── optional: get order enriched with entreprise data ───────────────────
    public OrderWithEntrepriseDto getWithEntreprise(Long orderId) {
        Order order = get(orderId);
        EntrepriseDto entreprise = entrepriseServiceClient.getEntrepriseById(order.getEntrepriseId());
        return new OrderWithEntrepriseDto(order, entreprise);
    }

    public BigDecimal totalBetween(LocalDateTime from, LocalDateTime to, String tenantId) {
        String tId = (tenantId != null && !tenantId.isBlank()) ? tenantId : "default";
        return orderRepository.findAllBetweenAndTenantId(from, to, tId).stream()
                .map(Order::getTotalMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void recalcTotal(Order order) {
        BigDecimal total = order.getItems().stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalMontant(total);
    }
}
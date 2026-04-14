package com.mini.erp.orderinvoiceservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;  // ← add this import

@SpringBootApplication
@EnableFeignClients
public class OrderInvoiceServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderInvoiceServiceApplication.class, args);
    }
}

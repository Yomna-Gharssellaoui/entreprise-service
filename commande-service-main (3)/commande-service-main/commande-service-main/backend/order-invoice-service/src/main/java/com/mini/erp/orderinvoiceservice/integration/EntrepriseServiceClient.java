package com.mini.erp.orderinvoiceservice.integration;

import com.mini.erp.orderinvoiceservice.web.dto.EntrepriseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(
        name = "entreprise-service",
        url = "${app.entreprise-service.base-url:http://localhost:8082}"
)
public interface EntrepriseServiceClient {

    @GetMapping("/api/entreprises/{id}")
    EntrepriseDto getEntrepriseById(@PathVariable("id") Long id);  // ← UUID → Long

    @GetMapping("/api/entreprises")
    List<EntrepriseDto> getEntreprisesByTenant(@RequestParam("tenantId") String tenantId);

    @GetMapping("/api/entreprises/validate/{tenantId}")
    ValidateResponse validateTenant(@PathVariable("tenantId") String tenantId);
}
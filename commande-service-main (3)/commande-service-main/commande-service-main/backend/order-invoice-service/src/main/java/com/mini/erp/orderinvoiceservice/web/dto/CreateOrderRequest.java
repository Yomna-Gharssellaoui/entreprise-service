package com.mini.erp.orderinvoiceservice.web.dto;

import javax.validation.constraints.NotNull;  // ← javax not jakarta
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
public class CreateOrderRequest {
    private String customerId;

    @NotBlank
    private String tenantId;

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
}

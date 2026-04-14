package  com.mini.erp.orderinvoiceservice.web.dto;

import com.mini.erp.orderinvoiceservice.domain.Order;
import  com.mini.erp.orderinvoiceservice.web.dto.EntrepriseDto;
import lombok.Getter;

@Getter
public class OrderWithEntrepriseDto {
    private final Order order;
    private final EntrepriseDto entreprise;

    public OrderWithEntrepriseDto(Order order, EntrepriseDto entreprise) {
        this.order = order;
        this.entreprise = entreprise;
    }
}
package app.application.adapters.persistence.sql.entities;

import app.domain.models.BankProduct;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bank_products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankProductEntity {

    @Id
    @Column(length = 50)
    private String productCode;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private String category;

    private boolean requiresApproval;

    public static BankProductEntity fromDomain(BankProduct product) {
        if (product == null) {
            return null;
        }

        return BankProductEntity.builder()
                .productCode(product.getProductCode())
                .productName(product.getProductName())
                .category(product.getCategory())
                .requiresApproval(product.isRequiresApproval())
                .build();
    }

    public BankProduct toDomain() {
        return BankProduct.builder()
                .productCode(productCode)
                .productName(productName)
                .category(category)
                .requiresApproval(requiresApproval)
                .build();
    }
}
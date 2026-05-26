package app.domain.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankProduct {
    private String productCode;
    private String productName;
    private String category;
    private boolean requiresApproval;
}


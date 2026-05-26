package app.application.adapters.persistence.sql.entities;

import app.domain.models.CompanyClient;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "company_clients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyClientEntity extends ClientEntity {

    private String taxId;
    private String companyName;
    private String legalRepresentativeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "representative_client_id")
    private NaturalClientEntity legalRepresentative;

    public static CompanyClientEntity fromDomain(CompanyClient client) {
        CompanyClientEntity entity = new CompanyClientEntity();
        entity.setDocumentNumber(client.getDocumentNumber());
        entity.setFullname(client.getFullname());
        entity.setEmail(client.getEmail());
        entity.setPhoneNumber(client.getPhoneNumber());
        entity.setAddress(client.getAddress());
        entity.setTaxId(client.getTaxId());
        entity.setCompanyName(client.getCompanyName());
        entity.setLegalRepresentativeId(client.getLegalRepresentativeId());
        entity.setStatus("ACTIVE");
        return entity;
    }

    public CompanyClient toDomain() {
        CompanyClient client = new CompanyClient();
        client.setDocumentNumber(this.getDocumentNumber());
        client.setFullname(this.getFullname());
        client.setEmail(this.getEmail());
        client.setPhoneNumber(this.getPhoneNumber());
        client.setAddress(this.getAddress());
        client.setTaxId(this.taxId);
        client.setCompanyName(this.companyName);
        client.setLegalRepresentativeId(this.legalRepresentativeId);
        return client;
    }
}

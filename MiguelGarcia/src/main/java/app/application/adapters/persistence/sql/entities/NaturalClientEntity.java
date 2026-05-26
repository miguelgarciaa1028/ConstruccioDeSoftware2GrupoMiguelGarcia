package app.application.adapters.persistence.sql.entities;

import app.domain.models.NaturalClient;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "natural_clients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NaturalClientEntity extends ClientEntity {

    private LocalDate birthDate;

    public static NaturalClientEntity fromDomain(NaturalClient client) {
        NaturalClientEntity entity = new NaturalClientEntity();
        entity.setDocumentNumber(client.getDocumentNumber());
        entity.setFullname(client.getFullname());
        entity.setEmail(client.getEmail());
        entity.setPhoneNumber(client.getPhoneNumber());
        entity.setAddress(client.getAddress());
        entity.setBirthDate(client.getBirthDate());
        entity.setStatus("ACTIVE");
        return entity;
    }

    public NaturalClient toDomain() {
        NaturalClient client = new NaturalClient();
        client.setDocumentNumber(this.getDocumentNumber());
        client.setFullname(this.getFullname());
        client.setEmail(this.getEmail());
        client.setPhoneNumber(this.getPhoneNumber());
        client.setAddress(this.getAddress());
        client.setBirthDate(this.birthDate);
        return client;
    }
}

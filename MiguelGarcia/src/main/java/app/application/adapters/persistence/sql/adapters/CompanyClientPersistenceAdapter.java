package app.application.adapters.persistence.sql.adapters;

import app.domain.models.CompanyClient;
import app.domain.ports.out.CompanyClientPort;
import app.application.adapters.persistence.sql.entities.CompanyClientEntity;
import app.application.adapters.persistence.sql.repositories.CompanyClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CompanyClientPersistenceAdapter implements CompanyClientPort {

    private final CompanyClientRepository repository;

    @Override
    public boolean existsByDocumentNumber(String documentNumber) {
        return repository.existsByDocumentNumber(documentNumber);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }

    @Override
    public boolean existsByPhoneNumber(String phoneNumber) {
        return repository.existsByPhoneNumber(phoneNumber);
    }

    @Override
    public void save(CompanyClient client) {
        CompanyClientEntity entity = CompanyClientEntity.fromDomain(client);
        if (entity == null) throw new IllegalArgumentException("Los datos del cliente empresa no pueden ser nulos");
        repository.save(entity);
    }

    @Override
    public void update(CompanyClient client) {
        CompanyClientEntity entity = CompanyClientEntity.fromDomain(client);
        if (entity == null) throw new IllegalArgumentException("Los datos del cliente empresa no pueden ser nulos");
        repository.save(entity);
    }

    @Override
    public CompanyClient findByDocumentNumber(String documentNumber) {
        return repository.findByDocumentNumber(documentNumber)
                .map(CompanyClientEntity::toDomain)
                .orElse(null);
    }

    @Override
    public List<CompanyClient> findAll() {
        return repository.findAll()
                .stream()
                .map(CompanyClientEntity::toDomain)
                .collect(Collectors.toList());
    }
}
package app.application.adapters.persistence.sql.adapters;

import app.domain.models.NaturalClient;
import app.domain.ports.out.NaturalClientPort;
import app.application.adapters.persistence.sql.entities.NaturalClientEntity;
import app.application.adapters.persistence.sql.repositories.NaturalClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class NaturalClientPersistenceAdapter implements NaturalClientPort {

    private final NaturalClientRepository repository;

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
    public void save(NaturalClient client) {
        NaturalClientEntity entity = NaturalClientEntity.fromDomain(client);
        if (entity == null) throw new IllegalArgumentException("Los datos del cliente natural no pueden ser nulos");
        repository.save(entity);
    }

    @Override
    public void update(NaturalClient client) {
        NaturalClientEntity entity = NaturalClientEntity.fromDomain(client);
        if (entity == null) throw new IllegalArgumentException("Los datos del cliente natural no pueden ser nulos");
        repository.save(entity);
    }

    @Override
    public NaturalClient findByDocumentNumber(String documentNumber) {
        return repository.findByDocumentNumber(documentNumber)
                .map(NaturalClientEntity::toDomain)
                .orElse(null);
    }

    @Override
    public List<NaturalClient> findAll() {
        return repository.findAll()
                .stream()
                .map(NaturalClientEntity::toDomain)
                .collect(Collectors.toList());
    }
}
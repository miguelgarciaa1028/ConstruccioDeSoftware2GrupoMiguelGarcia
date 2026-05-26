package app.application.adapters.persistence.sql.adapters;

import app.domain.models.User;
import app.domain.ports.out.UserPort;
import app.application.adapters.persistence.sql.entities.UserEntity;
import app.application.adapters.persistence.sql.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserPort {

    private final UserRepository repository;

    @Override
    public Optional<User> findById(long userId) {
        return repository.findById(userId).map(UserEntity::toDomain);
    }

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
    public boolean existsByUsername(String username) {
        return repository.existsByUsername(username);
    }

    @Override
    public User save(User user) {
        UserEntity entity = UserEntity.fromDomain(user);
        if (entity == null) throw new IllegalArgumentException("User no puede ser null");
        UserEntity saved = repository.save(entity);
        return saved.toDomain();
    }

    @Override
    public User findByUsername(String username) {
        return repository.findByUsername(username)
                .map(UserEntity::toDomain)
                .orElse(null);
    }

    @Override
    public User findByDocumentNumber(String documentNumber) {
        return repository.findByDocumentNumber(documentNumber)
                .map(UserEntity::toDomain)
                .orElse(null);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email).map(UserEntity::toDomain);
    }

    @Override
    public Optional<User> findByIdentificationNumber(String documentNumber) {
        return repository.findByDocumentNumber(documentNumber).map(UserEntity::toDomain);
    }

    @Override
    public Optional<User> findById(Long id) {
        return repository.findById(id).map(UserEntity::toDomain);
    }

    @Override
    public List<User> findAll() {
        return repository.findAll()
                .stream()
                .map(UserEntity::toDomain)
                .collect(Collectors.toList());
    }
}
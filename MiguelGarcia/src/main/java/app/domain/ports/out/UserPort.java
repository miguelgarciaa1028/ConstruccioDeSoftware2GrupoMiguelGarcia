package app.domain.ports.out;

import app.domain.models.User;
import java.util.Optional;
import java.util.List;

public interface UserPort {
    Optional<User> findById(long userId);
    boolean existsByDocumentNumber(String documentNumber);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
    boolean existsByUsername(String username);
    User save(User user);
    User findByUsername(String username);
    User findByDocumentNumber(String documentNumber);
    Optional<User> findByEmail(String email);
    Optional<User> findByIdentificationNumber(String documentNumber);
    Optional<User> findById(Long id);
    List<User> findAll();
}
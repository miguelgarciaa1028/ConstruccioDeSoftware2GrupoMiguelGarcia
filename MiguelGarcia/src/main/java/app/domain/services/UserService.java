package app.domain.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import app.domain.models.OperationLog;
import app.domain.models.User;
import app.domain.ports.out.OperationLogPort;
import app.domain.ports.out.UserPort;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
     private final UserPort userPort;
     private final OperationLogPort logPort;

     private static final Set<String> VALID_ROLES = Set.of(
         "NATURAL_PERSON_CLIENT", "COMPANY_CLIENT", "BANK_TELLER_EMPLOYEE",
         "COMMERCIAL_EMPLOYEE", "BUSINESS_EMPLOYEE", "COMPANY_SUPERVISOR", "INTERNAL_ANALYST", "BACK_OFFICE"
     );

     private static final Set<String> VALID_STATUSES = Set.of("ACTIVE", "INACTIVE", "BLOCKED");

      // Now accepts the requestingUser so audit logs can record who created the user.
      public User createUser(User user, User requestingUser) {
          if (userPort.findByEmail(user.getEmail()).isPresent())
              throw new IllegalArgumentException("El correo electronico ya esta en uso");
          if (userPort.findByIdentificationNumber(user.getDocumentNumber()).isPresent())
              throw new IllegalArgumentException("El numero de identificacion ya esta registrado en el sistema");
          if (!VALID_ROLES.contains(user.getRole()))
              throw new IllegalArgumentException("El rol especificado no es valido");
          user.setUserStatus("ACTIVE");
            User saved = userPort.save(user);
            log("USER_CREATED", String.valueOf(saved.getUserId()), requestingUser);
          return saved;
      }

     public User login(String username, String password) {
         User user = userPort.findByUsername(username);
         if (user == null) {
             throw new IllegalArgumentException("Credenciales invalidas");
         }
         if (!password.equals(user.getPassword())) {
             throw new IllegalArgumentException("Credenciales invalidas");
         }
         return user;
     }

     public User updateStatus(Long id, String newStatus) {
         if (!VALID_STATUSES.contains(newStatus))
             throw new IllegalArgumentException("El estado del usuario no es valido");
         User user = findById(id);
         user.setUserStatus(newStatus);
         User saved = userPort.save(user);
          log("USER_STATUS_CHANGED", String.valueOf(id), null);
         return saved;
     }

     public User findById(Long id) {
         return userPort.findById(id)
                 .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
     }

     public List<User> findAll() { return userPort.findAll(); }

      private void log(String type, String productId, User requestingUser) {
          OperationLog log = new OperationLog();
          log.setOperationType(type);
          log.setOperationDate(LocalDateTime.now());
            if (requestingUser != null) {
                // userId is a primitive int in User, so use its value directly (defaults to 0 when not set)
                log.setUserId(requestingUser.getUserId());
                log.setUserRole(requestingUser.getRole() != null ? requestingUser.getRole() : "SYSTEM");
            } else {
              log.setUserId(0);
              log.setUserRole("SYSTEM");
          }
          log.setAffectedProductId(productId);
          log.setDetails(Map.of());
          logPort.save(log);
      }
}

package app.application.adapters.persistence.sql.entities;

import app.domain.models.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer userId;

    private String relatedClientId;

    private String fullName;

    @Column(unique = true)
    private String username;

    private String password;

    @Column(unique = true)
    private String documentNumber;

    @Column(unique = true)
    private String email;

    private String address;

    private String role;

    private String userStatus;

    private LocalDate birthDate;

    private String phoneNumber;

    public static UserEntity fromDomain(User user) {
        if (user == null) {
            return null;
        }

        return UserEntity.builder()
                .id(user.getId())
                .userId(user.getUserId())
                .relatedClientId(user.getRelatedClientId())
                .fullName(user.getFullName())
                .username(user.getUsername())
                .password(user.getPassword())
                .documentNumber(user.getDocumentNumber())
                .email(user.getEmail())
                .address(user.getAddress())
                .role(user.getRole())
                .userStatus(user.getUserStatus())
                .birthDate(user.getBirthDate())
                .phoneNumber(user.getPhoneNumber())
                .build();
    }

    public User toDomain() {
        return User.builder()
                .id(id)
                .userId(userId)
                .relatedClientId(relatedClientId)
                .fullName(fullName)
                .username(username)
                .password(password)
                .documentNumber(documentNumber)
                .email(email)
                .address(address)
                .role(role)
                .userStatus(userStatus)
                .birthDate(birthDate)
                .phoneNumber(phoneNumber)
                .build();
    }
}
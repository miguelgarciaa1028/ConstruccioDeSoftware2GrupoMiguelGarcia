package app.domain.ports.out;
import app.domain.models.CompanyClient;

import java.util.List;

public interface CompanyClientPort {
    boolean existsByDocumentNumber(String documentNumber);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
    void save(CompanyClient client);
    void update(CompanyClient client);
    CompanyClient findByDocumentNumber(String documentNumber);
    List<CompanyClient> findAll();
}
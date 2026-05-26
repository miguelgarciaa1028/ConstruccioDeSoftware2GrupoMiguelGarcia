package app.domain.ports.out;
import app.domain.models.NaturalClient;

import java.util.List;


public  interface NaturalClientPort {
    boolean existsByDocumentNumber(String documentNumber);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
    void save(NaturalClient client);
    void update(NaturalClient client);
    NaturalClient findByDocumentNumber(String documentNumber);
    List<NaturalClient> findAll();
}
 
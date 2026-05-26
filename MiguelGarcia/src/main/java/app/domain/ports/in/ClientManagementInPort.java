package app.domain.ports.in;

import app.domain.models.CompanyClient;
import app.domain.models.NaturalClient;
import app.domain.models.User;

import java.util.List;

public interface ClientManagementInPort {
    void createNaturalClient(NaturalClient client);
    void updateNaturalClient(String currentDocumentNumber, NaturalClient updatedClient, User requestingUser);
    void createBusinessClient(CompanyClient client);
    void updateBusinessClient(String currentDocumentNumber, CompanyClient updatedClient, User requestingUser);
    List<NaturalClient> findAllNaturalClients();
    NaturalClient findNaturalClientByDocument(String documentNumber);
    List<CompanyClient> findAllCompanyClients();
    CompanyClient findCompanyClientByDocument(String documentNumber);
}

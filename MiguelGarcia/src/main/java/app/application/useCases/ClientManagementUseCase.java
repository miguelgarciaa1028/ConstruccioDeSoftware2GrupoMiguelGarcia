package app.application.useCases;

import app.domain.models.CompanyClient;
import app.domain.models.NaturalClient;
import app.domain.models.User;
import app.domain.ports.in.ClientManagementInPort;
import app.domain.ports.out.CompanyClientPort;
import app.domain.ports.out.NaturalClientPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientManagementUseCase implements ClientManagementInPort {

    private final NaturalClientPort naturalClientPort;
    private final CompanyClientPort companyClientPort;

    @Override
    public void createNaturalClient(NaturalClient client) {
        naturalClientPort.save(client);
    }

    @Override
    public void updateNaturalClient(String documentNumber, NaturalClient client, User user) {
        naturalClientPort.update(client);
    }

    @Override
    public void createBusinessClient(CompanyClient client) {
        companyClientPort.save(client);
    }

    @Override
    public void updateBusinessClient(String documentNumber, CompanyClient client, User user) {
        companyClientPort.update(client);
    }

    @Override
    public List<NaturalClient> findAllNaturalClients() {
        return naturalClientPort.findAll();
    }

    @Override
    public NaturalClient findNaturalClientByDocument(String documentNumber) {
        return naturalClientPort.findByDocumentNumber(documentNumber);
    }

    @Override
    public List<CompanyClient> findAllCompanyClients() {
        return companyClientPort.findAll();
    }

    @Override
    public CompanyClient findCompanyClientByDocument(String documentNumber) {
        return companyClientPort.findByDocumentNumber(documentNumber);
    }
}
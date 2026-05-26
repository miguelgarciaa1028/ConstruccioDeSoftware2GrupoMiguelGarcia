package app.domain.services;

import app.domain.models.Client;
import app.domain.models.CompanyClient;
import app.domain.models.NaturalClient;
import app.domain.enums.UserStatus;
import app.domain.exceptions.BusinessException;
import app.domain.exceptions.ResourceNotFoundException;
import app.domain.ports.out.CompanyClientPort;
import app.domain.ports.out.NaturalClientPort;

import org.springframework.stereotype.Service;


@Service
public class ClientService {

    private final NaturalClientPort naturalClientPort;
    private final CompanyClientPort companyClientPort;

    public ClientService(
            NaturalClientPort naturalClientPort,
            CompanyClientPort companyClientPort) {

        this.naturalClientPort = naturalClientPort;
        this.companyClientPort = companyClientPort;
    }

    public Client findClient(String documentNumber) {

        NaturalClient natural =
                naturalClientPort.findByDocumentNumber(documentNumber);

        if (natural != null) {
            return natural;
        }

        CompanyClient company =
                companyClientPort.findByDocumentNumber(documentNumber);

        if (company != null) {
            return company;
        }

        throw new ResourceNotFoundException(
                "Cliente no encontrado");
    }

    public void validateActiveClient(String documentNumber) {

        Client client = findClient(documentNumber);

        if (client.getUserStatus() != UserStatus.ACTIVE) {
            throw new BusinessException(
                    "El cliente debe estar activo");
        }
    }

    public NaturalClient requireNaturalClient(String documentNumber) {

        NaturalClient client =
                naturalClientPort.findByDocumentNumber(documentNumber);

        if (client == null) {
            throw new BusinessException(
                    "Cliente natural no encontrado");
        }

        return client;
    }

    public CompanyClient requireCompanyClient(String documentNumber) {

        CompanyClient client =
                companyClientPort.findByDocumentNumber(documentNumber);

        if (client == null) {
            throw new BusinessException(
                    "Cliente empresarial no encontrado");
        }

        return client;
    }
}
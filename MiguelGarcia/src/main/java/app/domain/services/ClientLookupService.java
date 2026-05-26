package app.domain.services;

import app.domain.exceptions.BusinessException;
import app.domain.exceptions.ResourceNotFoundException;
import app.domain.models.Client;
import app.domain.models.CompanyClient;
import app.domain.models.NaturalClient;
import app.domain.ports.out.CompanyClientPort;
import app.domain.ports.out.NaturalClientPort;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class ClientLookupService {

    private final NaturalClientPort naturalClientPort;
    private final CompanyClientPort companyClientPort;

    public Client requireExistingClient(String documentNumber) {

        if (documentNumber == null || documentNumber.isBlank()) {
            throw new BusinessException(
                    "El número de documento del cliente asociado es obligatorio"
            );
        }

        NaturalClient naturalClient =
                naturalClientPort.findByDocumentNumber(documentNumber);

        if (naturalClient != null) {
            return naturalClient;
        }

        CompanyClient companyClient =
                companyClientPort.findByDocumentNumber(documentNumber);

        if (companyClient != null) {
            return companyClient;
        }

        throw new ResourceNotFoundException(
                "No existe un cliente registrado con el documento "
                        + documentNumber
        );
    }

    public boolean clientExists(String documentNumber) {

        if (documentNumber == null || documentNumber.isBlank()) {
            return false;
        }

        return naturalClientPort.findByDocumentNumber(documentNumber) != null
                || companyClientPort.findByDocumentNumber(documentNumber) != null;
    }
}
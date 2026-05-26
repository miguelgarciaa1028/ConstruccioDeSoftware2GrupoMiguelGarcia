package app.application.useCases;

import app.domain.models.User;
import app.domain.ports.in.UserInPort;
import app.domain.ports.out.UserPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserManagementUseCase implements UserInPort {

    // ✅ Inyecta el puerto de SALIDA, no el puerto de entrada
    private final UserPort userPort;

    @Override
    public void createNaturalClientUser(User user) {
        userPort.save(user);
    }

    @Override
    public void createBusinessClientUser(User user) {
        userPort.save(user);
    }

    @Override
    public void createEmployeeUser(User user, User requestingUser) {
        userPort.save(user);
    }

    @Override
    public void createTellerUser(User user) {
        userPort.save(user);
    }

    @Override
    public void createCommercialEmployeeUser(User user) {
        userPort.save(user);
    }

    @Override
    public void createServiceAdvisorUser(User user) {
        userPort.save(user);
    }

    @Override
    public void createProductAdvisorUser(User user) {
        userPort.save(user);
    }

    @Override
    public void createCompanyEmployeeUser(User user, User requestingUser) {
        userPort.save(user);
    }

    @Override
    public void createCompanySupervisorUser(User user, User requestingUser) {
        userPort.save(user);
    }

    @Override
    public void createInternalAnalystUser(User user) {
        userPort.save(user);
    }
}
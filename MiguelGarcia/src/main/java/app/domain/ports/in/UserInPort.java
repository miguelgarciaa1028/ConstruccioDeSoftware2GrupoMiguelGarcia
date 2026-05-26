package app.domain.ports.in;
import app.domain.models.User;


public interface UserInPort {
    void createNaturalClientUser(User user);
    void createBusinessClientUser(User user);
    void createEmployeeUser(User user, User requestingUser);
    void createTellerUser(User user);
    void createCommercialEmployeeUser(User user);
    void createServiceAdvisorUser(User user);
    void createProductAdvisorUser(User user);
    void createCompanyEmployeeUser(User user, User requestingUser);
    void createCompanySupervisorUser(User user, User requestingUser);
    void createInternalAnalystUser(User user);
}
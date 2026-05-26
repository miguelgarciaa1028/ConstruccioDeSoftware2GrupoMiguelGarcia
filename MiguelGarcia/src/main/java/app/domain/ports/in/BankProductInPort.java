package app.domain.ports.in;


import app.domain.models.BankAccount;
import app.domain.models.BankProduct;
import app.domain.models.Loan;
import app.domain.models.User;

public interface BankProductInPort {
    void openNaturalClientBankAccount(BankAccount bankAccount, User requestingUser);
    void openBusinessClientBankAccount(BankAccount bankAccount, User requestingUser);
    void requestNaturalClientLoan(Loan loan, User requestingUser);
    void requestBusinessClientLoan(Loan loan, User requestingUser);
    void createBankingProduct(BankProduct product, User requestingUser);
}
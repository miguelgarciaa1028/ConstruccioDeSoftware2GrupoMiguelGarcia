package app.domain.ports.out;
import app.domain.models.BankProduct;
import java.util.List;

public interface BankProductPort {
    void save(BankProduct product);
    BankProduct findById(long productId);
    BankProduct findByProductCode(String productCode);
    List<BankProduct> findByCategory(String category);
    List<BankProduct> findAll();
    boolean existsByProductCode(String productCode);
    void delete(String productCode);
}
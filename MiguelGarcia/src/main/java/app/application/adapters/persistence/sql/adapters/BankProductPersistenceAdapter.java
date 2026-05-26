package app.application.adapters.persistence.sql.adapters;

import app.domain.models.BankProduct;
import app.domain.ports.out.BankProductPort;
import app.application.adapters.persistence.sql.entities.BankProductEntity;
import app.application.adapters.persistence.sql.repositories.BankProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BankProductPersistenceAdapter implements BankProductPort {

    private final BankProductRepository repository;

    @Override
    public void save(BankProduct product) {
        BankProductEntity entity = BankProductEntity.fromDomain(product);
        if (entity == null) throw new IllegalArgumentException("BankProduct no puede ser null");
        repository.save(entity);
    }

    @Override
    public BankProduct findById(long productId) {
        Optional<BankProductEntity> entity = repository.findById(String.valueOf(productId));
        return entity.map(BankProductEntity::toDomain).orElse(null);
    }

    @Override
    public BankProduct findByProductCode(String productCode) {
        if (productCode == null) return null;
        return repository.findByProductCode(productCode)
                .map(BankProductEntity::toDomain)
                .orElse(null);
    }

    @Override
    public List<BankProduct> findByCategory(String category) {
        return repository.findByCategory(category)
                .stream()
                .map(BankProductEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<BankProduct> findAll() {
        return repository.findAll()
                .stream()
                .map(BankProductEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByProductCode(String productCode) {
        return repository.existsByProductCode(productCode);
    }

    @Override
    public void delete(String productCode) {
        repository.deleteByProductCode(productCode);
    }
}
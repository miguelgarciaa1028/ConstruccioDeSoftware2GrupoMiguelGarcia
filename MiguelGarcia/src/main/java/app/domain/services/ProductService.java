package app.domain.services;

import app.domain.exceptions.BusinessException;
import app.domain.exceptions.ConflictException;
import app.domain.exceptions.ResourceNotFoundException;
import app.domain.models.BankProduct;
import app.domain.models.User;
import app.domain.ports.out.BankProductPort;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class ProductService {

    private final BankProductPort bankProductPort;
    private final OperationLogService operationLogService;

    public void createBankingProduct(
            BankProduct product,
            User requestingUser
    ) {

        validateProduct(product);

        if (bankProductPort.existsByProductCode(
                product.getProductCode())) {

            throw new ConflictException(
                    "Ya existe un producto con el código "
                            + product.getProductCode()
            );
        }

        bankProductPort.save(product);

        Map<String, Object> details = new HashMap<>();
        details.put("productCode", product.getProductCode());
        details.put("productName", product.getProductName());
        details.put("category", product.getCategory());
        details.put("requiresApproval", product.isRequiresApproval());

        operationLogService.logCreate(
                "PRODUCT",
                "Bank product created",
                "BankProduct",
                product.getProductCode(),
                details,
                requestingUser
        );
    }

    public BankProduct findById(long productId) {

        BankProduct product =
                bankProductPort.findById(productId);

        if (product == null) {
            throw new ResourceNotFoundException(
                    "Producto bancario no encontrado"
            );
        }

        return product;
    }

    public BankProduct findByProductCode(
            String productCode
    ) {

        if (productCode == null || productCode.isBlank()) {
            throw new BusinessException(
                    "El código del producto es obligatorio"
            );
        }

        BankProduct product =
                bankProductPort.findByProductCode(productCode);

        if (product == null) {
            throw new ResourceNotFoundException(
                    "Producto bancario no encontrado"
            );
        }

        return product;
    }

    public List<BankProduct> findByCategory(
            String category
    ) {

        if (category == null || category.isBlank()) {
            throw new BusinessException(
                    "La categoría es obligatoria"
            );
        }

        return bankProductPort.findByCategory(category);
    }

    public List<BankProduct> findAllProducts() {
        return bankProductPort.findAll();
    }

    public void deleteProduct(
            String productCode,
            User requestingUser
    ) {

        if (productCode == null || productCode.isBlank()) {
            throw new BusinessException(
                    "El código del producto es obligatorio"
            );
        }

        BankProduct existing =
                bankProductPort.findByProductCode(productCode);

        if (existing == null) {
            throw new ResourceNotFoundException(
                    "Producto bancario no encontrado"
            );
        }

        bankProductPort.delete(productCode);

        operationLogService.logDelete(
                "PRODUCT",
                "Bank product deleted",
                "BankProduct",
                productCode,
                requestingUser
        );
    }

    public void updateProduct(
            BankProduct updatedProduct,
            User requestingUser
    ) {

        validateProduct(updatedProduct);

        BankProduct existing =
                bankProductPort.findByProductCode(
                        updatedProduct.getProductCode()
                );

        if (existing == null) {
            throw new ResourceNotFoundException(
                    "Producto bancario no encontrado"
            );
        }

        /*
         * Como el puerto actual no posee update(),
         * se reemplaza usando save().
         * Si posteriormente agregas update()
         * al port, cambia esta línea.
         */
        bankProductPort.save(updatedProduct);

        Map<String, Object> details = new HashMap<>();
        details.put("productName",
                updatedProduct.getProductName());
        details.put("category",
                updatedProduct.getCategory());
        details.put("requiresApproval",
                updatedProduct.isRequiresApproval());

        operationLogService.logUpdate(
                "PRODUCT",
                "Bank product updated",
                "BankProduct",
                updatedProduct.getProductCode(),
                null,
                details,
                requestingUser
        );
    }

    private void validateProduct(
            BankProduct product
    ) {

        if (product == null) {
            throw new BusinessException(
                    "La información del producto es obligatoria"
            );
        }

        if (product.getProductCode() == null
                || product.getProductCode().isBlank()) {

            throw new BusinessException(
                    "El código del producto es obligatorio"
            );
        }

        if (product.getProductName() == null
                || product.getProductName().isBlank()) {

            throw new BusinessException(
                    "El nombre del producto es obligatorio"
            );
        }

        if (product.getCategory() == null
                || product.getCategory().isBlank()) {

            throw new BusinessException(
                    "La categoría del producto es obligatoria"
            );
        }
    }
}
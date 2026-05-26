package app.application.adapters.persistence.sql.repositories;

import app.application.adapters.persistence.sql.entities.TransferEntity;
import app.domain.enums.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface TransferRepository extends JpaRepository<TransferEntity, Long> {

    List<TransferEntity> findByStatus(TransferStatus status);

    List<TransferEntity> findByCreationDateBefore(LocalDateTime date);

    List<TransferEntity> findByCreationDateBeforeAndStatus(
            LocalDateTime date, TransferStatus status);

    @Query("SELECT t FROM TransferEntity t WHERE t.status = app.domain.enums.TransferStatus.PENDING " +
           "AND t.creationDate < :#{T(java.time.LocalDateTime).now().minusMinutes(60)}")
    List<TransferEntity> findPendingExpired();
}
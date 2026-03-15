package anthos.samples.bankofanthos.goalsservice.repository;

import anthos.samples.bankofanthos.goalsservice.model.SavingsTransfer;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SavingsTransferRepository extends JpaRepository<SavingsTransfer, UUID> {
}

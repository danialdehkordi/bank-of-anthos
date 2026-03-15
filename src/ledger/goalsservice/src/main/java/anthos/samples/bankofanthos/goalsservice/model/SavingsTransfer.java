package anthos.samples.bankofanthos.goalsservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "savings_transfers")
public class SavingsTransfer {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne
    private SavingsPlan plan;

    private UUID transactionUuid;
    private Long amount;

    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    @CreationTimestamp
    private LocalDateTime timestamp;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public SavingsPlan getPlan() { return plan; }
    public void setPlan(SavingsPlan plan) { this.plan = plan; }

    public UUID getTransactionUuid() { return transactionUuid; }
    public void setTransactionUuid(UUID transactionUuid) { this.transactionUuid = transactionUuid; }

    public Long getAmount() { return amount; }
    public void setAmount(Long amount) { this.amount = amount; }

    public TransferStatus getStatus() { return status; }
    public void setStatus(TransferStatus status) { this.status = status; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}

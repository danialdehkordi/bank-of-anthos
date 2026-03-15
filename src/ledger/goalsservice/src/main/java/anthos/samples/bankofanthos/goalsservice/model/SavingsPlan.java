package anthos.samples.bankofanthos.goalsservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "savings_plans")
public class SavingsPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne
    private Goal goal;

    private Long amount;

    @Enumerated(EnumType.STRING)
    private Frequency frequency;

    private LocalDate nextTransferDate;

    @Enumerated(EnumType.STRING)
    private PlanStatus status;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Goal getGoal() { return goal; }
    public void setGoal(Goal goal) { this.goal = goal; }

    public Long getAmount() { return amount; }
    public void setAmount(Long amount) { this.amount = amount; }

    public Frequency getFrequency() { return frequency; }
    public void setFrequency(Frequency frequency) { this.frequency = frequency; }

    public LocalDate getNextTransferDate() { return nextTransferDate; }
    public void setNextTransferDate(LocalDate nextTransferDate) { this.nextTransferDate = nextTransferDate; }

    public PlanStatus getStatus() { return status; }
    public void setStatus(PlanStatus status) { this.status = status; }
}

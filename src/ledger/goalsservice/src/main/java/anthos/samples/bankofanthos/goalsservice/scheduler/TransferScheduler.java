package anthos.samples.bankofanthos.goalsservice.scheduler;

import anthos.samples.bankofanthos.goalsservice.dto.TransactionRequestDTO;
import anthos.samples.bankofanthos.goalsservice.model.Frequency;
import anthos.samples.bankofanthos.goalsservice.model.SavingsPlan;
import anthos.samples.bankofanthos.goalsservice.model.SavingsTransfer;
import anthos.samples.bankofanthos.goalsservice.model.TransferStatus;
import anthos.samples.bankofanthos.goalsservice.repository.SavingsPlanRepository;
import anthos.samples.bankofanthos.goalsservice.repository.SavingsTransferRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class TransferScheduler {

    private static final Logger LOGGER = LogManager.getLogger(TransferScheduler.class);

    @Autowired
    private SavingsPlanRepository planRepository;

    @Autowired
    private SavingsTransferRepository transferRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${services.ledger.url}")
    private String ledgerApiUrl;

    @Value("${services.balance.url}")
    private String balanceApiUrl;

    @Value("${LOCAL_ROUTING_NUM}")
    private String localRoutingNum;

    @Scheduled(fixedRate = 3600000) // Every hour
    public void processTransfers() {
        LOGGER.info("Starting automated savings transfers process");
        // Find all active plans where nextTransferDate <= now
        // This is a simplified fetch, ideally use a custom query for efficiency
        planRepository.findAll().stream()
                .filter(p -> p.getStatus().name().equals("ACTIVE"))
                .filter(p -> p.getNextTransferDate().isBefore(LocalDate.now()) || p.getNextTransferDate().isEqual(LocalDate.now()))
                .forEach(this::executeTransfer);
    }

    private void executeTransfer(SavingsPlan plan) {
        LOGGER.info("Executing transfer for goal: " + plan.getGoal().getName());
        
        // 1. Check balance (simplified)
        // 2. Execute transfer via ledgerwriter
        
        String requestUuid = UUID.randomUUID().toString();
        TransactionRequestDTO request = new TransactionRequestDTO(
            plan.getGoal().getUserId(),
            localRoutingNum,
            "SAVINGS_" + plan.getGoal().getUserId(), // Simplified savings account
            localRoutingNum,
            plan.getAmount().intValue(),
            requestUuid
        );
        
        try {
            // Note: In a real app, we need a service token or a way to authenticating internal calls
            // For this demo, we assume ledgerwriter might not check internal service auth or we'd 
            // need to provide a system token.
            restTemplate.postForEntity(ledgerApiUrl, request, String.class);
            
            SavingsTransfer transfer = new SavingsTransfer();
            transfer.setPlan(plan);
            transfer.setAmount(plan.getAmount());
            transfer.setTransactionUuid(UUID.fromString(requestUuid));
            transfer.setStatus(TransferStatus.SUCCESS);
            transferRepository.save(transfer);
            
            // Update next transfer date
            plan.setNextTransferDate(calculateNextDate(plan.getNextTransferDate(), plan.getFrequency()));
            planRepository.save(plan);
            
            LOGGER.info("Transfer successful for goal: " + plan.getGoal().getName());
        } catch (Exception e) {
            LOGGER.error("Transfer failed for goal: " + plan.getGoal().getName(), e);
            // Record failed transfer
            SavingsTransfer transfer = new SavingsTransfer();
            transfer.setPlan(plan);
            transfer.setAmount(plan.getAmount());
            transfer.setStatus(TransferStatus.FAILED);
            transferRepository.save(transfer);
        }
    }

    private LocalDate calculateNextDate(LocalDate current, Frequency frequency) {
        return switch (frequency) {
            case WEEKLY -> current.plusWeeks(1);
            case BIWEEKLY -> current.plusWeeks(2);
            case MONTHLY -> current.plusMonths(1);
        };
    }
}

package anthos.samples.bankofanthos.goalsservice.scheduler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import anthos.samples.bankofanthos.goalsservice.model.Frequency;
import anthos.samples.bankofanthos.goalsservice.model.Goal;
import anthos.samples.bankofanthos.goalsservice.model.PlanStatus;
import anthos.samples.bankofanthos.goalsservice.model.SavingsPlan;
import anthos.samples.bankofanthos.goalsservice.repository.SavingsPlanRepository;
import anthos.samples.bankofanthos.goalsservice.repository.SavingsTransferRepository;
import java.time.LocalDate;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

class TransferSchedulerTest {

    @Mock
    private SavingsPlanRepository planRepository;

    @Mock
    private SavingsTransferRepository transferRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private TransferScheduler scheduler;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(scheduler, "ledgerApiUrl", "http://ledger");
        ReflectionTestUtils.setField(scheduler, "localRoutingNum", "123456789");
    }

    @Test
    void testProcessTransfersNoActivePlans() {
        when(planRepository.findAll()).thenReturn(Collections.emptyList());
        scheduler.processTransfers();
        verify(restTemplate, never()).postForEntity(anyString(), any(), eq(String.class));
    }

    @Test
    void testProcessTransfersWithDuePlan() {
        Goal goal = new Goal();
        goal.setName("Test");
        goal.setUserId("user1");

        SavingsPlan plan = new SavingsPlan();
        plan.setGoal(goal);
        plan.setStatus(PlanStatus.ACTIVE);
        plan.setAmount(500L);
        plan.setFrequency(Frequency.WEEKLY);
        plan.setNextTransferDate(LocalDate.now().minusDays(1));

        when(planRepository.findAll()).thenReturn(Collections.singletonList(plan));

        scheduler.processTransfers();

        verify(restTemplate).postForEntity(anyString(), any(), eq(String.class));
        verify(transferRepository).save(any());
        verify(planRepository).save(plan);
        // Next date should be 1 week after the previous next date
        assertEquals(LocalDate.now().minusDays(1).plusWeeks(1), plan.getNextTransferDate());
    }
}

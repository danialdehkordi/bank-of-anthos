package anthos.samples.bankofanthos.goalsservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import anthos.samples.bankofanthos.goalsservice.model.Goal;
import anthos.samples.bankofanthos.goalsservice.model.GoalStatus;
import anthos.samples.bankofanthos.goalsservice.model.SavingsPlan;
import anthos.samples.bankofanthos.goalsservice.repository.GoalRepository;
import anthos.samples.bankofanthos.goalsservice.repository.SavingsPlanRepository;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class GoalServiceTest {

    @Mock
    private GoalRepository goalRepository;

    @Mock
    private SavingsPlanRepository planRepository;

    @Mock
    private GoalRecommendationService recommendationService;

    @InjectMocks
    private GoalService goalService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateGoal() {
        Goal goal = new Goal();
        goal.setUserId("12345");
        goal.setName("Test Goal");
        goal.setTargetAmount(1000L);
        goal.setTargetDate(LocalDate.now().plusMonths(1));

        when(goalRepository.save(any(Goal.class))).thenReturn(goal);
        when(recommendationService.recommendPlan(any(Goal.class), anyString())).thenReturn(new SavingsPlan());

        Goal created = goalService.createGoal(goal, "Bearer token");

        assertNotNull(created);
        assertEquals(GoalStatus.ACTIVE, created.getStatus());
        verify(goalRepository).save(goal);
        verify(planRepository).save(any(SavingsPlan.class));
    }
}

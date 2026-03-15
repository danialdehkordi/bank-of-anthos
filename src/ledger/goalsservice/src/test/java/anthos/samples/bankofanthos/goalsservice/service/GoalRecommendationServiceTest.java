package anthos.samples.bankofanthos.goalsservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import anthos.samples.bankofanthos.goalsservice.dto.TransactionDTO;
import anthos.samples.bankofanthos.goalsservice.model.Frequency;
import anthos.samples.bankofanthos.goalsservice.model.Goal;
import anthos.samples.bankofanthos.goalsservice.model.SavingsPlan;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

class GoalRecommendationServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private GoalRecommendationService recommendationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRecommendPlan() {
        Goal goal = new Goal();
        goal.setUserId("12345");
        goal.setTargetAmount(2800L); // $28.00
        goal.setTargetDate(LocalDate.now().plusWeeks(4));

        List<TransactionDTO> history = new ArrayList<>();
        ResponseEntity<List<TransactionDTO>> responseEntity = ResponseEntity.ok(history);

        when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.GET),
            any(HttpEntity.class),
            any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        SavingsPlan plan = recommendationService.recommendPlan(goal, "Bearer token");

        assertNotNull(plan);
        assertEquals(Frequency.WEEKLY, plan.getFrequency());
        // 2800 / 4 weeks = 700
        assertEquals(700L, plan.getAmount());
    }

    @Test
    void testRecommendPlanNearDate() {
        Goal goal = new Goal();
        goal.setUserId("12345");
        goal.setTargetAmount(1000L);
        goal.setTargetDate(LocalDate.now().plusDays(2)); // Less than a week

        List<TransactionDTO> history = new ArrayList<>();
        ResponseEntity<List<TransactionDTO>> responseEntity = ResponseEntity.ok(history);

        when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.GET),
            any(HttpEntity.class),
            any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        SavingsPlan plan = recommendationService.recommendPlan(goal, "Bearer token");

        assertNotNull(plan);
        // Math.max(1, daysUntil / 7) = 1
        assertEquals(1000L, plan.getAmount());
    }
}

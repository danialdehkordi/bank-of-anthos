package anthos.samples.bankofanthos.goalsservice.service;

import anthos.samples.bankofanthos.goalsservice.dto.TransactionDTO;
import anthos.samples.bankofanthos.goalsservice.model.Frequency;
import anthos.samples.bankofanthos.goalsservice.model.Goal;
import anthos.samples.bankofanthos.goalsservice.model.SavingsPlan;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GoalRecommendationService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${services.history.url}")
    private String historyApiUrl;

    /**
     * Recommends a savings plan based on the goal and user's transaction history.
     */
    public SavingsPlan recommendPlan(Goal goal, String bearerToken) {
        List<TransactionDTO> history = fetchTransactionHistory(goal.getUserId(), bearerToken);
        
        // Simple recommendation logic:
        // 1. Calculate the total days until the target date.
        // 2. Default to Weekly frequency.
        // 3. Calculate the weekly amount needed.
        // 4. (Optional) In a real app, we'd check if the user's average spending allows this.
        
        long daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), goal.getTargetDate());
        if (daysUntil <= 0) {
            daysUntil = 30; // Default to 30 days if date is in the past or today
        }
        
        long weeks = Math.max(1, daysUntil / 7);
        long weeklyAmount = goal.getTargetAmount() / weeks;
        
        SavingsPlan plan = new SavingsPlan();
        plan.setGoal(goal);
        plan.setAmount(weeklyAmount);
        plan.setFrequency(Frequency.WEEKLY);
        plan.setNextTransferDate(LocalDate.now().plusWeeks(1));
        
        return plan;
    }

    private List<TransactionDTO> fetchTransactionHistory(String userId, String bearerToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", bearerToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        
        String url = historyApiUrl + "/" + userId;
        ResponseEntity<List<TransactionDTO>> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            entity,
            new ParameterizedTypeReference<List<TransactionDTO>>() {}
        );
        
        return response.getBody();
    }
}

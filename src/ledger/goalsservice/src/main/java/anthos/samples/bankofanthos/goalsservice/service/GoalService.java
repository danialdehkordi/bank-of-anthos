package anthos.samples.bankofanthos.goalsservice.service;

import anthos.samples.bankofanthos.goalsservice.model.Goal;
import anthos.samples.bankofanthos.goalsservice.model.GoalStatus;
import anthos.samples.bankofanthos.goalsservice.model.PlanStatus;
import anthos.samples.bankofanthos.goalsservice.model.SavingsPlan;
import anthos.samples.bankofanthos.goalsservice.repository.GoalRepository;
import anthos.samples.bankofanthos.goalsservice.repository.SavingsPlanRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GoalService {

    @Autowired
    private GoalRepository goalRepository;

    @Autowired
    private SavingsPlanRepository planRepository;

    @Autowired
    private GoalRecommendationService recommendationService;

    public List<Goal> getGoalsForUser(String userId) {
        return goalRepository.findByUserId(userId);
    }

    public Optional<Goal> getGoal(UUID id) {
        return goalRepository.findById(id);
    }

    @Transactional
    public Goal createGoal(Goal goal, String bearerToken) {
        goal.setStatus(GoalStatus.ACTIVE);
        Goal savedGoal = goalRepository.save(goal);
        
        SavingsPlan recommendedPlan = recommendationService.recommendPlan(savedGoal, bearerToken);
        recommendedPlan.setStatus(PlanStatus.PENDING_APPROVAL);
        planRepository.save(recommendedPlan);
        
        return savedGoal;
    }

    @Transactional
    public void approvePlan(UUID goalId, SavingsPlan approvedPlan) {
        // In a real app, we'd verify the goal belongs to the user
        // and update the existing pending plan or create the new one.
        approvedPlan.setStatus(PlanStatus.ACTIVE);
        planRepository.save(approvedPlan);
    }

    @Transactional
    public void updateGoalStatus(UUID id, GoalStatus status) {
        goalRepository.findById(id).ifPresent(goal -> {
            goal.setStatus(status);
            goalRepository.save(goal);
        });
    }
}

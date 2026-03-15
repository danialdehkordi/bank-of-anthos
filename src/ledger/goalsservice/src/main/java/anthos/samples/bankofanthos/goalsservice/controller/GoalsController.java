package anthos.samples.bankofanthos.goalsservice.controller;

import anthos.samples.bankofanthos.goalsservice.model.Goal;
import anthos.samples.bankofanthos.goalsservice.model.GoalStatus;
import anthos.samples.bankofanthos.goalsservice.model.SavingsPlan;
import anthos.samples.bankofanthos.goalsservice.service.GoalService;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.interfaces.DecodedJWT;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/goals")
public class GoalsController {

    @Autowired
    private GoalService goalService;

    @Autowired
    private JWTVerifier verifier;

    @GetMapping
    public ResponseEntity<?> listGoals(@RequestHeader("Authorization") String bearerToken) {
        String userId = getUserIdFromToken(bearerToken);
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        
        List<Goal> goals = goalService.getGoalsForUser(userId);
        return ResponseEntity.ok(goals);
    }

    @PostMapping
    public ResponseEntity<?> createGoal(@RequestHeader("Authorization") String bearerToken, @RequestBody Goal goal) {
        String userId = getUserIdFromToken(bearerToken);
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        
        goal.setUserId(userId);
        Goal savedGoal = goalService.createGoal(goal, bearerToken);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedGoal);
    }

    @GetMapping("/{goalId}")
    public ResponseEntity<?> getGoal(@RequestHeader("Authorization") String bearerToken, @PathVariable UUID goalId) {
        String userId = getUserIdFromToken(bearerToken);
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        
        return goalService.getGoal(goalId)
                .filter(g -> g.getUserId().equals(userId))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{goalId}/approve-plan")
    public ResponseEntity<?> approvePlan(@RequestHeader("Authorization") String bearerToken, 
                                        @PathVariable UUID goalId, 
                                        @RequestBody SavingsPlan plan) {
        String userId = getUserIdFromToken(bearerToken);
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        
        // Verify goal ownership
        Optional<Goal> goal = goalService.getGoal(goalId);
        if (goal.isEmpty() || !goal.get().getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        plan.setGoal(goal.get());
        goalService.approvePlan(goalId, plan);
        return ResponseEntity.ok().build();
    }

    private String getUserIdFromToken(String bearerToken) {
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            bearerToken = bearerToken.split("Bearer ")[1];
        } else {
            return null;
        }
        try {
            DecodedJWT jwt = verifier.verify(bearerToken);
            return jwt.getClaim("acct").asString();
        } catch (Exception e) {
            return null;
        }
    }
}

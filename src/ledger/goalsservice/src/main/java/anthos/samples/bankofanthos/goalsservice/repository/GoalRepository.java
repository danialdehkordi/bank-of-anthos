package anthos.samples.bankofanthos.goalsservice.repository;

import anthos.samples.bankofanthos.goalsservice.model.Goal;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GoalRepository extends JpaRepository<Goal, UUID> {
    List<Goal> findByUserId(String userId);
}

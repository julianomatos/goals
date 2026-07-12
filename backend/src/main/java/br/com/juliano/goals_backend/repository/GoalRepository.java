package br.com.juliano.goals_backend.repository;

import br.com.juliano.goals_backend.model.Goal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {
    // Operações CRUD básicas herdadas do JpaRepository:
    // findAll(), findById(), save(), deleteById(), existsById()
}

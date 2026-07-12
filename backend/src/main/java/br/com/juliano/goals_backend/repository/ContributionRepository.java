package br.com.juliano.goals_backend.repository;

import br.com.juliano.goals_backend.model.Contribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ContributionRepository extends JpaRepository<Contribution, Long> {

    /**
     * Retorna todos os aportes de uma meta, ordenados do mais recente para o mais antigo.
     * Usado na listagem de aportes e no cálculo de média mensal para projeção.
     */
    List<Contribution> findByGoalIdOrderByDataDesc(Long goalId);

    /**
     * Soma total dos valores de aportes de uma meta.
     * Usado pelo GoalService para recalcular valorAtual após cada aporte.
     */
    @Query("SELECT COALESCE(SUM(c.valor), 0) FROM Contribution c WHERE c.goal.id = :goalId")
    BigDecimal sumValorByGoalId(@Param("goalId") Long goalId);

    /**
     * Retorna aportes de uma meta a partir de uma data específica.
     * Usado para calcular a média dos últimos 3 meses na projeção de conclusão.
     */
    @Query("SELECT c FROM Contribution c WHERE c.goal.id = :goalId AND c.data >= :desde ORDER BY c.data DESC")
    List<Contribution> findByGoalIdAndDataAfter(@Param("goalId") Long goalId, @Param("desde") LocalDate desde);
}

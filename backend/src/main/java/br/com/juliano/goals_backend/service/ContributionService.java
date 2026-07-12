package br.com.juliano.goals_backend.service;

import br.com.juliano.goals_backend.dto.request.ContributionRequestDTO;
import br.com.juliano.goals_backend.dto.response.ContributionResponseDTO;
import br.com.juliano.goals_backend.exception.ResourceNotFoundException;
import br.com.juliano.goals_backend.model.Contribution;
import br.com.juliano.goals_backend.model.Goal;
import br.com.juliano.goals_backend.repository.ContributionRepository;
import br.com.juliano.goals_backend.repository.GoalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ContributionService {

    private final ContributionRepository contributionRepository;
    private final GoalRepository goalRepository;

    public ContributionService(ContributionRepository contributionRepository,
                               GoalRepository goalRepository) {
        this.contributionRepository = contributionRepository;
        this.goalRepository = goalRepository;
    }

    /**
     * Registra um novo aporte para a meta e recalcula valorAtual.
     *
     * @Transactional é obrigatório aqui: escrevemos em duas tabelas (contributions e goals)
     * dentro da mesma operação. Se qualquer parte falhar, o rollback garante consistência.
     */
    @Transactional
    public ContributionResponseDTO addContribution(Long goalId, ContributionRequestDTO dto) {
        Goal goal = findGoalOrThrow(goalId);

        Contribution contribution = new Contribution(
                goal,
                dto.valor(),
                dto.data(),
                dto.observacao()
        );
        contributionRepository.save(contribution);

        // Recalcula valorAtual como a soma real de todos os aportes da meta.
        // Nunca incrementamos diretamente: soma re-derivada garante consistência total.
        BigDecimal novoValorAtual = contributionRepository.sumValorByGoalId(goalId);
        goal.setValorAtual(novoValorAtual);
        goalRepository.save(goal);

        return ContributionResponseDTO.fromContribution(contribution);
    }

    /**
     * Lista todos os aportes de uma meta, do mais recente ao mais antigo.
     */
    public List<ContributionResponseDTO> listByGoal(Long goalId) {
        findGoalOrThrow(goalId); // garante 404 se a meta não existir
        return contributionRepository.findByGoalIdOrderByDataDesc(goalId)
                .stream()
                .map(ContributionResponseDTO::fromContribution)
                .toList();
    }

    // -------------------------------------------------------------------------

    private Goal findGoalOrThrow(Long id) {
        return goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meta não encontrada com id: " + id));
    }
}

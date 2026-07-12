package br.com.juliano.goals_backend.service;

import br.com.juliano.goals_backend.dto.request.GoalRequestDTO;
import br.com.juliano.goals_backend.dto.response.GoalResponseDTO;
import br.com.juliano.goals_backend.dto.response.ProjectionResponseDTO;
import br.com.juliano.goals_backend.exception.ResourceNotFoundException;
import br.com.juliano.goals_backend.model.Contribution;
import br.com.juliano.goals_backend.model.Goal;
import br.com.juliano.goals_backend.model.StatusMeta;
import br.com.juliano.goals_backend.repository.ContributionRepository;
import br.com.juliano.goals_backend.repository.GoalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class GoalService {

    private final GoalRepository goalRepository;
    private final ContributionRepository contributionRepository;
    private final Clock clock;

    public GoalService(GoalRepository goalRepository,
                       ContributionRepository contributionRepository,
                       Clock clock) {
        this.goalRepository = goalRepository;
        this.contributionRepository = contributionRepository;
        this.clock = clock;
    }

    // =========================================================================
    // CRUD
    // =========================================================================

    public List<GoalResponseDTO> listAll() {
        return goalRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public GoalResponseDTO findById(Long id) {
        Goal goal = findGoalOrThrow(id);
        return toResponseDTO(goal);
    }

    @Transactional
    public GoalResponseDTO create(GoalRequestDTO dto) {
        Goal goal = new Goal(dto.titulo(), dto.valorAlvo(), dto.dataAlvo(), dto.categoria());
        goal = goalRepository.save(goal);
        return toResponseDTO(goal);
    }

    @Transactional
    public GoalResponseDTO update(Long id, GoalRequestDTO dto) {
        Goal goal = findGoalOrThrow(id);
        goal.setTitulo(dto.titulo());
        goal.setValorAlvo(dto.valorAlvo());
        goal.setDataAlvo(dto.dataAlvo());
        goal.setCategoria(dto.categoria());
        goal = goalRepository.save(goal);
        return toResponseDTO(goal);
    }

    @Transactional
    public void delete(Long id) {
        Goal goal = findGoalOrThrow(id);
        goalRepository.delete(goal);
    }

    // =========================================================================
    // Projeção de conclusão (endpoint GET /api/goals/{id}/projection)
    // =========================================================================

    public ProjectionResponseDTO getProjection(Long id) {
        Goal goal = findGoalOrThrow(id);
        LocalDate today = LocalDate.now(clock);

        BigDecimal valorAtual = goal.getValorAtual();
        BigDecimal valorAlvo = goal.getValorAlvo();
        BigDecimal valorRestante = valorAlvo.subtract(valorAtual);

        // Meta já concluída: projeção trivial, sem data estimada no futuro
        if (valorRestante.compareTo(BigDecimal.ZERO) <= 0) {
            BigDecimal media = calcularMediaMensal(id, today);
            return new ProjectionResponseDTO(today, 0L, media, null, false);
        }

        BigDecimal sugestao = calcularSugestaoAporteMensal(valorAtual, valorAlvo, today, goal.getDataAlvo());

        // Tenta calcular média com aportes dos últimos 3 meses
        LocalDate tresMesesAtras = today.minusMonths(3);
        List<Contribution> recentes = contributionRepository.findByGoalIdAndDataAfter(id, tresMesesAtras);

        BigDecimal media;
        if (!recentes.isEmpty()) {
            // Janela fixa de 3 meses — divide sempre por 3 para refletir média mensal real
            BigDecimal soma = somarValores(recentes);
            media = soma.divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
        } else {
            // Menos de 3 meses de histórico: usa todo o histórico disponível
            List<Contribution> todos = contributionRepository.findByGoalIdOrderByDataDesc(id);
            if (todos.isEmpty()) {
                // Sem aportes: não é possível projetar
                return new ProjectionResponseDTO(null, null, null, sugestao, true);
            }
            // Divide pela amplitude real em meses (mínimo 1 para evitar divisão por zero)
            LocalDate maisAntigo = todos.get(todos.size() - 1).getData();
            long mesesHistorico = Math.max(1, ChronoUnit.MONTHS.between(maisAntigo, today));
            BigDecimal soma = somarValores(todos);
            media = soma.divide(BigDecimal.valueOf(mesesHistorico), 2, RoundingMode.HALF_UP);
        }

        // Média zero significa que todos os aportes somam zero (dado corrompido ou edge case)
        if (media.compareTo(BigDecimal.ZERO) == 0) {
            return new ProjectionResponseDTO(null, null, BigDecimal.ZERO, sugestao, true);
        }

        // Meses para concluir = teto(valorRestante / mediaAporteMensal)
        long mesesParaConcluir = valorRestante
                .divide(media, 0, RoundingMode.CEILING)
                .longValue();
        LocalDate dataEstimada = today.plusMonths(mesesParaConcluir);

        return new ProjectionResponseDTO(dataEstimada, mesesParaConcluir, media, sugestao, false);
    }

    // =========================================================================
    // Cálculos de negócio — package-private para permitir testes unitários diretos
    // =========================================================================

    /**
     * Calcula o progresso percentual da meta.
     * valorAlvo é validado como > 0 na entrada, mas tratamos defensivamente.
     */
    BigDecimal calculateProgress(BigDecimal valorAtual, BigDecimal valorAlvo) {
        if (valorAlvo == null || valorAlvo.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return valorAtual
                .divide(valorAlvo, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Determina o status da meta de forma derivada (nunca persistido como fonte da verdade).
     * Usa Clock injetável para que testes possam controlar o "hoje".
     *
     * Regras (em ordem de prioridade):
     * 1. CONCLUIDA se valorAtual >= valorAlvo
     * 2. ATRASADA  se hoje > dataAlvo e não concluída
     * 3. EM_ANDAMENTO caso contrário
     */
    StatusMeta calculateStatus(BigDecimal valorAtual, BigDecimal valorAlvo, LocalDate dataAlvo) {
        if (valorAtual.compareTo(valorAlvo) >= 0) {
            return StatusMeta.CONCLUIDA;
        }
        LocalDate today = LocalDate.now(clock);
        if (today.isAfter(dataAlvo)) {
            return StatusMeta.ATRASADA;
        }
        return StatusMeta.EM_ANDAMENTO;
    }

    /**
     * Calcula o valor de aporte mensal necessário para atingir o valorAlvo até dataAlvo.
     * Retorna null se mesesRestantes <= 0 (meta vencida ou no mesmo mês) — nunca divide por zero.
     */
    BigDecimal calcularSugestaoAporteMensal(BigDecimal valorAtual, BigDecimal valorAlvo,
                                            LocalDate hoje, LocalDate dataAlvo) {
        long mesesRestantes = ChronoUnit.MONTHS.between(hoje, dataAlvo);
        if (mesesRestantes <= 0) {
            return null;
        }
        BigDecimal valorRestante = valorAlvo.subtract(valorAtual);
        if (valorRestante.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return valorRestante.divide(BigDecimal.valueOf(mesesRestantes), 2, RoundingMode.HALF_UP);
    }

    // =========================================================================
    // Helpers privados
    // =========================================================================

    private Goal findGoalOrThrow(Long id) {
        return goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meta não encontrada com id: " + id));
    }

    private GoalResponseDTO toResponseDTO(Goal goal) {
        StatusMeta status = calculateStatus(goal.getValorAtual(), goal.getValorAlvo(), goal.getDataAlvo());
        BigDecimal progresso = calculateProgress(goal.getValorAtual(), goal.getValorAlvo());
        return GoalResponseDTO.fromGoal(goal, status, progresso);
    }

    private BigDecimal somarValores(List<Contribution> contributions) {
        return contributions.stream()
                .map(Contribution::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calcularMediaMensal(Long goalId, LocalDate today) {
        LocalDate tresMesesAtras = today.minusMonths(3);
        List<Contribution> recentes = contributionRepository.findByGoalIdAndDataAfter(goalId, tresMesesAtras);
        if (recentes.isEmpty()) {
            return null;
        }
        return somarValores(recentes).divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
    }
}

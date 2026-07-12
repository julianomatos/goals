package br.com.juliano.goals_backend.dto.response;

import br.com.juliano.goals_backend.model.CategoriaMeta;
import br.com.juliano.goals_backend.model.Goal;
import br.com.juliano.goals_backend.model.StatusMeta;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de saída para Goal.
 * status e progressoPercentual são campos calculados pelo GoalService — nunca vindos da Entity diretamente.
 * Criado via factory method fromGoal() para manter a conversão centralizada aqui, fora do service/controller.
 */
public record GoalResponseDTO(

        Long id,
        String titulo,
        BigDecimal valorAlvo,
        BigDecimal valorAtual,
        LocalDate dataAlvo,
        CategoriaMeta categoria,
        StatusMeta status,
        BigDecimal progressoPercentual

) {
    /**
     * Converte uma entidade Goal + campos calculados em DTO de resposta.
     * O status e progresso já devem ter sido calculados pelo GoalService antes de chamar este método.
     */
    public static GoalResponseDTO fromGoal(Goal goal, StatusMeta status, BigDecimal progressoPercentual) {
        return new GoalResponseDTO(
                goal.getId(),
                goal.getTitulo(),
                goal.getValorAlvo(),
                goal.getValorAtual(),
                goal.getDataAlvo(),
                goal.getCategoria(),
                status,
                progressoPercentual
        );
    }
}

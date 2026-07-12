package br.com.juliano.goals_backend.dto.response;

import br.com.juliano.goals_backend.model.Contribution;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de saída para Contribution.
 * Expõe goalId em vez do objeto Goal completo para evitar referência circular e manter a resposta enxuta.
 */
public record ContributionResponseDTO(

        Long id,
        Long goalId,
        BigDecimal valor,
        LocalDate data,
        String observacao

) {
    /**
     * Converte uma entidade Contribution em DTO de resposta.
     */
    public static ContributionResponseDTO fromContribution(Contribution contribution) {
        return new ContributionResponseDTO(
                contribution.getId(),
                contribution.getGoal().getId(),
                contribution.getValor(),
                contribution.getData(),
                contribution.getObservacao()
        );
    }
}

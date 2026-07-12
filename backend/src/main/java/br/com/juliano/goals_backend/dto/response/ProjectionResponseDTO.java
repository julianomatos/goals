package br.com.juliano.goals_backend.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de saída para o endpoint GET /api/goals/{id}/projection.
 *
 * Campos podem ser null quando há dados insuficientes para calcular a projeção
 * (menos de 1 mês de histórico de aportes). Neste caso, dadosInsuficientes = true.
 *
 * Regras de negócio refletidas aqui:
 * - dataEstimadaConclusao: null se não houver aportes suficientes
 * - sugestaoAporteMensal: null se mesesRestantes <= 0 (meta vencida ou concluída)
 * - mediaAporteMensal: null se não houver aportes
 */
public record ProjectionResponseDTO(

        /** Data estimada de conclusão com base na média de aportes. Null se dados insuficientes. */
        LocalDate dataEstimadaConclusao,

        /** Quantidade de meses restantes até a data estimada. Null se dados insuficientes. */
        Long mesesRestantes,

        /** Média mensal de aportes dos últimos 3 meses (ou todo o histórico se menor). Null se sem aportes. */
        BigDecimal mediaAporteMensal,

        /**
         * Valor de aporte mensal sugerido para atingir o valorAlvo até dataAlvo.
         * Null se mesesRestantes <= 0 (meta vencida ou concluída).
         */
        BigDecimal sugestaoAporteMensal,

        /** Indica explicitamente quando não há dados suficientes para projeção confiável. */
        boolean dadosInsuficientes

) {}

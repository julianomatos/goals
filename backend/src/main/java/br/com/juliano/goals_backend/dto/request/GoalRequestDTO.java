package br.com.juliano.goals_backend.dto.request;

import br.com.juliano.goals_backend.model.CategoriaMeta;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada para criação e edição de metas.
 * A validação @Future em dataAlvo garante que o prazo esteja no futuro.
 * valorAtual e status são campos derivados — nunca recebidos do cliente.
 */
public record GoalRequestDTO(

        @NotBlank(message = "O título é obrigatório")
        @Size(max = 100, message = "O título deve ter no máximo 100 caracteres")
        String titulo,

        @NotNull(message = "O valor alvo é obrigatório")
        @Positive(message = "O valor alvo deve ser maior que zero")
        BigDecimal valorAlvo,

        @NotNull(message = "A data alvo é obrigatória")
        @Future(message = "A data alvo deve ser uma data futura")
        LocalDate dataAlvo,

        @NotNull(message = "A categoria é obrigatória")
        CategoriaMeta categoria

) {}

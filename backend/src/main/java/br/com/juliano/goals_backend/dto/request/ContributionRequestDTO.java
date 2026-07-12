package br.com.juliano.goals_backend.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada para registro de aporte em uma meta.
 * data não pode ser futura — aportes só podem ser registrados para hoje ou datas passadas.
 */
public record ContributionRequestDTO(

        @NotNull(message = "O valor do aporte é obrigatório")
        @Positive(message = "O valor do aporte deve ser maior que zero")
        BigDecimal valor,

        @NotNull(message = "A data do aporte é obrigatória")
        @PastOrPresent(message = "A data do aporte não pode ser futura")
        LocalDate data,

        @Size(max = 255, message = "A observação deve ter no máximo 255 caracteres")
        String observacao

) {}

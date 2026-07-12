package br.com.juliano.goals_backend.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato padronizado de resposta de erro para todos os endpoints.
 *
 * Para erros simples (404, 400 de regra de negócio):
 *   { timestamp, status, erro, mensagem, path }
 *
 * Para erros de validação de campos:
 *   { timestamp, status, erro, mensagem, path, campos: { campo: "mensagem de erro" } }
 */
public record ApiErrorResponse(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String path,
        Map<String, String> campos  // null para erros sem campo específico
) {
    /** Construtor conveniente para erros sem lista de campos (404, 400 de regra). */
    public ApiErrorResponse(int status, String erro, String mensagem, String path) {
        this(LocalDateTime.now(), status, erro, mensagem, path, null);
    }

    /** Construtor conveniente para erros de validação com campos. */
    public ApiErrorResponse(int status, String erro, String mensagem, String path,
                            Map<String, String> campos) {
        this(LocalDateTime.now(), status, erro, mensagem, path, campos);
    }
}

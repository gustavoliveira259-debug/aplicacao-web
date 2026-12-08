package br.com.medpro.api.domain.consulta;

import jakarta.validation.constraints.NotNull;

/**
 * Dados recebidos para o cancelamento de uma consulta.
 * O motivo e obrigatorio e limitado aos valores do enum MotivoCancelamento.
 */
public record DadosCancelamentoConsulta(
        @NotNull
        Long idConsulta,

        @NotNull
        MotivoCancelamento motivo) {
}

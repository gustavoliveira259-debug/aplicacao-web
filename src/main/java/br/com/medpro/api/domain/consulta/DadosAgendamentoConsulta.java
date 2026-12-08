package br.com.medpro.api.domain.consulta;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

/**
 * Dados recebidos para o agendamento de uma consulta.
 * O medico e opcional: quando nao informado, a API escolhe aleatoriamente
 * um medico disponivel naquela data/hora.
 */
public record DadosAgendamentoConsulta(
        @NotNull
        Long idPaciente,

        Long idMedico,

        @NotNull
        @Future(message = "deve ser uma data/hora futura")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime data) {
}

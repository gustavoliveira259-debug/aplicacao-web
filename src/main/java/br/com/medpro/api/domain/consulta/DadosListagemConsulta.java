package br.com.medpro.api.domain.consulta;

import java.time.LocalDateTime;

/**
 * Item da listagem de consultas. O par cancelada/motivoCancelamento
 * permite identificar as consultas canceladas na resposta.
 */
public record DadosListagemConsulta(
        Long id,
        String paciente,
        String medico,
        LocalDateTime data,
        boolean cancelada,
        MotivoCancelamento motivoCancelamento) {

    public DadosListagemConsulta(Consulta consulta) {
        this(consulta.getId(),
                consulta.getPaciente().getNome(),
                consulta.getMedico().getNome(),
                consulta.getData(),
                consulta.isCancelada(),
                consulta.getMotivoCancelamento());
    }

}

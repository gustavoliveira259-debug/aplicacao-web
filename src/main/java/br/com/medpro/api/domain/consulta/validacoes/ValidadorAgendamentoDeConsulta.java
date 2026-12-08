package br.com.medpro.api.domain.consulta.validacoes;

import br.com.medpro.api.domain.consulta.DadosAgendamentoConsulta;

/**
 * Contrato das regras de negocio do agendamento de consultas.
 * Cada regra vive em sua propria classe e todas sao injetadas no
 * servico de agendamento como uma lista, de modo que incluir uma nova
 * regra nao exige alterar o servico nem o controller.
 */
public interface ValidadorAgendamentoDeConsulta {

    void validar(DadosAgendamentoConsulta dados);

}

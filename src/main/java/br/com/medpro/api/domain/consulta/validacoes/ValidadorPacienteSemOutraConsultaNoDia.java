package br.com.medpro.api.domain.consulta.validacoes;

import java.time.LocalTime;

import org.springframework.stereotype.Component;

import br.com.medpro.api.domain.ValidacaoException;
import br.com.medpro.api.domain.consulta.ConsultaRepository;
import br.com.medpro.api.domain.consulta.DadosAgendamentoConsulta;

/**
 * Um mesmo paciente nao pode ter mais de uma consulta no mesmo dia.
 * Consultas canceladas nao contam para esse limite.
 */
@Component
public class ValidadorPacienteSemOutraConsultaNoDia implements ValidadorAgendamentoDeConsulta {

    private final ConsultaRepository repository;

    public ValidadorPacienteSemOutraConsultaNoDia(ConsultaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var dia = dados.data().toLocalDate();
        var inicioDoDia = dia.atStartOfDay();
        var fimDoDia = dia.atTime(LocalTime.MAX);

        if (repository.pacientePossuiConsultaNoDia(dados.idPaciente(), inicioDoDia, fimDoDia)) {
            throw new ValidacaoException("O paciente ja possui uma consulta agendada nesse dia");
        }
    }

}

package br.com.medpro.api.domain.consulta.validacoes;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import br.com.medpro.api.domain.ValidacaoException;
import br.com.medpro.api.domain.consulta.Consulta;
import br.com.medpro.api.domain.consulta.DadosAgendamentoConsulta;

/**
 * A consulta deve ser agendada com antecedencia minima de 30 minutos.
 */
@Component
public class ValidadorAntecedenciaMinimaAgendamento implements ValidadorAgendamentoDeConsulta {

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var agora = LocalDateTime.now();
        var antecedencia = Duration.between(agora, dados.data());

        if (antecedencia.compareTo(Consulta.ANTECEDENCIA_MINIMA_AGENDAMENTO) < 0) {
            throw new ValidacaoException("A consulta deve ser agendada com antecedencia minima de 30 minutos");
        }
    }

}

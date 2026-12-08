package br.com.medpro.api.domain.consulta.validacoes;

import java.time.DayOfWeek;
import java.time.LocalTime;

import org.springframework.stereotype.Component;

import br.com.medpro.api.domain.ValidacaoException;
import br.com.medpro.api.domain.consulta.Consulta;
import br.com.medpro.api.domain.consulta.DadosAgendamentoConsulta;

/**
 * A clinica funciona de segunda a sabado, das 07:00 as 19:00.
 * Como a consulta dura 1 hora, o ultimo horario possivel de inicio e 18:00,
 * para que ela termine dentro do horario de funcionamento.
 */
@Component
public class ValidadorHorarioFuncionamentoClinica implements ValidadorAgendamentoDeConsulta {

    private static final LocalTime ABERTURA = LocalTime.of(7, 0);
    private static final LocalTime ENCERRAMENTO = LocalTime.of(19, 0);

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var data = dados.data();

        if (data.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new ValidacaoException("A clinica atende somente de segunda a sabado");
        }

        if (data.toLocalTime().isBefore(ABERTURA)) {
            throw new ValidacaoException("A consulta nao pode ser agendada antes da abertura da clinica (07:00)");
        }

        var fim = data.plus(Consulta.DURACAO);
        var ultrapassaEncerramento = !fim.toLocalDate().isEqual(data.toLocalDate())
                || fim.toLocalTime().isAfter(ENCERRAMENTO);

        if (ultrapassaEncerramento) {
            throw new ValidacaoException(
                    "A consulta dura 1 hora e deve terminar ate o encerramento da clinica (19:00)");
        }
    }

}

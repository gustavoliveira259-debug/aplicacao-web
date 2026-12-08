package br.com.medpro.api.domain.consulta.validacoes;

import org.springframework.stereotype.Component;

import br.com.medpro.api.domain.ValidacaoException;
import br.com.medpro.api.domain.consulta.Consulta;
import br.com.medpro.api.domain.consulta.ConsultaRepository;
import br.com.medpro.api.domain.consulta.DadosAgendamentoConsulta;

/**
 * Um mesmo medico nao pode ter duas consultas na mesma data/hora.
 * Como a consulta dura 1 hora, verifica-se qualquer sobreposicao com a janela
 * [data - 1h, data + 1h]. Quando o medico nao e informado a regra nao se aplica,
 * pois a escolha automatica considera apenas medicos livres no horario.
 */
@Component
public class ValidadorMedicoSemOutraConsultaNoMesmoHorario implements ValidadorAgendamentoDeConsulta {

    private final ConsultaRepository repository;

    public ValidadorMedicoSemOutraConsultaNoMesmoHorario(ConsultaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() == null) {
            return;
        }

        var inicioJanela = dados.data().minus(Consulta.DURACAO);
        var fimJanela = dados.data().plus(Consulta.DURACAO);

        if (repository.medicoPossuiConsultaNoHorario(dados.idMedico(), inicioJanela, fimJanela)) {
            throw new ValidacaoException("O medico ja possui outra consulta agendada nesse horario");
        }
    }

}

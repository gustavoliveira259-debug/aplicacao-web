package br.com.medpro.api.domain.consulta.validacoes;

import org.springframework.stereotype.Component;

import br.com.medpro.api.domain.ValidacaoException;
import br.com.medpro.api.domain.consulta.DadosAgendamentoConsulta;
import br.com.medpro.api.domain.medico.MedicoRepository;

/**
 * Nao e permitido agendar consulta com um medico inativo (excluido logicamente).
 * Quando o medico nao e informado a regra nao se aplica, pois a escolha
 * automatica considera apenas medicos ativos.
 */
@Component
public class ValidadorMedicoAtivo implements ValidadorAgendamentoDeConsulta {

    private final MedicoRepository repository;

    public ValidadorMedicoAtivo(MedicoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() == null) {
            return;
        }

        var ativo = repository.findAtivoById(dados.idMedico());

        if (Boolean.FALSE.equals(ativo)) {
            throw new ValidacaoException("Nao e possivel agendar consulta com um medico inativo");
        }
    }

}

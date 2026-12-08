package br.com.medpro.api.domain.consulta.validacoes;

import org.springframework.stereotype.Component;

import br.com.medpro.api.domain.ValidacaoException;
import br.com.medpro.api.domain.consulta.DadosAgendamentoConsulta;
import br.com.medpro.api.domain.paciente.PacienteRepository;

/**
 * Nao e permitido agendar consulta para um paciente inativo (excluido logicamente).
 */
@Component
public class ValidadorPacienteAtivo implements ValidadorAgendamentoDeConsulta {

    private final PacienteRepository repository;

    public ValidadorPacienteAtivo(PacienteRepository repository) {
        this.repository = repository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var ativo = repository.findAtivoById(dados.idPaciente());

        if (Boolean.FALSE.equals(ativo)) {
            throw new ValidacaoException("Nao e possivel agendar consulta para um paciente inativo");
        }
    }

}

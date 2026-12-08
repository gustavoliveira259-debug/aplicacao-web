package br.com.medpro.api.domain.consulta;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.medpro.api.domain.ValidacaoException;
import br.com.medpro.api.domain.consulta.validacoes.ValidadorAgendamentoDeConsulta;
import br.com.medpro.api.domain.medico.Medico;
import br.com.medpro.api.domain.medico.MedicoRepository;
import br.com.medpro.api.domain.paciente.PacienteRepository;
import jakarta.persistence.EntityNotFoundException;

/**
 * Servico responsavel pelo agendamento, cancelamento e listagem de consultas.
 * As regras de negocio do agendamento chegam injetadas como uma lista de
 * validadores, mantendo o servico e o controller livres dessas regras.
 */
@Service
public class AgendaDeConsultas {

    private final ConsultaRepository consultaRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final List<ValidadorAgendamentoDeConsulta> validadores;

    public AgendaDeConsultas(ConsultaRepository consultaRepository,
                             MedicoRepository medicoRepository,
                             PacienteRepository pacienteRepository,
                             List<ValidadorAgendamentoDeConsulta> validadores) {
        this.consultaRepository = consultaRepository;
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
        this.validadores = validadores;
    }

    @Transactional
    public Consulta agendar(DadosAgendamentoConsulta dados) {
        var paciente = pacienteRepository.findById(dados.idPaciente())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Paciente nao encontrado para o id " + dados.idPaciente()));

        Medico medico = null;
        if (dados.idMedico() != null) {
            medico = medicoRepository.findById(dados.idMedico())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Medico nao encontrado para o id " + dados.idMedico()));
        }

        validadores.forEach(validador -> validador.validar(dados));

        if (medico == null) {
            medico = escolherMedicoAleatorio(dados.data());
        }

        return consultaRepository.save(new Consulta(medico, paciente, dados.data()));
    }

    @Transactional
    public void cancelar(DadosCancelamentoConsulta dados) {
        var consulta = consultaRepository.findById(dados.idConsulta())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Consulta nao encontrada para o id " + dados.idConsulta()));

        if (consulta.isCancelada()) {
            throw new ValidacaoException("A consulta ja foi cancelada");
        }

        var antecedencia = Duration.between(LocalDateTime.now(), consulta.getData());
        if (antecedencia.compareTo(Consulta.ANTECEDENCIA_MINIMA_CANCELAMENTO) < 0) {
            throw new ValidacaoException(
                    "A consulta so pode ser cancelada com antecedencia minima de 24 horas");
        }

        consulta.cancelar(dados.motivo());
    }

    public Page<Consulta> listar(Pageable paginacao) {
        return consultaRepository.findAll(paginacao);
    }

    public Consulta detalhar(Long id) {
        return consultaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Consulta nao encontrada para o id " + id));
    }

    /**
     * Quando o medico nao e informado, sorteia um entre os medicos ativos
     * que estao livres na data/hora desejada.
     */
    private Medico escolherMedicoAleatorio(LocalDateTime data) {
        var disponiveis = medicoRepository.listarMedicosLivresNoHorario(
                data.minus(Consulta.DURACAO), data.plus(Consulta.DURACAO));

        if (disponiveis.isEmpty()) {
            throw new ValidacaoException("Nao ha medico disponivel nessa data/hora");
        }

        return disponiveis.get(ThreadLocalRandom.current().nextInt(disponiveis.size()));
    }

}

package br.com.medpro.api.domain.consulta.validacoes;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.com.medpro.api.domain.ValidacaoException;
import br.com.medpro.api.domain.consulta.DadosAgendamentoConsulta;

class ValidadorAntecedenciaMinimaAgendamentoTest {

    private final ValidadorAntecedenciaMinimaAgendamento validador = new ValidadorAntecedenciaMinimaAgendamento();

    @Test
    @DisplayName("aceita agendamento com mais de 30 minutos de antecedencia")
    void aceitaAntecedenciaSuficiente() {
        assertDoesNotThrow(() -> validador.validar(dados(LocalDateTime.now().plusMinutes(31))));
    }

    @Test
    @DisplayName("recusa agendamento com menos de 30 minutos de antecedencia")
    void recusaAntecedenciaInsuficiente() {
        assertThrows(ValidacaoException.class,
                () -> validador.validar(dados(LocalDateTime.now().plusMinutes(29))));
    }

    @Test
    @DisplayName("recusa agendamento no passado")
    void recusaDataPassada() {
        assertThrows(ValidacaoException.class,
                () -> validador.validar(dados(LocalDateTime.now().minusHours(1))));
    }

    private DadosAgendamentoConsulta dados(LocalDateTime data) {
        return new DadosAgendamentoConsulta(1L, 1L, data);
    }

}

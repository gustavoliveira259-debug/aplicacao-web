package br.com.medpro.api.domain.consulta.validacoes;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.com.medpro.api.domain.ValidacaoException;
import br.com.medpro.api.domain.consulta.DadosAgendamentoConsulta;

class ValidadorHorarioFuncionamentoClinicaTest {

    private final ValidadorHorarioFuncionamentoClinica validador = new ValidadorHorarioFuncionamentoClinica();

    // 2027-01-04 e uma segunda-feira; 2027-01-09 um sabado; 2027-01-10 um domingo.
    private static final LocalDateTime SEGUNDA = LocalDateTime.of(2027, 1, 4, 10, 0);
    private static final LocalDateTime SABADO = LocalDateTime.of(2027, 1, 9, 10, 0);
    private static final LocalDateTime DOMINGO = LocalDateTime.of(2027, 1, 10, 10, 0);

    @Test
    @DisplayName("aceita horario em dia util dentro do funcionamento")
    void aceitaHorarioValido() {
        assertDoesNotThrow(() -> validador.validar(dados(SEGUNDA)));
    }

    @Test
    @DisplayName("aceita sabado, pois a clinica atende de segunda a sabado")
    void aceitaSabado() {
        assertDoesNotThrow(() -> validador.validar(dados(SABADO)));
    }

    @Test
    @DisplayName("recusa domingo")
    void recusaDomingo() {
        assertThrows(ValidacaoException.class, () -> validador.validar(dados(DOMINGO)));
    }

    @Test
    @DisplayName("recusa horario antes da abertura (07:00)")
    void recusaAntesDaAbertura() {
        assertThrows(ValidacaoException.class, () -> validador.validar(dados(SEGUNDA.withHour(6).withMinute(59))));
    }

    @Test
    @DisplayName("aceita exatamente as 07:00")
    void aceitaNaAbertura() {
        assertDoesNotThrow(() -> validador.validar(dados(SEGUNDA.withHour(7).withMinute(0))));
    }

    @Test
    @DisplayName("aceita as 18:00, ultimo horario cuja consulta de 1 hora termina as 19:00")
    void aceitaUltimoHorario() {
        assertDoesNotThrow(() -> validador.validar(dados(SEGUNDA.withHour(18).withMinute(0))));
    }

    @Test
    @DisplayName("recusa as 18:30, pois a consulta de 1 hora passaria das 19:00")
    void recusaHorarioQueUltrapassaOEncerramento() {
        assertThrows(ValidacaoException.class, () -> validador.validar(dados(SEGUNDA.withHour(18).withMinute(30))));
    }

    private DadosAgendamentoConsulta dados(LocalDateTime data) {
        return new DadosAgendamentoConsulta(1L, 1L, data);
    }

}

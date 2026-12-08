package br.com.medpro.api.domain.consulta;

import java.time.Duration;
import java.time.LocalDateTime;

import br.com.medpro.api.domain.medico.Medico;
import br.com.medpro.api.domain.paciente.Paciente;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Table(name = "consultas")
@Entity(name = "Consulta")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Consulta {

    /** Toda consulta da clinica tem duracao fixa de 1 hora. */
    public static final Duration DURACAO = Duration.ofHours(1);

    /** Antecedencia minima para agendar uma consulta. */
    public static final Duration ANTECEDENCIA_MINIMA_AGENDAMENTO = Duration.ofMinutes(30);

    /** Antecedencia minima para cancelar uma consulta. */
    public static final Duration ANTECEDENCIA_MINIMA_CANCELAMENTO = Duration.ofHours(24);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "medico_id")
    private Medico medico;

    @ManyToOne
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;

    private LocalDateTime data;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_cancelamento")
    private MotivoCancelamento motivoCancelamento;

    public Consulta(Medico medico, Paciente paciente, LocalDateTime data) {
        this.medico = medico;
        this.paciente = paciente;
        this.data = data;
    }

    public void cancelar(MotivoCancelamento motivo) {
        this.motivoCancelamento = motivo;
    }

    public boolean isCancelada() {
        return motivoCancelamento != null;
    }

    /** Instante em que a consulta termina, considerando a duracao fixa de 1 hora. */
    public LocalDateTime getDataFim() {
        return data.plus(DURACAO);
    }

}

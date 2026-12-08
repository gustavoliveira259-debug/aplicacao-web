package br.com.medpro.api.domain.consulta;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    /**
     * Indica se o paciente ja possui alguma consulta nao cancelada dentro do dia.
     */
    @Query("""
            select count(c) > 0 from Consulta c
            where c.paciente.id = :idPaciente
            and c.motivoCancelamento is null
            and c.data >= :inicioDoDia
            and c.data <= :fimDoDia
            """)
    boolean pacientePossuiConsultaNoDia(@Param("idPaciente") Long idPaciente,
                                        @Param("inicioDoDia") LocalDateTime inicioDoDia,
                                        @Param("fimDoDia") LocalDateTime fimDoDia);

    /**
     * Indica se o medico ja possui consulta nao cancelada que se sobrepoe a janela informada.
     * As pontas sao exclusivas porque a consulta dura exatamente 1 hora: uma consulta
     * iniciada 1 hora antes termina no instante em que a nova comecaria.
     */
    @Query("""
            select count(c) > 0 from Consulta c
            where c.medico.id = :idMedico
            and c.motivoCancelamento is null
            and c.data > :inicioJanela
            and c.data < :fimJanela
            """)
    boolean medicoPossuiConsultaNoHorario(@Param("idMedico") Long idMedico,
                                          @Param("inicioJanela") LocalDateTime inicioJanela,
                                          @Param("fimJanela") LocalDateTime fimJanela);

}

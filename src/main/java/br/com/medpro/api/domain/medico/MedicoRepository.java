package br.com.medpro.api.domain.medico;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    Page<Medico> findAllByAtivoTrue(Pageable paginacao);

    /**
     * Medicos ativos que nao possuem consulta vigente sobrepondo a janela informada.
     * A janela e [data - 1h, data + 1h] exclusiva nas pontas, pois a consulta tem
     * duracao fixa de 1 hora: uma consulta que comeca exatamente 1 hora antes
     * termina no instante em que a nova comeca e, portanto, nao conflita.
     */
    @Query("""
            select m from Medico m
            where m.ativo = true
            and m.id not in (
                select c.medico.id from Consulta c
                where c.motivoCancelamento is null
                and c.data > :inicioJanela
                and c.data < :fimJanela
            )
            """)
    List<Medico> listarMedicosLivresNoHorario(@Param("inicioJanela") LocalDateTime inicioJanela,
                                              @Param("fimJanela") LocalDateTime fimJanela);

    @Query("select m.ativo from Medico m where m.id = :id")
    Boolean findAtivoById(@Param("id") Long id);

}

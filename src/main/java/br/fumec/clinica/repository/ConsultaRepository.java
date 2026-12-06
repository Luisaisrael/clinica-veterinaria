package br.fumec.clinica.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.fumec.clinica.model.Consulta;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    /** Todas as consultas, da mais recente para a mais antiga. */
    List<Consulta> findAllByOrderByDataDesc();

    /** Histórico de consultas de um pet. Gera: ... WHERE c.pet.id = ?1 ORDER BY c.data DESC */
    List<Consulta> findByPetIdOrderByDataDesc(Long petId);

    /**
     * Todas as consultas dos pets de um tutor.
     * Navega por dois relacionamentos: Consulta -> Pet -> Tutor.
     */
    @Query("""
            SELECT c FROM Consulta c
            JOIN c.pet p
            WHERE p.tutor.id = :tutorId
            ORDER BY c.data DESC
            """)
    List<Consulta> buscarPorTutor(@Param("tutorId") Long tutorId);
}

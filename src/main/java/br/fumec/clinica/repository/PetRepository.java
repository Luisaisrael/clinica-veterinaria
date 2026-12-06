package br.fumec.clinica.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.fumec.clinica.model.Pet;

/**
 * Repositório de Pet.
 */
public interface PetRepository extends JpaRepository<Pet, Long> {

    /** Gera: SELECT p FROM Pet p ORDER BY p.nome ASC */
    List<Pet> findAllByOrderByNomeAsc();

    /**
     * Pets de um tutor. O "TutorId" navega pelo relacionamento:
     * gera SELECT p FROM Pet p WHERE p.tutor.id = ?1 ORDER BY p.nome ASC
     */
    List<Pet> findByTutorIdOrderByNomeAsc(Long tutorId);

    /**
     * Exemplo de consulta escrita à mão com @Query (JPQL).
     * Equivale a uma @NamedQuery, mas fica junto do repositório
     * em vez de ficar na entidade.
     * Se "especie" vier nulo, o filtro é ignorado e retorna todos.
     */
    @Query("""
            SELECT p FROM Pet p
            JOIN p.tutor t
            WHERE (:especie IS NULL OR LOWER(p.especie) = LOWER(:especie))
            ORDER BY t.nome, p.nome
            """)
    List<Pet> pesquisarPorEspecie(@Param("especie") String especie);
}

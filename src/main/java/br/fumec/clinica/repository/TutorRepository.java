package br.fumec.clinica.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.fumec.clinica.model.Tutor;

/**

 * Basta estender JpaRepository<Entidade, TipoDoId> para ganhar, sem escrever
 * nenhuma implementação: save, findById, findAll, deleteById, count, etc.
 *
 * Os métodos abaixo são "query methods": o Spring Data lê o NOME do método
 * e gera o JPQL automaticamente (substitui as NamedQueries do JPA tradicional).
 */
public interface TutorRepository extends JpaRepository<Tutor, Long> {

    /** Gera: SELECT t FROM Tutor t ORDER BY t.nome ASC */
    List<Tutor> findAllByOrderByNomeAsc();

    /** Gera: SELECT COUNT(t) > 0 FROM Tutor t WHERE UPPER(t.email) = UPPER(?1) */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Igual ao anterior, mas ignorando o próprio tutor (usado na edição,
     * para o tutor poder manter o mesmo e-mail).
     */
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}

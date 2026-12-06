package br.fumec.clinica.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.fumec.clinica.model.Tutor;
import br.fumec.clinica.repository.TutorRepository;

/**
 * Service de Tutor: concentra as regras de negócio.
 *
 * O controller nunca acessa o repositório diretamente; ele sempre passa
 * por aqui. Assim, as regras ficam em um só lugar.
 *
 * @Transactional: cada método roda dentro de uma transação. Se der erro
 * no meio, tudo é desfeito (rollback). readOnly = true otimiza as consultas.
 */
@Service
@Transactional(readOnly = true)
public class TutorService {

    private final TutorRepository tutorRepository;

    /** Injeção de dependência pelo construtor: o Spring entrega o repositório pronto. */
    public TutorService(TutorRepository tutorRepository) {
        this.tutorRepository = tutorRepository;
    }

    public List<Tutor> listarTodos() {
        return tutorRepository.findAllByOrderByNomeAsc();
    }

    public Tutor buscarPorId(Long id) {
        return tutorRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Tutor não encontrado: " + id));
    }

    /**
     * Cadastra ou atualiza um tutor.
     * Regra de negócio: não pode haver dois tutores com o mesmo e-mail.
     */
    @Transactional
    public Tutor salvar(Tutor tutor) {
        String email = tutor.getEmail();
        if (email != null && !email.isBlank()) {
            boolean emailEmUso = (tutor.getId() == null)
                    ? tutorRepository.existsByEmailIgnoreCase(email)
                    : tutorRepository.existsByEmailIgnoreCaseAndIdNot(email, tutor.getId());
            if (emailEmUso) {
                throw new RegraNegocioException("Já existe um tutor cadastrado com este e-mail.");
            }
        }

        // Cadastro novo: simplesmente salva
        if (tutor.getId() == null) {
            return tutorRepository.save(tutor);
        }

        // Edição: busca o registro do banco e copia só os campos do formulário.
        // Assim a lista de pets (que o formulário não envia) é preservada.
        // Não é preciso chamar save(): dentro da transação, o Hibernate detecta
        // a alteração ("dirty checking") e faz o UPDATE sozinho.
        Tutor existente = buscarPorId(tutor.getId());
        existente.setNome(tutor.getNome());
        existente.setTelefone(tutor.getTelefone());
        existente.setEmail(tutor.getEmail());
        return existente;
    }

    /**
     * Exclui o tutor. Pelo cascade definido na entidade, os pets dele
     * e as consultas desses pets também são excluídos.
     */
    @Transactional
    public void excluir(Long id) {
        Tutor tutor = buscarPorId(id);
        tutorRepository.delete(tutor);
    }
}
